package com.merlinkitsune.astral_dice.component;

import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.UUID;

import com.merlinkitsune.starengine.component.ItemDataKey;
/**
 * 1.20.1 Forge 数据组件 shim:常量名与 1.21 分支的 {@code ModDataComponents} 一一对应,
 * 内部由 {@link ItemDataKey}(ItemStack NBT)承载;1.21 的 networkSynchronized 语义
 * 由 ItemStack NBT 自动同步承担(1.20.1 物品 NBT 随物品同步)。
 */
public class ModDataComponents {
    public static final ItemDataKey<WeaponEnhancement> WEAPON_ENHANCEMENT =
            ItemDataKey.create("weapon_enhancement", WeaponEnhancement.CODEC);



    public static final ItemDataKey<Integer> SIGN_LEVEL =
            ItemDataKey.create("sign_level", Codec.intRange(0, SignLevelUpgrade.MAX_LEVEL));

    public static final ItemDataKey<Boolean> SIGN_SHOP_REFRESH_PENDING =
            ItemDataKey.create("sign_shop_refresh_pending", Codec.BOOL);

    public static final ItemDataKey<Boolean> SIGN_AWAKENED =
            ItemDataKey.create("sign_awakened", Codec.BOOL);

    // 护法立牌(misaki):触发骰神赐福累计的被动层数(最大 3 层)
    public static final ItemDataKey<Integer> MISAKI_SIGN_STACKS =
            ItemDataKey.create("misaki_sign_stacks", Codec.INT);

    // 已保存的剩余次数优先，未记录时按当前卡牌参数取默认值。
    public static final ItemDataKey<Integer> CARD_USES =
            ItemDataKey.withItemDefault("card_uses", Codec.INT,
                    item -> item instanceof com.merlinkitsune.astral_dice.item.card.CardItem cardItem
                            ? AppliedStone.defaultUses(cardItem.getCardType())
                            : null);


    public static final ItemDataKey<Integer> PADMAN_ATK_BONUS =
            ItemDataKey.create("padman_atk_bonus", Codec.INT);

    public static final ItemDataKey<Integer> PADMAN_DEF_BONUS =
            ItemDataKey.create("padman_def_bonus", Codec.INT);


    // 上班族立牌:被动攻防数值上次刷新的游戏时刻(用于主动重置计时器)
    public static final ItemDataKey<Long> PADMAN_LAST_REFRESH =
            ItemDataKey.create("padman_last_refresh", Codec.LONG);

    // 上班族立牌:赐福期间骰点为1时置位,下次攻击骰点必为6
    public static final ItemDataKey<Boolean> PADMAN_FORCE_SIX =
            ItemDataKey.create("padman_force_six", Codec.BOOL);

    public static final ItemDataKey<Boolean> PADMAN_ACTIVE_SPEED =
            ItemDataKey.create("padman_active_speed", Codec.BOOL);

    public static final ItemDataKey<String> PADMAN_OWNER =
            ItemDataKey.create("padman_owner", Codec.STRING);

    public static final ItemDataKey<Integer> JASMINE_ATK_BONUS =
            ItemDataKey.create("jasmine_atk_bonus", Codec.INT);

    public static final ItemDataKey<Integer> JASMINE_DEF_BONUS =
            ItemDataKey.create("jasmine_def_bonus", Codec.INT);


    /**
     * 临时牌标记(绿洲女王 nardis 主动「女王特权」):带此 NBT 键的卡牌为「临时牌」——
     * 只有 3:00 有效期、不可丢弃、不可移入其它容器、带附魔光效,效果结束即整体清空。
     *
     * <p>装备进骰子后**不会**丢失临时性:装配会销毁物品栈,标记改由
     * {@link AppliedStone#temporary()} 承载,两者由 {@code screen/CardInventoryMenu} 双向透传
     * (见 {@link AppliedStone} 的类注释)。
     *
     * <p>1.20.1 落点:1.21 的 {@code DataComponentType<Boolean>} 在这里由 {@link ItemDataKey}
     * (ItemStack NBT)承载 —— 读写签名为 {@code get(stack)} / {@code set(stack, v)} /
     * {@code remove(stack)}(不是 1.21 的 {@code stack.get(KEY.get())} 形式)。
     * 未写入 NBT 前 {@code get} 返回 {@code null},故判定必须用 {@code Boolean.TRUE.equals(...)}。
     */
    public static final ItemDataKey<Boolean> TEMPORARY_CARD =
            ItemDataKey.create("temporary_card", Codec.BOOL);

