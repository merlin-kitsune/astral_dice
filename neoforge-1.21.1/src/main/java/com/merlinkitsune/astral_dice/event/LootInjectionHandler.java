package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.data.LootInjectionData;
import com.merlinkitsune.astral_dice.data.LootRule;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 根据本次重载的数据包规则，向原版箱子和生物的战利品表添加命名池。
 *
 * <p>NeoForge 的 LootTableLoadEvent 在表注册之前触发，Forgified Fabric API 等兼容层
 * 可能随后重新构造表。重载监听器传入的是本次重载真正注册的表。
 */
public final class LootInjectionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(LootInjectionHandler.class);

    /** 只处理原版表；自有命名空间（{@code astral_dice}）的表一律跳过，防递归注入。 */
    private static final String VANILLA_NAMESPACE = "minecraft";

    private static final List<String> CHEST_KINDS = List.of(LootRule.KIND_CHEST);
    private static final List<String> ENTITY_KINDS = List.of(LootRule.KIND_ENTITY, LootRule.KIND_MONSTER);

    /** 结构性问题只警告一次（{@code /reload} 会反复触发同一张表的装载）。 */
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private LootInjectionHandler() {
    }

    /** 返回成功加入的战利品池数，用于报告实际注入结果。 */
    public static int inject(Registry<LootTable> lootTables, LootInjectionData data) {
        if (data.isEmpty()) {
            return 0;
        }
        int addedPools = 0;
        for (var entry : lootTables.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            LootTable table = entry.getValue();
            if (!VANILLA_NAMESPACE.equals(id.getNamespace()) || table == LootTable.EMPTY) {
                continue;
            }
            List<String> kinds = kindsFor(id);
            if (kinds.isEmpty()) {
                continue;
            }
            try {
                boolean monster = isMonsterTable(id);
                String tableId = id.toString();
                for (String kind : kinds) {
                    LootRule rule = data.bestRule(kind, tableId, monster);
                    if (rule != null && addPool(table, rule)) {
                        addedPools++;
                    }
                }
            } catch (RuntimeException ex) {
                LOGGER.warn("[astral_dice] 战利品注入失败 {}: {}", id, ex.getMessage());
            }
        }
        return addedPools;
    }

    /** 表的路径 ⇒ 可用的规则通道；非箱子/实体表返回空（不注入）。 */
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

    /** 实体表 id（{@code minecraft:entities/zombie}）对应实体是否为 Monster。 */
    private static boolean isMonsterTable(ResourceLocation tableId) {
        String path = tableId.getPath();
        if (!path.startsWith("entities/")) {
            return false;
        }
        ResourceLocation entityId = ResourceLocation.fromNamespaceAndPath(
                tableId.getNamespace(), path.substring("entities/".length()));
        return BuiltInRegistries.ENTITY_TYPE.getOptional(entityId)
                .map(type -> type.getCategory() == MobCategory.MONSTER)
                .orElse(false);
    }

    private static boolean addPool(LootTable table, LootRule rule) {
        String poolName = AstralDiceMod.MODID + ":" + rule.id();
        if (table.getPool(poolName) != null) {
            return false;
        }
        ResourceLocation target = ResourceLocation.tryParse(rule.table());
        if (target == null) {
            warnOnce(rule.id(), "战利品规则 {} 的目标表 id 非法: {}，已跳过", rule.id(), rule.table());
            return false;
        }
        String expectedPrefix = LootRule.KIND_CHEST.equals(rule.targetKind()) ? "chests/" : "entities/";
        if (!target.getPath().startsWith(expectedPrefix)) {
            warnOnce(rule.id(),
                    "战利品规则 {} 的目标表 {} 与 target_kind={} 不匹配（路径应以 {} 开头），已跳过",
                    rule.id(), target, rule.targetKind(), expectedPrefix);
            return false;
        }
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(NestedLootTable.lootTableReference(ResourceKey.create(Registries.LOOT_TABLE, target)))
                .name(poolName);
        if (rule.requirePlayerKill()) {
            pool.when(LootItemKilledByPlayerCondition.killedByPlayer());
        }
        table.addPool(pool.build());
        return true;
    }

    private static void warnOnce(String key, String format, Object... args) {
        if (WARNED.add(key)) {
            LOGGER.warn("[astral_dice] " + format, args);
        }
    }
}
