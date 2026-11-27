package com.merlinkitsune.astral_dice.event;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.merlinkitsune.astral_dice.data.AstralDiceDataStore;
import com.merlinkitsune.astral_dice.data.LootInjectionData;
import com.merlinkitsune.astral_dice.data.LootRule;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 战利品注入的唯一通道（1.20.1）：数据包规则 + 原版 {@link LootTable}。
 *
 * <p>⚠️ 1.20.1 的战利品表在服务端注册表重载阶段就加载并冻结，早于
 * {@code AddReloadListenerEvent}。因此必须在 {@link LootTableLoadEvent} 里当场加池；
 * 排队到 reload listener 的 {@code apply} 会抛
 * {@code IllegalStateException: Attempted to modify LootTable after being finalized!}。
 *
 * <p>规则来源：首次加载用 jar 内置的 {@code data/astral_dice/astral_dice/loot/injection.json}；
 * 数据包 reload 成功后写入 {@link AstralDiceDataStore}，从下一次重载起生效。
 */
@Mod.EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public final class LootInjectionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(LootInjectionHandler.class);
    private static final String VANILLA_NAMESPACE = "minecraft";
    private static final String BUILTIN_RULES = "/data/astral_dice/astral_dice/loot/injection.json";
    private static final List<String> CHEST_KINDS = List.of(LootRule.KIND_CHEST);
    private static final List<String> ENTITY_KINDS = List.of(LootRule.KIND_ENTITY, LootRule.KIND_MONSTER);
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();
    private static volatile LootInjectionData builtinRules;
    private static volatile boolean builtinLogged;

    private LootInjectionHandler() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (name == null || !VANILLA_NAMESPACE.equals(name.getNamespace())) {
            return;
        }
        List<String> kinds = kindsFor(name);
        if (kinds.isEmpty()) {
            return;
        }
        LootInjectionData data = rules();
        if (data.isEmpty()) {
            return;
        }
        boolean monster = isMonsterTable(name);
        for (String kind : kinds) {
            LootRule rule = data.bestRule(kind, name.toString(), monster);
            if (rule == null) {
                continue;
            }
            try {
                inject(event.getTable(), rule);
            } catch (RuntimeException ex) {
                LOGGER.warn("[astral_dice] 战利品注入失败 {}: {}", name, ex.getMessage());
            }
        }
    }

    /**
     * 1.20.1 首次加载尚无数据包快照 ⇒ 用 jar 内置规则；数据包 reload 之后改用快照。
     */
    private static LootInjectionData rules() {
        if (AstralDiceDataStore.lootResolved()) {
            return AstralDiceDataStore.loot();
        }
        LootInjectionData rules = builtinRules;
        if (rules == null) {
            synchronized (LootInjectionHandler.class) {
                rules = builtinRules;
                if (rules == null) {
                    rules = loadBuiltinRules();
                    builtinRules = rules;
                }
            }
        }
        return rules;
    }

    private static LootInjectionData loadBuiltinRules() {
        try (InputStream stream = LootInjectionHandler.class.getResourceAsStream(BUILTIN_RULES)) {
            if (stream == null) {
                LOGGER.warn("[astral_dice] 找不到内置战利品规则 {}，本次不注入", BUILTIN_RULES);
                return LootInjectionData.empty();
            }
            JsonElement element = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            if (!element.isJsonObject()) {
                LOGGER.warn("[astral_dice] 内置战利品规则 {} 不是 JSON 对象，本次不注入", BUILTIN_RULES);
                return LootInjectionData.empty();
            }
            LootInjectionData data = LootInjectionData.parse(element.getAsJsonObject(),
                    message -> LOGGER.warn("[astral_dice] 内置战利品规则 {}", message));
            if (!builtinLogged) {
                builtinLogged = true;
                LOGGER.info("[astral_dice] 1.20.1 战利品注入使用内置规则 {} 条（注册表阶段即时注入）", data.rules().size());
            }
            return data;
        } catch (IOException | RuntimeException ex) {
            LOGGER.warn("[astral_dice] 读取内置战利品规则 {} 失败: {}", BUILTIN_RULES, ex.getMessage());
            return LootInjectionData.empty();
        }
    }

    private static List<String> kindsFor(ResourceLocation tableId) {
        String path = tableId.getPath();
        if (path.startsWith("chests/")) {
            return CHEST_KINDS;
        }
        if (path.startsWith("entities/")) {
            return ENTITY_KINDS;
        }
        return List.of();
    }

    private static boolean isMonsterTable(ResourceLocation tableId) {
        String path = tableId.getPath();
        if (!path.startsWith("entities/")) {
            return false;
        }
        ResourceLocation entityId = new ResourceLocation(tableId.getNamespace(), path.substring("entities/".length()));
        var type = BuiltInRegistries.ENTITY_TYPE.get(entityId);
        return type != null && type.getCategory() == MobCategory.MONSTER;
    }

    private static void inject(LootTable table, LootRule rule) {
        String poolName = com.merlinkitsune.astral_dice.AstralDiceMod.MODID + ":" + rule.id();
        if (table.getPool(poolName) != null) {
            return;
        }
        ResourceLocation target = ResourceLocation.tryParse(rule.table());
        if (target == null) {
            warnOnce(rule.id(), "战利品规则 {} 的目标表 id 非法: {}，已跳过", rule.id(), rule.table());
            return;
        }
        String expectedPrefix = LootRule.KIND_CHEST.equals(rule.targetKind()) ? "chests/" : "entities/";
        if (!target.getPath().startsWith(expectedPrefix)) {
            warnOnce(rule.id(), "战利品规则 {} 的目标表 {} 与 target_kind={} 不匹配，已跳过", rule.id(), target, rule.targetKind());
            return;
        }
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootTableReference.lootTableReference(target))
                .name(poolName);
        if (rule.requirePlayerKill()) {
            pool.when(LootItemKilledByPlayerCondition.killedByPlayer());
        }
        table.addPool(pool.build());
    }

    private static void warnOnce(String key, String format, Object... args) {
        if (WARNED.add(key)) {
            LOGGER.warn("[astral_dice] " + format, args);
        }
    }
}
