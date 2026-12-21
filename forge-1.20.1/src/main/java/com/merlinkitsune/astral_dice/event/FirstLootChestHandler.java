package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.loot.FirstLootChestGift;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

/**
 * 「进入一个新世界后，玩家开的第一个战利品箱子必定包含 1 个基础骰子」。
 *
 * <p>本类与 {@code neoforge-1.21.1} 的同名类**功能逐字等价**，只差平台 API（逐条见下），
 * 且与 {@code neoforge-26.1.2} 同名类亦为同一语义。完整设计理由（为什么不做成战利品池、
 * 为什么必须显式补货、触发面与已知边界）写在 1.21.1 侧同名类的类注释里，此处不重复。
 *
 * <p><b>本线（Forge 1.20.1-47.1.47）与 NeoForge 线的 API 差异</b>：
 * <ol>
 *   <li>事件注解 {@code @Mod.EventBusSubscriber}（NeoForge 为 {@code @EventBusSubscriber}）；
 *       事件包名 {@code net.minecraftforge.event.*}（NeoForge 为 {@code net.neoforged.neoforge.event.*}）；</li>
 *   <li><b>本线没有 {@code net.minecraft.world.RandomizableContainer} 接口</b>（1.21 才引入，
 *       已核 {@code forge-1.20.1-47.1.47.jar} 内无该类）⇒ 方块容器直接用具体类
 *       {@link RandomizableContainerBlockEntity}（可直接调用 {@code unpackLootTable(Player)}）；</li>
 *   <li>战利品表 id 的类型是 {@link ResourceLocation}（1.21.1 为 {@code ResourceKey#location()}、
 *       26.1.2 为 {@code ResourceKey#identifier()}）；</li>
 *   <li><b>本线取「容器当前挂着的战利品表」只能走 NBT</b>：{@code RandomizableContainerBlockEntity}
 *       在 1.20.1 <b>没有任何 getter</b>（只有 {@code protected ResourceLocation lootTable} 字段，
 *       {@code getLootTable()} 是 1.21 随 {@code RandomizableContainer} 接口一起加的），故本线改用
 *       {@link #lootTableOf(BlockEntity)} 从 {@code saveWithoutMetadata()} 的 {@code "LootTable"} 键反读；
 *       NeoForge 两线直接用 {@code self.getLootTable()}。</li>
 *   <li>{@code NbtIo} 无关；本条只涉及 {@link CompoundTag} 的 {@code getBoolean} / {@code getCompound}
 *       （26.1.2 改名为 {@code getBooleanOr} / {@code getCompoundOrEmpty}）。</li>
 * </ol>
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class FirstLootChestHandler {

    /** 玩家持久化数据里的根键（= 模组 id，避免与其它模组撞键）。 */
    private static final String ROOT_KEY = AstralDiceMod.MODID;
    /** 「已发过骰子」标记。 */
    private static final String FLAG_KEY = "first_loot_chest_done";
    /** 只认「战利品箱子」类战利品表的 id 前缀。 */
    private static final String CHEST_TABLE_PREFIX = "chests/";
    /** 排除项：丛林神庙发射器不是箱子（且发射器里的东西会被射出）。 */
    private static final Set<String> EXCLUDED_TABLES = Set.of("chests/jungle_temple_dispenser");

    private FirstLootChestHandler() {
    }

    // ═══════════════════════════ 触发面 ═══════════════════════════

    /** 方块容器（箱子 / 木桶 / 潜影盒 / 漏斗…）：玩家右键的**那一瞬间**（早于原版 createMenu 补货）。 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isSpectator() || player instanceof FakePlayer) return;
        if (isDone(player)) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof RandomizableContainerBlockEntity self)) return;
        // Lootr containers have a no-op unpackLootTable on the backing BE; grant inside LootTable.fill instead.
        if (LootrCompat.isLootrContainer(be)) return;
        BlockPos other = ChestPartners.other(level, pos);
        if (be instanceof ChestBlockEntity && ChestPartners.blocked(level, pos, other)) return;

        ResourceLocation selfTable = lootTableOf(be);
        RandomizableContainerBlockEntity target = isChestLootTable(selfTable)
                ? self
                : partnerChestWithLoot(level, other);
        if (target == null || !usesBlock(event, player)) return;

        boolean keepBlankChip = BuiltInLootTables.BURIED_TREASURE.equals(target == self ? selfTable : lootTableOf(target));
        target.unpackLootTable(player);
        if (FirstLootChestGift.grantDice(target, player, level.getRandom(), keepBlankChip)) markDone(player);
        LootInjectionHandler.recordQuestChestAfterGift(player, target);
    }

    /** 实体容器（运输矿车）：原版同样在 createMenu 里补货，这里提前到右键时刻。 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isSpectator() || player instanceof FakePlayer) return;
        if (isDone(player)) return;
        if (!(event.getTarget() instanceof ContainerEntity vehicle)) return;
        if (LootrCompat.isLootrContainer(event.getTarget())) return;
        ResourceLocation table = vehicle.getLootTable();
        if (!isChestLootTable(table)) return;

        boolean keepBlankChip = BuiltInLootTables.BURIED_TREASURE.equals(table);
        vehicle.unpackChestVehicleLootTable(player);
        if (FirstLootChestGift.grantDice(vehicle, player, event.getLevel().getRandom(), keepBlankChip)) markDone(player);
        LootInjectionHandler.recordQuestChestAfterGift(player, vehicle);
    }

    /**
     * 死亡重生 / 跨维度克隆：玩家持久化数据**不随实体克隆复制**（Forge 的 {@code ForgeData} 段同理）
     * ⇒ 不搬过去就等于「死一次 → 再开箱」能刷第二次。
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (isDone(event.getOriginal())) markDone(event.getEntity());
    }

    // ═══════════════════════════ 实现 ═══════════════════════════

    /** Do not unpack on a denied block use or a sneak interaction intended for the held item. */
    private static boolean usesBlock(PlayerInteractEvent.RightClickBlock event, ServerPlayer player) {
        var use = event.getUseBlock();
        if (use == net.minecraftforge.eventbus.api.Event.Result.ALLOW) return true;
        if (use == net.minecraftforge.eventbus.api.Event.Result.DENY) return false;
        var main = player.getMainHandItem();
        var off = player.getOffhandItem();
        return !player.isSecondaryUseActive() || (main.isEmpty() && off.isEmpty())
                || (main.doesSneakBypassUse(event.getLevel(), event.getPos(), player)
                && off.doesSneakBypassUse(event.getLevel(), event.getPos(), player));
    }

    /** The caller has already matched the opposite half and checked both lids. */
    private static RandomizableContainerBlockEntity partnerChestWithLoot(Level level, BlockPos other) {
        if (other != null && level.getBlockEntity(other) instanceof RandomizableContainerBlockEntity partner
                && !LootrCompat.isLootrContainer(partner) && isChestLootTable(lootTableOf(partner))) {
            return partner;
        }
        return null;
    }

    /**
     * 反读容器当前挂着的战利品表 id。**仅在 1.20.1 需要**：本线的
     * {@link RandomizableContainerBlockEntity} 没有 getter（见类注释第 2、3 条）。
     *
     * <p>原理：{@code RandomizableContainerBlockEntity#trySaveLootTable(CompoundTag)}（1.20.1 L55）会把
     * {@code lootTable} 用 {@code toString()} 原样写进 {@code "LootTable"} 键，而子类
     * {@code ChestBlockEntity#saveAdditional}（L78-84）在 {@code lootTable != null} 时**只**写这个键、
     * 不写物品列表（Barrel / ShulkerBox / Dispenser / Hopper 同构）⇒ 于是
     * 「{@code saveWithoutMetadata()} 里有非空 {@code "LootTable"} 字符串键」⇔ {@code lootTable != null}。
     *
     * <p>这条路只读字段、不碰 {@code getItem} ⇒ 不会顺带触发 {@code unpackLootTable(null)}，
     * 因此不会抢先清表（这正是本类要避免的，见类注释）。
     *
     * @return 战利品表 id；该容器没有战利品表时返回 {@code null}
     */
    private static ResourceLocation lootTableOf(BlockEntity blockEntity) {
        CompoundTag tag = blockEntity.saveWithoutMetadata();
        // 8 = NBT 字符串标签（CompoundTag.TAG_STRING）
        if (!tag.contains("LootTable", 8)) return null;
        return ResourceLocation.tryParse(tag.getString("LootTable"));
    }

    static void grantForLootrFill(ServerPlayer player, Container container, ResourceLocation table, RandomSource random) {
        if (isDone(player) || !isChestLootTable(table)) return;
        boolean keepBlankChip = BuiltInLootTables.BURIED_TREASURE.equals(table);
        if (FirstLootChestGift.grantDice(container, player, random, keepBlankChip)) markDone(player);
    }

    /** 判据：战利品表 id 在 {@code chests/} 下，且不是被排除的发射器表。 */
    private static boolean isChestLootTable(ResourceLocation table) {
        if (table == null) return false;
        String path = table.getPath();
        return path.startsWith(CHEST_TABLE_PREFIX) && !EXCLUDED_TABLES.contains(path);
    }

    private static boolean isDone(Player player) {
        return player.getPersistentData().getCompound(ROOT_KEY).getBoolean(FLAG_KEY);
    }

    private static void markDone(Player player) {
        CompoundTag persistent = player.getPersistentData();
        // ⚠️ getCompound 在缺键时返回的是**新实例**（不会挂回父标签）⇒ 改完必须 put 回去
        CompoundTag root = persistent.getCompound(ROOT_KEY);
        root.putBoolean(FLAG_KEY, true);
        persistent.put(ROOT_KEY, root);
    }
}
