package com.merlinkitsune.astral_dice.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystemLoopException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;

/** 在加载器按新规格清理旧键之前，备份公共配置并迁移本地显示选项。 */
public final class ConfigMigration {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigMigration.class);
    public static final String COMMON = "astral_dice-common.toml";
    public static final String CLIENT = "astral_dice-client.toml";
    private static final List<String> DISPLAY_KEYS = List.of(
            "modernui_tooltip_frame_compat",
            "star_coin_wallet.star_coin_wallet_offset_x",
            "star_coin_wallet.star_coin_wallet_offset_y",
            "star_coin_wallet.star_coin_convert_offset_x",
            "star_coin_wallet.star_coin_convert_offset_y",
            "star_coin_wallet.star_coin_bag_convert_offset_x",
            "star_coin_wallet.star_coin_bag_convert_offset_y");

    private ConfigMigration() {}

    public static void prepare(Path directory, Path defaults, boolean physicalClient) {
        Path path = directory.resolve(COMMON);
        // 保留来源。专服和客户端共用目录时，本地设置仍应优先于整合包模板。
        Path pending = directory.resolve(COMMON + ".pending.bak");
        Path packPending = directory.resolve(COMMON + ".template.pending.bak");
        boolean local = !Files.notExists(path);
        Path source = local ? path : defaults.resolve(COMMON);
        try {
            CommentedConfig common = readConfig(source);
            // 语法损坏时仍需保留原始字节，再交由加载器按平台规则处理。
            if (local && common == null) backup(path);
            if (common != null && common.get("config_version") instanceof Number n
                    && n.longValue() >= ModCommonConfig.CONFIG_VERSION) {
                common = null;
            }
            if (common != null && !local) Files.createDirectories(directory);
            if (physicalClient) {
                CommentedConfig personal = displayOptions(local ? common : null, pending);
                CommentedConfig pack = displayOptions(local ? null : common, packPending);
                if (!personal.isEmpty() || !pack.isEmpty()) {
                    mergeClient(directory, defaults, personal, pack);
                }
                archivePending(pending, path);
                archivePending(packPending, path);
            }
            if (common == null) return;
            if (!physicalClient && DISPLAY_KEYS.stream().anyMatch(common::contains)) {
                // 专服不读写客户端文件。先保留原始 TOML，待物理客户端接手。
                Path copy = local ? pending : packPending;
                if (Files.notExists(copy)) {
                    Files.copy(source, copy);
                } else if (Files.mismatch(source, copy) != -1) {
                    // 客户端接手前再次恢复旧公共配置。保留两份原件，再按键合并待迁移值。
                    if (local) backup(path);
                    Files.copy(copy, backupName(path));
                    write(copy, displayOptions(common, copy));
                }
            } else if (local) {
                backup(path);
            }
            common.set("config_version", ModCommonConfig.CONFIG_VERSION);
            // 按加载器规格移除已迁出的键，同时补齐更早版本缺少的公共项和注释。
            ModCommonConfig.SPEC.correct(common);
            write(path, common);
        } catch (IOException e) {
            // 继续注册会使加载器清理尚未转存的旧键。保留文件，修复权限或磁盘问题后重试。
            throw new IllegalStateException("无法安全迁移配置，请检查文件权限和可用空间 " + path, e);
        }
    }

    private static void archivePending(Path pending, Path path) throws IOException {
        if (!Files.notExists(pending)) Files.move(pending, backupName(path));
    }

    private static CommentedConfig readConfig(Path source) throws IOException {
        if (Files.notExists(source)) return null;
        try {
            // 与 TOML 流读取一致，注释中孤立的无效 UTF-8 字节不妨碍恢复其余设置。
            return parse(new String(Files.readAllBytes(source), StandardCharsets.UTF_8));
        } catch (ParsingException e) {
            LOGGER.warn("[Astral Dice] 跳过无法解析的旧配置 {}，{}", source, e.getMessage());
            return null;
        }
    }

    private static CommentedConfig parse(String text) {
        return new TomlParser().parse(text.startsWith("\uFEFF") ? text.substring(1) : text);
    }

    // 一次合并所有来源后再补默认值，避免默认值挡住另一个文件中的实际设置。
    private static CommentedConfig displayOptions(CommentedConfig active, Path pending) throws IOException {
        CommentedConfig fallback = readConfig(pending);
        CommentedConfig result = CommentedConfig.inMemory();
        for (String key : DISPLAY_KEYS) {
            if (active != null && active.contains(key)) result.set(key, active.get(key));
            else if (fallback != null && fallback.contains(key)) result.set(key, fallback.get(key));
        }
        return result;
    }

    private static void mergeClient(Path directory, Path defaults, CommentedConfig personal,
                                    CommentedConfig pack) throws IOException {
        Path path = directory.resolve(CLIENT);
        boolean exists = !Files.notExists(path);
        CommentedConfig client;
        boolean changed = false;
        try {
            String text = exists ? new String(Files.readAllBytes(path), StandardCharsets.UTF_8) : "";
            client = parse(text);
            changed = text.startsWith("\uFEFF") || text.indexOf('\uFFFD') >= 0;
        } catch (ParsingException e) {
            LOGGER.warn("[Astral Dice] 客户端配置 {} 格式错误，从旧公共配置恢复显示设置。{}", path, e.getMessage());
            client = CommentedConfig.inMemory();
        }
        if (client.contains("star_coin_wallet") && !(client.get("star_coin_wallet") instanceof CommentedConfig)) {
            client.remove("star_coin_wallet");
            changed = true;
        }
        // 本地客户端 > 本地公共 > 模板客户端 > 模板公共。
        CommentedConfig template = null;
        boolean checkedTemplate = false;
        for (String key : DISPLAY_KEYS) {
            if (client.contains(key)) continue;
            if (personal.contains(key)) {
                client.set(key, personal.get(key));
            } else {
                if (!checkedTemplate) {
                    template = readConfig(defaults.resolve(CLIENT));
                    checkedTemplate = true;
                }
                if (template != null && template.contains(key)) client.set(key, template.get(key));
                else if (pack.contains(key)) client.set(key, pack.get(key));
                else continue;
            }
            changed = true;
        }
        if (!changed) return;
        if (exists) backup(path);
        ModClientConfig.SPEC.correct(client);
        write(path, client);
    }

    private static Path backupName(Path path) {
        Path copy = path.resolveSibling(path.getFileName() + ".bak");
        for (int i = 1; Files.exists(copy, LinkOption.NOFOLLOW_LINKS); i++) {
            copy = path.resolveSibling(path.getFileName() + "." + i + ".bak");
        }
        return copy;
    }

    private static void backup(Path path) throws IOException {
        Path copy = backupName(path);
        Files.copy(path, copy);
        LOGGER.info("[Astral Dice] 旧配置已备份至 {}", copy);
    }

    private static void write(Path path, CommentedConfig config) throws IOException {
        // 链接的目标文件可能尚未创建，在目标目录原子写入，保留链接本身。
        for (int depth = 0; Files.isSymbolicLink(path); depth++) {
            if (depth >= 40) throw new FileSystemLoopException(path.toString());
            path = path.resolveSibling(Files.readSymbolicLink(path));
        }
        Path parent = path.getParent();
        String name = path.getFileName().toString();
        boolean posix = Files.getFileAttributeView(parent, PosixFileAttributeView.class) != null
                && Files.getFileStore(parent).supportsFileAttributeView(PosixFileAttributeView.class);
        boolean exists = Files.exists(path);
        // 新配置与普通文件遵循相同的 umask。替换已有文件时先以私有权限写临时文件。
        Path temp = posix && !exists
                ? Files.createTempFile(parent, name, ".tmp", PosixFilePermissions.asFileAttribute(
                        PosixFilePermissions.fromString("rw-rw-rw-")))
                : Files.createTempFile(parent, name, ".tmp");
        try {
            String toml = new TomlWriter().writeToString(config);
            Files.writeString(temp, toml);
            if (posix && exists) {
                var original = Files.getFileAttributeView(path, PosixFileAttributeView.class).readAttributes();
                var view = Files.getFileAttributeView(temp, PosixFileAttributeView.class);
                var created = view.readAttributes();
                // setgid 目录中的临时文件可能继承不同属组，先恢复属组再授予组权限。
                try {
                    if (!original.group().equals(created.group())) view.setGroup(original.group());
                    view.setPermissions(original.permissions());
                    if (!original.owner().equals(created.owner())) view.setOwner(original.owner());
                } catch (IOException denied) {
                    // 普通账号可能只能编辑共享文件，不能在临时文件上恢复其所有者或属组。
                    // 原件已备份。此时保留原 inode，不替换身份、不创建新文件、不跟随新链接。
                    if (!Files.isWritable(path)) throw denied;
                    LOGGER.info("[Astral Dice] 无法在临时文件还原权限，保留共享配置文件并更新内容 {}", path);
                    Files.writeString(path, toml, StandardOpenOption.WRITE,
                            StandardOpenOption.TRUNCATE_EXISTING, LinkOption.NOFOLLOW_LINKS);
                    return;
                }
            }
            try {
                Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