    /** A returned physical card may build scales again, but cannot earn another Token pair. */
    public static final ItemDataKey<Boolean> QUIVER_REFUND =
            ItemDataKey.create("quiver_refund", Codec.BOOL);

    /**
     * 临时牌的**到期刻**(绝对 gameTime;{@code 0} = 未设限,判据见
     * {@code item/card/TemporaryCardUtil#NO_EXPIRY})。
     *
     * <p>为什么必须存在物品上、以及语义与对齐时机:见 1.21.1 侧同键的说明 —— 第三方容器
     * (AE2 存储总线 / 机械动力物品舱口)**不经槽位校验**地收走临时牌后,玩家级效果实例就够不着它,
     * 牌只能自带到期刻才能在取回时自毁。骰子已装配的牌不写本键(那份临时性在
     * {@code AppliedStone#temporary()})。
     *
     * <p>1.20.1 形态:未写入 NBT 前 {@code get} 返回 {@code null} ⇒ 读取一律
     * {@code getOrDefault(stack, 0L)},写入走 {@code set(stack, v)}。
     */
    public static final ItemDataKey<Long> TEMPORARY_CARD_EXPIRES =
            ItemDataKey.create("temporary_card_expires", Codec.LONG);

    // 临时牌的获得者 UUID(2026-10-27 用户裁决:临时牌只能由获得者持有与使用)。
    // 未写入 NBT 前 get 返回 null = 无主(老存档)⇒ 按「非本人持有」清掉;纯服务端判定,客户端不读。
    public static final ItemDataKey<UUID> TEMPORARY_CARD_OWNER =
            ItemDataKey.create("temporary_card_owner", UUIDUtil.CODEC);

    public static final ItemDataKey<UUID> RECURRENCE_SERIAL =
            ItemDataKey.create("recurrence_serial", UUIDUtil.CODEC);

    // 专属效果牌:获得者 UUID(空表示尚未绑定,首次使用时绑定)
    public static final ItemDataKey<Optional<UUID>> OWNER_UUID =
            ItemDataKey.create("owner_uuid", UUIDUtil.CODEC.optionalFieldOf("id").codec());

    // 专属物品:获得者显示名。tooltip 在客户端渲染,按 UUID 反查只认在线玩家,
    // 故绑定时一并写名字;空串 = 未绑定 / 名字缺失(tooltip 显示「未知」)。
    public static final ItemDataKey<String> OWNER_NAME =
            ItemDataKey.create("owner_name", Codec.STRING);

    // 强化拒止物品形态:回收进物品时带走的三份状态 —— 关联血量 / 已存活 tick / 已发放充能。
    // 1.20.1 由 ItemDataKey(ItemStack NBT)承载,随物品同步到客户端(据此画耐久条与 tooltip)。
    public static final ItemDataKey<Integer> REPULSION_HEALTH =
            ItemDataKey.create("repulsion_health", Codec.INT);

    public static final ItemDataKey<Integer> REPULSION_AGE =
            ItemDataKey.create("repulsion_age", Codec.INT);

    public static final ItemDataKey<Integer> REPULSION_CHARGE =
            ItemDataKey.create("repulsion_charge", Codec.INT);




    private ModDataComponents() {
    }

    /** 兼容 1.21 调用面的快捷读取(存在 NBT 值则读,否则 null)。 */
    public static <T> T get(ItemDataKey<T> key, ItemStack stack) {
        return key.get(stack);
    }
}
