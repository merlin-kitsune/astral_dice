package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.loot.MysteryFlashLoot;
import com.merlinkitsune.astral_dice.research.ResearchTrade;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import com.merlinkitsune.astral_dice.data.AstralDiceDataStore;
import com.merlinkitsune.astral_dice.data.LootInjectionData;
import com.merlinkitsune.astral_dice.data.LootRule;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Consumer;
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
            if (table == LootTable.EMPTY) continue;
            // Replacement tables may not carry the ID from their original registration.
            if (table.getLootTableId() == null && isChestTable(table, id)) table.setLootTableId(id);
            if (!VANILLA_NAMESPACE.equals(id.getNamespace())) continue;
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
    /** Applies unified chest bonus rules (golden star plate, star coin, star plate) during top-level loot roll. */
    @SuppressWarnings("deprecation")
    public static void appendChestBonus(LootTable table, ResourceLocation id, LootContext context, Consumer<ItemStack> output) {
        if (table == LootTable.EMPTY) return;
        if (id == null) {
            id = context.getLevel().getServer().reloadableRegistries().get().registryOrThrow(Registries.LOOT_TABLE).getKey(table);
        }
        if (id != null && AstralDiceMod.MODID.equals(id.getNamespace())) return;
        if ((id == null || !isChestTable(table, id)) && !table.getParamSet().equals(LootContextParamSets.CHEST)) return;

        boolean ominousVault = id != null && VANILLA_NAMESPACE.equals(id.getNamespace())
                && "chests/trial_chambers/reward_ominous".equals(id.getPath());
        boolean thirdPartyChest = id == null || !VANILLA_NAMESPACE.equals(id.getNamespace())
                || !BuiltInLootTables.all().contains(ResourceKey.create(Registries.LOOT_TABLE, id));
        String tableId = id == null ? null : id.toString();
        var resolver = context.getResolver().lookupOrThrow(Registries.LOOT_TABLE);
        for (LootRule rule : AstralDiceDataStore.loot().matchingChestBonuses(tableId, thirdPartyChest, !ominousVault)) {
            ResourceLocation target = ResourceLocation.tryParse(rule.table());
            if (target == null || target.equals(id) || !target.getPath().startsWith("chests/")) {
                warnOnce(rule.id(), "战利品规则 {} 的箱子奖励表无效: {}", rule.id(), rule.table());
                continue;
            }
            resolver.get(ResourceKey.create(Registries.LOOT_TABLE, target))
                    .ifPresent(extra -> extra.value().getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), output)));
        }
    }

    private static boolean isChestTable(LootTable table, ResourceLocation id) {
        return id.getPath().startsWith("chests/") || table.getParamSet().equals(LootContextParamSets.CHEST);
    }

    public static void rollTerminalFlash(Container container, LootTable table, LootContext context, List<ItemStack> loot) {
        if (table == LootTable.EMPTY) return;
        var id = table.getLootTableId();
        if (id == null) {
            id = context.getLevel().getServer().reloadableRegistries().get().registryOrThrow(Registries.LOOT_TABLE).getKey(table);
        }
        // A data pack may use a generic table with a custom path in a real loot chest.
        boolean chest = LootrCompat.isLootrInventory(container) || container instanceof RandomizableContainer || container instanceof ContainerEntity;
        boolean chestTable = (id != null && isChestTable(table, id)) || table.getParamSet().equals(LootContextParamSets.CHEST);
        if (!chest && !chestTable) return;
        MysteryFlashLoot.append(id == null ? "" : id.toString(), context.getRandom(), loot);
    }

    public static void afterFillChest(Container container, LootTable table, LootContext context) {
        if (table == LootTable.EMPTY) return;
        var id = table.getLootTableId();
        if (id == null) {
            id = context.getLevel().getServer().reloadableRegistries().get().registryOrThrow(Registries.LOOT_TABLE).getKey(table);
        }
        boolean lootrInventory = LootrCompat.isLootrInventory(container);
        boolean chest = lootrInventory || container instanceof RandomizableContainer || container instanceof ContainerEntity;
        boolean chestTable = (id != null && isChestTable(table, id)) || table.getParamSet().equals(LootContextParamSets.CHEST);
        if (!chest && !chestTable) return;
        if (id != null && ("chests/jungle_temple_dispenser".equals(id.getPath()) || id.getPath().startsWith("chests/trial_chambers/reward"))) return;
        Entity actor = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (!(actor instanceof ServerPlayer player) || player instanceof FakePlayer) return;
        if (lootrInventory && !player.isSpectator() && id != null) {
            FirstLootChestHandler.grantForLootrFill(player, container, ResourceKey.create(Registries.LOOT_TABLE, id), context.getRandom());
        }
        if (!ResearchTrade.hasAstralLoot(container)) return;
        String key = ResearchTrade.containerKey(context.getLevel(), container);
        if (key == null) {
            Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
            if (origin != null) key = ResearchTrade.blockKey(context.getLevel(), BlockPos.containing(origin));
        }
        if (key != null) ResearchTrade.lootChestGenerated(player, key, container);
    }

    public static void afterChestLootRoll(LootTable table, ResourceLocation id, LootContext context, List<ItemStack> items) {
        if (table == LootTable.EMPTY || items == null || items.isEmpty()) return;
        if (id == null) {
            id = context.getLevel().getServer().reloadableRegistries().get().registryOrThrow(Registries.LOOT_TABLE).getKey(table);
        }
        if (id != null && AstralDiceMod.MODID.equals(id.getNamespace())) return;
        boolean chestTable = (id != null && isChestTable(table, id)) || table.getParamSet().equals(LootContextParamSets.CHEST);
        if (!chestTable) return;
        if (id != null && ("chests/jungle_temple_dispenser".equals(id.getPath()) || id.getPath().startsWith("chests/trial_chambers/reward"))) return;
        Entity actor = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (!(actor instanceof ServerPlayer player) || player instanceof FakePlayer) return;
        boolean hasAstral = false;
        for (ItemStack stack : items) {
            if (ResearchTrade.isAstralItem(stack)) { hasAstral = true; break; }
        }
        if (!hasAstral) return;
        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
        if (origin != null) ResearchTrade.lootChestRolledAtOrigin(player, context.getLevel(), origin);
    }

    public static void recordQuestChestAfterGift(ServerPlayer player, Container container) {
        if (player.level() instanceof net.minecraft.server.level.ServerLevel level && ResearchTrade.hasAstralLoot(container)) {
            String key = container instanceof BlockEntity be ? ResearchTrade.blockKey(level, be.getBlockPos())
                    : container instanceof Entity entity ? ResearchTrade.entityKey(level, entity) : null;
            if (key != null) ResearchTrade.lootChestGenerated(player, key, container);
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
