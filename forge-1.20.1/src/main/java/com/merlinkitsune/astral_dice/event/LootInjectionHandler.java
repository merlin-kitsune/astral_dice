package com.merlinkitsune.astral_dice.event;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.loot.MysteryFlashLoot;
import com.merlinkitsune.astral_dice.research.ResearchTrade;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import com.merlinkitsune.astral_dice.data.AstralDiceDataStore;
import com.merlinkitsune.astral_dice.data.LootInjectionData;
import com.merlinkitsune.astral_dice.data.LootRule;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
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
import java.util.function.Consumer;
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

    /** Applies unified chest bonus rules (golden star plate, star coin, star plate) during top-level loot roll. */
    @SuppressWarnings("deprecation")
    public static void appendChestBonus(LootTable table, ResourceLocation id, LootContext context, Consumer<ItemStack> output) {
        if (table == LootTable.EMPTY) return;
        if (id == null) id = registeredTableId(table, context);
        if (id != null && AstralDiceMod.MODID.equals(id.getNamespace())) return;
        if ((id == null || !isChestTable(table, id)) && !table.getParamSet().equals(LootContextParamSets.CHEST)) return;

        boolean ominousVault = id != null && VANILLA_NAMESPACE.equals(id.getNamespace())
                && "chests/trial_chambers/reward_ominous".equals(id.getPath());
        boolean thirdPartyChest = id == null || !VANILLA_NAMESPACE.equals(id.getNamespace())
                || !BuiltInLootTables.all().contains(id);
        String tableId = id == null ? null : id.toString();
        for (LootRule rule : rules().matchingChestBonuses(tableId, thirdPartyChest, !ominousVault)) {
            ResourceLocation target = ResourceLocation.tryParse(rule.table());
            if (target == null || target.equals(id) || !target.getPath().startsWith("chests/")) {
                warnOnce(rule.id(), "战利品规则 {} 的箱子奖励表无效: {}", rule.id(), rule.table());
                continue;
            }
            LootTable extra = context.getResolver().getLootTable(target);
            if (extra != LootTable.EMPTY) {
                extra.getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), output));
            }
        }
    }

    /** A loader or compatibility layer can replace the table without copying its ID. */
    private static ResourceLocation registeredTableId(LootTable table, LootContext context) {
        var loot = context.getLevel().getServer().getLootData();
        for (var id : loot.getKeys(LootDataType.TABLE)) {
            if (loot.getLootTable(id) == table) return id;
        }
        return null;
    }

    public static void rollTerminalFlash(Container container, LootTable table, LootContext context, List<ItemStack> loot) {
        if (table == LootTable.EMPTY) return;
        var id = table.getLootTableId();
        if (id == null) id = registeredTableId(table, context);
        // A data pack may use a generic table with a custom path in a real loot chest.
        boolean chest = LootrCompat.isLootrInventory(container) || container instanceof RandomizableContainerBlockEntity || container instanceof ContainerEntity;
        boolean chestTable = (id != null && isChestTable(table, id)) || table.getParamSet().equals(LootContextParamSets.CHEST);
        if (!chest && !chestTable) return;
        MysteryFlashLoot.append(id == null ? "" : id.toString(), context.getRandom(), loot);
    }

    public static void afterFillChest(Container container, LootTable table, LootContext context) {
        if (table == LootTable.EMPTY) return;
        var id = table.getLootTableId();
        if (id == null) id = registeredTableId(table, context);
        boolean lootrInventory = LootrCompat.isLootrInventory(container);
        boolean chest = lootrInventory || container instanceof RandomizableContainerBlockEntity || container instanceof ContainerEntity;
        boolean chestTable = (id != null && isChestTable(table, id)) || table.getParamSet().equals(LootContextParamSets.CHEST);
        if (!chest && !chestTable) return;
        if (id != null && ("chests/jungle_temple_dispenser".equals(id.getPath()) || id.getPath().startsWith("chests/trial_chambers/reward"))) return;
        Entity actor = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (!(actor instanceof ServerPlayer player) || player instanceof FakePlayer) return;
        if (lootrInventory && !player.isSpectator() && id != null) {
            FirstLootChestHandler.grantForLootrFill(player, container, id, context.getRandom());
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
        if (id == null) id = registeredTableId(table, context);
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

    private static boolean isChestTable(LootTable table, ResourceLocation id) {
        return id.getPath().startsWith("chests/") || table.getParamSet().equals(LootContextParamSets.CHEST);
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
