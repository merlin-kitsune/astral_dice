package com.merlinkitsune.astral_dice.component;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import com.merlinkitsune.astral_dice.combat.CardRegistry;

/**
 * 已插入骰子卡牌栏的卡牌(类型 + 剩余耐久 + 是否为「临时牌」)。
 * 类型定义(费用/耐久/攻防归属/掷骰)统一由 {@link com.merlinkitsune.astral_dice.combat.CardRegistry} 管理,
 * 本 record 仅作为数据载体。
 *
 * <h2>为什么「临时性」必须存在这里(绿洲女王 nardis 批,2026-09-27)</h2>
 * 「装配会**销毁**卡牌物品栈,卸除时由 {@code CardInventoryMenu#syncFromDice} 按 {@code (type, uses)}
 * 重建**全新**栈」—— 见 {@code screen/CardInventoryMenu#saveToDice} 内既有注释。任何**物品级**标记
 * (数据组件 / NBT)都不可能在「插入 → 卸除 → 再插入」之间存活 ⇒ 装配中的临时牌只能靠本 record 的
 * 第 3 个分量承载,并由 {@code CardInventoryMenu} 在**双向**回环里透传(重建栈时补回物品标记、
 * 写回时从栈读回标记),这样卡牌栏 UI 里也能一眼看出哪张是临时牌。
 *
 * <p>{@code CODEC} 的第 3 字段用 {@code optionalFieldOf("temporary", false)}(老存档仍可读);
 * {@code STREAM_CODEC} 追加一列(两线同版本,无跨版本兼容问题)。
 *
 * <p>2026-10-27 追加第 4 分量 {@code owner}(获得者 UUID 字符串):装配态不持有物品栈,获得者只能
 * 记在这里;老存档没有该字段 ⇒ 空串 = 无主 ⇒ 按「非本人持有」清掉
 * (见 {@code TemporaryCardUtil#purgeIllegalEquipped})。
 */
