package com.merlinkitsune.astral_dice.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Offline checks against the loader's real specs and NightConfig, using only temporary files. */
public final class ConfigSplitTest {
    private static final String FRAME = "modernui_tooltip_frame_compat";
    private static final String WALLET = "star_coin_wallet.";
    private static final List<String> OFFSETS = List.of("wallet_offset_x", "wallet_offset_y",
            "convert_offset_x", "convert_offset_y", "bag_convert_offset_x", "bag_convert_offset_y");
    private static final String LEGACY = """
            # config_version = 100
            config_version = 12
            give_guide_book_on_first_join = false
            give_party_terminal_on_first_join = false
            mystery_flash_chest_chance = 0.42
            mystery_flash_rare_chest_chance = 0.17
            mystery_flash_extra_rare_tables = "test:chests/treasure"
            modernui_tooltip_frame_compat = false
            [party]
            allow_ftb_invites = false
            allow_opac_invites = false
            allow_vanilla_invites = false
            [star_coin_wallet]
            enable_star_coin_wallet = false
            deposit_star_coin_on_obtain = false
            star_coin_wallet_offset_x = -2000
            star_coin_wallet_offset_y = 2000
            star_coin_convert_offset_x = 3
            star_coin_convert_offset_y = -4
            star_coin_bag_convert_offset_x = 5
            star_coin_bag_convert_offset_y = -6
            """;

    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }

    private static CommentedConfig parse(Path p) throws Exception {
        return new TomlParser().parse(Files.readString(p));
    }

    private static void verifyCommon(Path p) throws Exception {
        var before = new TomlParser().parse(LEGACY);
        var config = parse(p);
        check(!config.contains(FRAME), "frame still in common");
        for (String key : OFFSETS) check(!config.contains(WALLET + "star_coin_" + key), key);
        check(ModCommonConfig.SPEC.isCorrect(config), "common requires correction after migration");
        check(config.get("config_version").equals(ModCommonConfig.CONFIG_VERSION), "config version");
        for (String key : List.of("give_guide_book_on_first_join", "give_party_terminal_on_first_join",
                "mystery_flash_chest_chance", "mystery_flash_rare_chest_chance", "mystery_flash_extra_rare_tables",
                "party.allow_ftb_invites", "party.allow_opac_invites", "party.allow_vanilla_invites",
                WALLET + "enable_star_coin_wallet", WALLET + "deposit_star_coin_on_obtain")) {
            check(config.get(key).equals(before.get(key)), key);
        }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory(Path.of("."), "split-");
        Path common = dir.resolve(ConfigMigration.COMMON);
        Path client = dir.resolve(ConfigMigration.CLIENT);
        Path defaultsDir = dir.resolve("pack");
        Path backup = dir.resolve(ConfigMigration.COMMON + ".bak");
        try {
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(!Files.exists(common) && !Files.exists(client), "let loader create fresh configs");
            var defaults = CommentedConfig.inMemory();
            ModClientConfig.SPEC.correct(defaults);
            check(Boolean.TRUE.equals(defaults.get(FRAME)) && !defaults.contains("party")
                    && !defaults.contains(WALLET + "enable_star_coin_wallet")
                    && !defaults.contains(WALLET + "deposit_star_coin_on_obtain"), "client defaults");
            for (String key : OFFSETS) check(Integer.valueOf(0).equals(defaults.get(WALLET + "star_coin_" + key)), key);

            Files.writeString(common, LEGACY);
            ConfigMigration.prepare(dir, defaultsDir, false);
            check(!Files.exists(client), "dedicated server wrote client config");
            verifyCommon(common);
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(Boolean.FALSE.equals(parse(client).get(FRAME)) && Files.readString(backup).equals(LEGACY),
                    "client after dedicated server");
            Files.delete(client);
            verifyCommon(common);

            String source = "\uFEFF" + LEGACY.replace("\n", "\r\n");
            Files.writeString(common, source);
            ConfigMigration.prepare(dir, defaultsDir, true);
            verifyCommon(common);
            var local = parse(client);
            check(ModClientConfig.SPEC.isCorrect(local), "client requires correction after migration");
            check(Boolean.FALSE.equals(local.get(FRAME)), "frame lost");
            var expected = new TomlParser().parse(LEGACY);
            for (String key : OFFSETS) {
                String path = WALLET + "star_coin_" + key;
                check(expected.get(path).equals(local.get(path)), path);
            }
            check(Files.readString(backup).equals(LEGACY)
                    && Files.readString(dir.resolve(ConfigMigration.COMMON + ".1.bak")).equals(source), "backups");

            String prior = "modernui_tooltip_frame_compat = true\n[star_coin_wallet]\nstar_coin_wallet_offset_x = 42\n";
            Files.writeString(client, prior);
            Files.writeString(common, LEGACY.replace("config_version = 12\n", ""));
            ConfigMigration.prepare(dir, defaultsDir, true);
            verifyCommon(common);
            local = parse(client);
            check(ModClientConfig.SPEC.isCorrect(local), "incomplete merge");
            check(Boolean.TRUE.equals(local.get(FRAME)) && Integer.valueOf(42).equals(local.get(WALLET + "star_coin_wallet_offset_x"))
                    && Integer.valueOf(-6).equals(local.get(WALLET + "star_coin_bag_convert_offset_y")), "merge priority");
            check(Files.readString(dir.resolve(ConfigMigration.CLIENT + ".bak")).equals(prior), "client backup");
            String migrated = Files.readString(client);
            Files.delete(backup);
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(!Files.exists(backup) && Files.readString(client).equals(migrated), "repeat startup");
            Files.delete(client);
            Files.writeString(common, "config_version = 4\ngive_guide_book_on_first_join = false\n");
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(!Files.exists(client) && Boolean.FALSE.equals(parse(common).get("give_guide_book_on_first_join")),
                    "old config without display options");
            Files.writeString(common, "config_version = 999\nmodernui_tooltip_frame_compat = false\n");
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(!Files.exists(client) && parse(common).contains(FRAME), "future version");
            Files.delete(common);
            Files.createDirectory(defaultsDir);
            Path template = defaultsDir.resolve(ConfigMigration.COMMON);
            Files.writeString(template, LEGACY);
            Files.writeString(defaultsDir.resolve(ConfigMigration.CLIENT), prior);
            ConfigMigration.prepare(dir, defaultsDir, true);
            verifyCommon(common);
            check(Files.readString(template).equals(LEGACY) && parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(42)
                    && parse(client).get(WALLET + "star_coin_convert_offset_y").equals(-4), "template migration");
            Files.delete(client);
            Files.writeString(common, LEGACY);
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(Boolean.FALSE.equals(parse(client).get(FRAME))
                    && parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(-2000), "local over pack");
            Files.writeString(common, LEGACY);
            String malformed = "modernui_tooltip_frame_compat = [";
            Files.writeString(client, malformed);
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(Boolean.FALSE.equals(parse(client).get(FRAME))
                    && Files.readString(dir.resolve(ConfigMigration.CLIENT + ".1.bak")).equals(malformed),
                    "malformed client recovery");
            verifyCommon(common);
            Files.writeString(common, LEGACY);
            Files.writeString(client, "star_coin_wallet = false\nmodernui_tooltip_frame_compat = true\n");
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(Boolean.TRUE.equals(parse(client).get(FRAME))
                    && parse(client).get(WALLET + "star_coin_convert_offset_y").equals(-4), "invalid wallet section");
            Files.writeString(common, LEGACY);
            Files.writeString(client, "\uFEFF" + migrated);
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(42), "already complete client with BOM");
            Files.writeString(common, LEGACY);
            Files.write(client, new byte[]{(byte) 0xFF});
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(Boolean.FALSE.equals(parse(client).get(FRAME)), "malformed UTF-8 client");

            Files.delete(client);
            Files.delete(common);
            ConfigMigration.prepare(dir, defaultsDir, false);
            Files.writeString(template, LEGACY.replace("-2000", "101"));
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(42), "pending template origin");
            Files.delete(client);
            Files.writeString(template, LEGACY);
            Files.writeString(common, LEGACY);
            ConfigMigration.prepare(dir, defaultsDir, false);
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(-2000), "pending local origin");

            Files.delete(client);
            Files.writeString(common, LEGACY);
            ConfigMigration.prepare(dir, defaultsDir, false);
            Files.writeString(common, "config_version = 12\n[star_coin_wallet]\nstar_coin_wallet_offset_x = 123\n");
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(123)
                    && parse(client).get(WALLET + "star_coin_convert_offset_y").equals(-4), "restored common over pending");
            Files.delete(client);
            Files.writeString(common, LEGACY);
            Path pending = dir.resolve(ConfigMigration.COMMON + ".pending.bak");
            Files.writeString(pending, malformed);
            ConfigMigration.prepare(dir, defaultsDir, true);
            verifyCommon(common);
            check(!Files.exists(pending) && Boolean.FALSE.equals(parse(client).get(FRAME)), "corrupt pending backup");

            Files.delete(client);
            byte[] badComment = LEGACY.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            badComment[2] = (byte) 0xFF;
            Files.write(common, badComment);
            Files.deleteIfExists(backup);
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(java.util.Arrays.equals(badComment, Files.readAllBytes(backup))
                    && Boolean.FALSE.equals(parse(client).get(FRAME)), "invalid bytes in legacy comment");
            verifyCommon(common);

            byte[] badClient = ("# x\n" + prior).getBytes(java.nio.charset.StandardCharsets.UTF_8);
            badClient[2] = (byte) 0xFF;
            Files.write(client, badClient);
            Files.writeString(common, LEGACY);
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(Boolean.TRUE.equals(parse(client).get(FRAME))
                    && parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(42), "invalid client comment");
            Files.delete(common);
            Files.writeString(client, "modernui_tooltip_frame_compat = true\n");
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(42)
                    && parse(client).get(WALLET + "star_coin_convert_offset_y").equals(-4), "partial over pack");
            Files.delete(client);
            Files.writeString(common, LEGACY);
            ConfigMigration.prepare(dir, defaultsDir, false);
            Files.writeString(common, "config_version = 12\n[star_coin_wallet]\nstar_coin_wallet_offset_x = 123\n");
            ConfigMigration.prepare(dir, defaultsDir, false);
            check(!Files.exists(client), "repeat server wrote client config");
            ConfigMigration.prepare(dir, defaultsDir, true);
            check(parse(client).get(WALLET + "star_coin_wallet_offset_x").equals(123)
                    && parse(client).get(WALLET + "star_coin_convert_offset_y").equals(-4), "repeat server fallback");
            if (Files.getFileAttributeView(common, java.nio.file.attribute.PosixFileAttributeView.class) != null) {
                Files.writeString(common, LEGACY);
                var mode = java.nio.file.attribute.PosixFilePermissions.fromString("rw-r-----");
                Files.setPosixFilePermissions(common, mode);
                ConfigMigration.prepare(dir, defaultsDir, true);
                check(Files.getPosixFilePermissions(common).equals(mode), "POSIX permissions");
            }
            Path target = dir.resolve("shared.toml");
            Files.writeString(target, LEGACY);
            Files.delete(common);
            try {
                Files.createSymbolicLink(common, target.getFileName());
            } catch (UnsupportedOperationException | java.nio.file.FileSystemException unavailable) {
                System.out.println("SKIP symlink creation: " + unavailable.getMessage());
            }
            if (Files.isSymbolicLink(common)) {
                ConfigMigration.prepare(dir, defaultsDir, true);
                check(Files.isSymbolicLink(common), "link replaced");
                verifyCommon(target);
                Files.delete(client);
                Files.delete(backup);
                Files.createSymbolicLink(backup, Path.of("missing-old.toml"));
                Files.createSymbolicLink(client, Path.of("missing-prefs.toml"));
                Files.writeString(target, LEGACY);
                ConfigMigration.prepare(dir, defaultsDir, true);
                check(Files.isSymbolicLink(backup) && Files.isSymbolicLink(client)
                        && Boolean.FALSE.equals(parse(client).get(FRAME)), "dangling links");
                System.out.println("PASS symlink");
            }
            System.out.println("PASS config split: defaults, server isolation, 7 client keys, 10 common keys, backups, merge, repeat");
        } finally {
            if (Files.exists(defaultsDir)) {
                Files.deleteIfExists(defaultsDir.resolve(ConfigMigration.CLIENT));
                Files.deleteIfExists(defaultsDir.resolve(ConfigMigration.COMMON));
                Files.delete(defaultsDir);
            }
            try (var files = Files.list(dir)) {
                for (Path f : files.toList()) Files.delete(f);
            }
            Files.delete(dir);
        }
    }
}
