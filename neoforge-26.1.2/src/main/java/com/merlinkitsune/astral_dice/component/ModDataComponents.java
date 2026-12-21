package com.merlinkitsune.astral_dice.component;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;
import java.util.UUID;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, AstralDiceMod.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WeaponEnhancement>> WEAPON_ENHANCEMENT =
            DATA_COMPONENTS.registerComponentType("weapon_enhancement",
                    builder -> builder
                            .persistent(WeaponEnhancement.CODEC)
                            .networkSynchronized(WeaponEnhancement.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SIGN_LEVEL =
            DATA_COMPONENTS.registerComponentType("sign_level", builder -> builder
                    .persistent(Codec.intRange(0, SignLevelUpgrade.MAX_LEVEL))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SIGN_SHOP_REFRESH_PENDING =
            DATA_COMPONENTS.registerComponentType("sign_shop_refresh_pending", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SIGN_AWAKENED =
            DATA_COMPONENTS.registerComponentType("sign_awakened", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    // 护法立牌(misaki):触发骰神赐福累计的被动层数(最大 3 层)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MISAKI_SIGN_STACKS =
            DATA_COMPONENTS.registerComponentType("misaki_sign_stacks",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CARD_USES =
            DATA_COMPONENTS.registerComponentType("card_uses",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PADMAN_ATK_BONUS =
            DATA_COMPONENTS.registerComponentType("padman_atk_bonus",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PADMAN_DEF_BONUS =
            DATA_COMPONENTS.registerComponentType("padman_def_bonus",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

    // 上班族立牌:被动攻防数值上次刷新的游戏时刻(用于主动重置计时器)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> PADMAN_LAST_REFRESH =
            DATA_COMPONENTS.registerComponentType("padman_last_refresh",
                    builder -> builder
                            .persistent(Codec.LONG)
                            .networkSynchronized(ByteBufCodecs.VAR_LONG));

    // 上班族立牌:赐福期间骰点为1时置位,下次攻击骰点必为6
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> PADMAN_FORCE_SIX =
            DATA_COMPONENTS.registerComponentType("padman_force_six",
                    builder -> builder
                            .persistent(Codec.BOOL)
                            .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> PADMAN_ACTIVE_SPEED =
            DATA_COMPONENTS.registerComponentType("padman_active_speed",
                    builder -> builder
                            .persistent(Codec.BOOL)
                            .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> PADMAN_OWNER =
            DATA_COMPONENTS.registerComponentType("padman_owner",
                    builder -> builder
                            .persistent(Codec.STRING)
                            .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> JASMINE_ATK_BONUS =
            DATA_COMPONENTS.registerComponentType("jasmine_atk_bonus",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> JASMINE_DEF_BONUS =
            DATA_COMPONENTS.registerComponentType("jasmine_def_bonus",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

    /**
     * 临时牌标记(绿洲女王 nardis 主动「女王特权」):带此组件的卡牌为「临时牌」——
     * 只有 3:00 有效期、不可丢弃、不可移入其它容器、带附魔光效,效果结束即整体清空。
     *
     * <p>装备进骰子后**不会**丢失临时性:装配会销毁物品栈,标记改由
     * {@link AppliedStone#temporary()} 承载,两者由 {@code screen/CardInventoryMenu} 双向透传
     * (见 {@link AppliedStone} 的类注释)。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> TEMPORARY_CARD =
            DATA_COMPONENTS.registerComponentType("temporary_card",
                    builder -> builder
                            .persistent(Codec.BOOL)
                            .networkSynchronized(ByteBufCodecs.BOOL));

    /** A returned physical card may build scales again, but cannot earn another Token pair. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> QUIVER_REFUND =
            DATA_COMPONENTS.registerComponentType("quiver_refund",
                    builder -> builder
                            .persistent(Codec.BOOL)
                            .networkSynchronized(ByteBufCodecs.BOOL));

    /**
     * 临时牌的**到期刻**(绝对 {@code gameTime};{@code 0} = 未设限,判据见
     * {@code item/card/TemporaryCardUtil#NO_EXPIRY})。
     *
     * <p><b>为什么必须存在物品上</b>(2026-09-24 用户裁决「为临时效果牌增加自毁机制」):第三方容器
     * (AE2 存储总线 / 机械动力物品舱口这类**不经槽位校验**的插入路径)收走临时牌后,玩家级的效果实例
     * 就"够不着"它了 —— 牌必须**自带**一个与玩家无关也能判定的到期刻,取回时才能立刻自毁,
     * 否则它可以在容器里过夜、跨过整轮有效期再被取回来继续用。
     *
     * <p>语义 = 「发放时刻 + 3:00」;再次释放 / 玩家登录时对**够得着的**牌做确定性对齐
     * (见 {@code TemporaryCardUtil#realignExpiry})。骰子已装配的牌**不写**本组件 —— 那份临时性在
     * {@code AppliedStone#temporary()} 里,生命周期由效果实例直接承载。
     *
     * <p>**刻意不 {@code networkSynchronized}**({@code 0} 字节额外带宽):纯服务端判定,
     * 客户端不读它 —— 客户端可见性由已同步的 {@link #TEMPORARY_CARD} 承载,
     * tooltip 提示行也不显示剩余时间。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> TEMPORARY_CARD_EXPIRES =
            DATA_COMPONENTS.registerComponentType("temporary_card_expires",
                    builder -> builder
                            .persistent(Codec.LONG));

    /**
     * 临时牌的**获得者 UUID**(2026-10-27 用户裁决:临时牌只能由获得者持有与使用)。
     *
     * <p>语义:发放时写入获得者;此后任何**其他**玩家(哪怕自己也处于女王特权状态)碰到这张牌都算
     * 非法持有 ⇒ 到手即清除。获得者本人失去女王特权效果时,他自己的牌同样被清除 —— 那条由
     * {@code TemporaryCardUtil#tick} 的「无效果 ⇒ 清空」承担,与本组件无关。
     *
     * <p>老存档里没有本组件的临时牌 = **无主牌**,一律按非法持有处理(寿命只有 3:00,
     * 宁可清掉也不给洗白窗口)。
     *
     * <p>**必须** networkSynchronized(与 {@link #TEMPORARY_CARD_EXPIRES} 的「不上网」相反):
     * 1.21.1 的 {@code Slot#mayPlace} 在客户端也会被 {@code MultiPlayerGameMode#handleInventoryMouseClick}
     * 先行预测执行,若客户端读不到 owner 就会把**获得者本人**的临时牌拒绝在卡牌栏外(服务端放行 ⇒
     * 一格延迟与视觉回弹)。owner 只是 UUID,上网成本可忽略,且本组件不上 tooltip。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> TEMPORARY_CARD_OWNER =
            DATA_COMPONENTS.registerComponentType("temporary_card_owner",
                    builder -> builder
                            .persistent(UUIDUtil.CODEC)
                            .networkSynchronized(UUIDUtil.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> RECURRENCE_SERIAL =
            DATA_COMPONENTS.registerComponentType("recurrence_serial",
                    builder -> builder
                            .persistent(UUIDUtil.CODEC)
                            .networkSynchronized(UUIDUtil.STREAM_CODEC));

    // 专属效果牌:获得者 UUID(空表示尚未绑定,首次使用时绑定)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Optional<UUID>>> OWNER_UUID =
            DATA_COMPONENTS.registerComponentType("owner_uuid",
                    builder -> builder
                            .persistent(UUIDUtil.CODEC.optionalFieldOf("id").codec())
                            .networkSynchronized(ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC)));

    /**
     * 专属物品的**获得者显示名**（2026-10-27 用户裁决：强化拒止物品 tooltip 要标明所有者）。
     *
     * <p>为什么不靠 UUID 现查：tooltip 在客户端渲染，按 UUID 反查只认**在线**玩家 ⇒ 所有者离线时
     * 读不到名字。绑定 owner 的那一刻本体必然在线，顺手把名字写进物品，客户端直接读字符串即可。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> OWNER_NAME =
            DATA_COMPONENTS.registerComponentType("owner_name",
                    builder -> builder
                            .persistent(Codec.STRING)
                            .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    // ── 强化拒止（物品形态，2026-10-25 用户裁决）─────────────────────────────
    // 实体被玩家近战 5 次后回收成物品（item/RepulsionItem），三份状态随物品走；客户端要画
    // 耐久条与 tooltip ⇒ 三个都必须 networkSynchronized（否则客户端读到缺省值）。

    /** 关联血量（0..50；缺省 50）。必须等于实体 MAX_HEALTH（event/ModEntityEvents 的 50.0D）。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> REPULSION_HEALTH =
            DATA_COMPONENTS.registerComponentType("repulsion_health",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

    /** 已存活 tick（0..24000；缺省 0）。缺省 0 = 全新装置，总寿命见 RepulsionItem#LIFETIME_TICKS。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> REPULSION_AGE =
            DATA_COMPONENTS.registerComponentType("repulsion_age",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

    /** 该座力场已**实际发放**给放置者的充能层数（0..5；缺省 0）。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> REPULSION_CHARGE =
            DATA_COMPONENTS.registerComponentType("repulsion_charge",
                    builder -> builder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT));

}