public record AppliedStone(String type, int uses, boolean temporary, String owner, BlessingState blessingState, long mountId,
                           boolean pristine) {
    // 旧存档中闪避反击为无限耐久(Integer.MAX_VALUE)，迁移为当前默认耐久(50)。
    public AppliedStone {
        if (com.merlinkitsune.astral_dice.combat.CardRegistry.DODGE_COUNTER_TYPE.equals(type)
                && uses == Integer.MAX_VALUE) {
            uses = com.merlinkitsune.astral_dice.combat.CardRegistry.defaultUses(type);
        }
    }

    public enum BlessingState {
        ACTIVE, DEFERRED, FIRST_ATTACK_PENDING;

        private static BlessingState byId(int id) {
            return values()[id];
        }
    }

    private static final Codec<BlessingState> BLESSING_STATE_CODEC =
            Codec.intRange(0, BlessingState.values().length - 1).xmap(BlessingState::byId, BlessingState::ordinal);

    public static final Codec<AppliedStone> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("type").forGetter(AppliedStone::type),
                    Codec.INT.fieldOf("uses").forGetter(AppliedStone::uses),
                    Codec.BOOL.optionalFieldOf("temporary", false).forGetter(AppliedStone::temporary),
                    Codec.STRING.optionalFieldOf("owner", "").forGetter(AppliedStone::owner),
                    BLESSING_STATE_CODEC.optionalFieldOf("blessing_state").forGetter(card ->
                            card.blessingState == BlessingState.ACTIVE ? Optional.empty() : Optional.of(card.blessingState)),
                    // 读取早期快照的等待标记，只保存新的三态字段。
                    Codec.BOOL.optionalFieldOf("deferred", false).forGetter(card -> false),
                    Codec.LONG.optionalFieldOf("mount_id", 0L).forGetter(AppliedStone::mountId),
                    // 旧存档只有剩余次数，不能凭它碰巧等于新默认值就当作未使用。
                    Codec.BOOL.optionalFieldOf("pristine", false).forGetter(AppliedStone::pristine)
            ).apply(instance, (type, uses, temporary, owner, state, deferred, mountId, pristine) ->
                    new AppliedStone(type, uses, temporary, owner,
                            state.orElse(deferred ? BlessingState.DEFERRED : BlessingState.ACTIVE), mountId, pristine)));

    public static final StreamCodec<ByteBuf, AppliedStone> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, AppliedStone::type,
            ByteBufCodecs.INT, AppliedStone::uses,
            ByteBufCodecs.BOOL, AppliedStone::temporary,
            ByteBufCodecs.STRING_UTF8, AppliedStone::owner,
            ByteBufCodecs.VAR_INT.map(BlessingState::byId, BlessingState::ordinal), AppliedStone::blessingState,
            ByteBufCodecs.VAR_LONG, AppliedStone::wireMountId,
            AppliedStone::fromWire
    );

    // 装配 ID 始终非负。网络复用符号位传递未使用标记，旧客户端仍可原样回传创造栏物品。
    private long wireMountId() {
        return pristine ? mountId | Long.MIN_VALUE : mountId;
    }

    private static AppliedStone fromWire(String type, int uses, boolean temporary, String owner,
                                         BlessingState state, long wireId) {
        return new AppliedStone(type, uses, temporary, owner, state, wireId & Long.MAX_VALUE, wireId < 0);
    }

    public AppliedStone(String type, int uses, boolean temporary, String owner, BlessingState blessingState, long mountId) {
        this(type, uses, temporary, owner, blessingState, mountId, false);
    }

    public AppliedStone(String type, int uses, boolean temporary, String owner) {
        this(type, uses, temporary, owner, BlessingState.ACTIVE, 0L);
    }

    /** 每次装入生成新标识。重读存档或扣除耐久后，仍能识别同一次装配。 */
    public AppliedStone onEquipment(boolean deferred) {
        return new AppliedStone(type, uses, temporary, owner,
                deferred ? BlessingState.DEFERRED : BlessingState.ACTIVE,
                ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE), pristine);
    }

    public boolean sameMount(AppliedStone other) {
        return mountId == other.mountId && type.equals(other.type)
                && (mountId != 0L || (temporary == other.temporary && owner.equals(other.owner)));
    }

    public boolean deferred() {
        return blessingState == BlessingState.DEFERRED;
    }

    public boolean pendingAttackUse() {
        return blessingState == BlessingState.FIRST_ATTACK_PENDING;
    }

    /** 下次赐福开始时生效。通过受击开启赐福时，在之后的首场骰战攻击中结算这张牌的耐久。 */
    public AppliedStone activateDeferred() {
        BlessingState activeState = "charge".equals(type) ? BlessingState.ACTIVE : BlessingState.FIRST_ATTACK_PENDING;
        return new AppliedStone(type, uses, temporary, owner, activeState, mountId, pristine);
    }

    public AppliedStone withUses(int uses) {
        return new AppliedStone(type, uses, temporary, owner, blessingState, mountId, pristine && uses == this.uses);
    }

    public AppliedStone spendAttackUse() {
        return new AppliedStone(type, uses - 1, temporary, owner, BlessingState.ACTIVE, mountId);
    }

    /**
     * 获得者 UUID(2026-10-27 用户裁决:临时牌只能由获得者持有与使用)。
     *
     * <p>为什么装配态要自带一份:装配会销毁卡牌物品栈,物品上的
     * {@code ModDataComponents#TEMPORARY_CARD_OWNER} 就没了 ⇒ 获得者必须跟着本记录走,
     * 否则「把骰子转手给别人再卸下」就能把别人的牌洗成自己的。
     *
     * @return 空串 / 非法 UUID 串 ⇒ {@code null}(= 无主)
     */
    public java.util.UUID ownerId() {
        if (owner == null || owner.isBlank()) return null;
        try {
            return java.util.UUID.fromString(owner);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static AppliedStone of(String type) {
        return new AppliedStone(type, defaultUses(type), false, "", BlessingState.ACTIVE, 0L, true);
    }

    // 默认耐久:委托 CardRegistry(未注册类型回退 10)
    public static int defaultUses(String type) {
        return com.merlinkitsune.astral_dice.combat.CardRegistry.defaultUses(type);
    }

    // 卡牌费用:委托 CardRegistry(未注册类型回退 1)。必须传真实玩家:meito 折扣要读饰品栏。
    public static int cost(net.minecraft.world.entity.player.Player player, String type) {
        return com.merlinkitsune.astral_dice.combat.CardRegistry.cost(type, player);
    }
}
