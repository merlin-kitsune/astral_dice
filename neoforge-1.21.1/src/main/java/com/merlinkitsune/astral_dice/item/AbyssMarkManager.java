package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.AbyssMarkEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 「渊蚀印记」管理器（机制照抄 {@link MarkManager} 的「每层独立计时 + 到期下一 tick 降 1 层」）。
 *
 * <p>数据只存在目标身上的 {@code abyss_mark} 效果里：amplifier = 层数 - 1。施加 = 层数 +1 并**重置**
 * 为完整 2:00；自然到期 = 层数 -1（>1 层时重新施加低一层、同样 2:00）。
 *
 * <p>为什么降层不在 {@code MobEffectEvent.Expired} 里直接写：原版在 {@code iterator.remove()}
 * 之前发 Expired，此刻旧的高层实例仍在 activeEffects —— 直接 addEffect 低层会被
 * {@code MobEffectInstance#update} 忽略（只进 hiddenEffect）随后随旧实例一起消失，
 * 表现为「印记整层消失」。故统一登记到下一 tick 的 {@code ServerTickEvent.Post} 末尾补写。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class AbyssMarkManager {

    /** 施加上限（与 {@link AbyssMarkEffect#MAX_STACKS} 同源）。 */
    public static final int MAX_STACKS = AbyssMarkEffect.MAX_STACKS;

    /** 每层持续时间：2:00。 */
    public static final int DURATION_TICKS = AbyssMarkEffect.DURATION_TICKS;

/** 目标实体 tag：记录施印者 UUID（scoreboard tag 跨三线持久化）。 */
    private static final String OWNER_TAG_PREFIX = "astral_dice_abyss_owner:";

    /** 佩戴者攻击力修饰符的固定 key。 */
    public static final String ATTACK_BONUS_KEY = "sykes_abyss_attack";

    private static final String BONUS_COUNT = "astral_dice:sykes_bonus_count";
    private static final String BONUS_END = "astral_dice:sykes_bonus_end";

    private record PendingDecay(LivingEntity entity, int amplifier) {
    }

    private static final List<PendingDecay> PENDING_DECAY = new ArrayList<>();

    private AbyssMarkManager() {
    }

    /** 施加 1 层（已满层则只重置时长）。返回施加后的层数。 */
    public static int apply(LivingEntity target) {
        return apply(target, null);
    }

    /**
     * 施加 1 层并绑定施印者。
     *
     * <p>绑定规则：目标尚未绑定施印者时，第一个施印者绑定成功（印记自然到期不会解除绑定）；
     * 已有其他玩家的印记时**不改绑定**，但这次施加仍然照常 +1 层（区域/触须加层不会被吞）。
     */
    private static LivingEntity resolveCaster(net.minecraft.server.level.ServerLevel level, java.util.UUID owner) {
        if (level == null || owner == null) return null;
        var player = level.getServer().getPlayerList().getPlayer(owner);
        if (player != null) return player;
        if (level.getEntity(owner) instanceof LivingEntity living) return living;
        for (net.minecraft.server.level.ServerLevel world : level.getServer().getAllLevels()) {
            if (world != level && world.getEntity(owner) instanceof LivingEntity living) return living;
        }
        return null;
    }

    public static int apply(LivingEntity target, java.util.UUID owner) {
        if (target.level().isClientSide() || !target.isAlive()) return 0;
        var existing = target.getEffect(ModEffects.ABYSS_MARK);
        var bound = getOwner(target);
        int amplifier = existing == null ? 0 : Math.min(existing.getAmplifier() + 1, MAX_STACKS - 1);
        boolean applied = target.addEffect(new MobEffectInstance(ModEffects.ABYSS_MARK, DURATION_TICKS, amplifier, false, true));
        if (applied && owner != null && bound == null) {
            setOwner(target, owner);
            if (target.level() instanceof net.minecraft.server.level.ServerLevel level) {
                LivingEntity caster = resolveCaster(level, owner);
                if (caster != null && com.merlinkitsune.astral_dice.item.sign.SykesSignItem.wearsSign(caster)) {
                    var data = caster.getPersistentData();
                    data.putInt(BONUS_COUNT, countMarkedFor(caster) + 1);
                    data.putLong(BONUS_END, caster.level().getGameTime() + DURATION_TICKS);
                    if (CurioSlotUtil.hasDiceEquipped(caster)) refreshAttackBonus(caster);
                }
            }
        }
        return getStacks(target);
    }

    /** 当前层数（无印记返回 0）。 */
    public static int getStacks(LivingEntity target) {
        MobEffectInstance existing = target.getEffect(ModEffects.ABYSS_MARK);
        return existing != null ? Math.min(existing.getAmplifier() + 1, MAX_STACKS) : 0;
    }

    /** 每层 +1 点的额外伤害（魔渊幼体 / 魔渊触须共用）。 */
    public static int bonusDamage(LivingEntity target) {
        return Math.min(getStacks(target), MAX_STACKS);
    }

    @SubscribeEvent
    public static void onMarkExpired(MobEffectEvent.Expired event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.getEffect() == null || effect.getEffect().value() != ModEffects.ABYSS_MARK.get()) {
            return;
        }
        if (effect.getAmplifier() > 0) {
            PENDING_DECAY.add(new PendingDecay(entity, effect.getAmplifier() - 1));
            return;
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING_DECAY.isEmpty()) return;
        List<PendingDecay> pending = new ArrayList<>(PENDING_DECAY);
        PENDING_DECAY.clear();
        for (PendingDecay p : pending) {
            LivingEntity entity = p.entity();
            if (entity == null || entity.isRemoved() || !entity.isAlive()) continue;
            if (entity.level().isClientSide()) continue;
            entity.addEffect(new MobEffectInstance(ModEffects.ABYSS_MARK, DURATION_TICKS, p.amplifier(), false, true));
        }
    }

    /** 目标身上绑定的施印者（无绑定返回 null）。 */
    public static java.util.UUID getOwner(LivingEntity target) {
        for (String tag : target.getTags()) {
            if (tag.startsWith(OWNER_TAG_PREFIX)) {
                try {
                    return java.util.UUID.fromString(tag.substring(OWNER_TAG_PREFIX.length()));
                } catch (IllegalArgumentException ignored) {
                    // 脏 tag 当作没有绑定
                }
            }
        }
        return null;
    }

    /** 清掉目标身上所有施印者 tag（只动本机制自己的前缀）。 */
    public static void clearOwner(LivingEntity target) {
        for (String tag : new ArrayList<>(target.getTags())) {
            if (tag.startsWith(OWNER_TAG_PREFIX)) {
                target.removeTag(tag);
            }
        }
    }

    private static void setOwner(LivingEntity target, java.util.UUID owner) {
        clearOwner(target);
        target.addTag(OWNER_TAG_PREFIX + owner);
    }

    /** 卸下立牌时清除施印加成及其计时。 */
    public static void clearOwnerBonus(net.minecraft.world.entity.player.Player player) {
        clearOwnerBonus((LivingEntity) player);
    }

    public static void clearOwnerBonus(LivingEntity holder) {
        if (holder == null) return;
        holder.getPersistentData().remove(BONUS_COUNT);
        holder.getPersistentData().remove(BONUS_END);
        clearAttackBonus(holder);
    }

    public static int countMarkedFor(net.minecraft.world.entity.player.Player player) {
        return countMarkedFor((LivingEntity) player);
    }

    public static int countMarkedFor(LivingEntity holder) {
        if (holder == null) return 0;
        var data = holder.getPersistentData();
        return holder.level().getGameTime() < data.getLong(BONUS_END) ? data.getInt(BONUS_COUNT) : 0;
    }

    /** 按未到期的施印攻击增益刷新佩戴者攻击力（0 时自动移除修饰符）。 */
    public static void refreshAttackBonus(net.minecraft.world.entity.player.Player player) {
        refreshAttackBonus((LivingEntity) player);
    }

    public static void refreshAttackBonus(LivingEntity holder) {
        if (holder == null) return;
        int count = com.merlinkitsune.astral_dice.item.sign.SykesSignItem.wearsSign(holder) ? countMarkedFor(holder) : 0;
        com.merlinkitsune.astral_dice.component.ModAttachments.setSykesAttackBonus(holder, count);
        com.merlinkitsune.astral_dice.item.sign.SignAttributeUtil.apply(holder,
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                ATTACK_BONUS_KEY, count, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE);
    }

    /** 卸下立牌 / 骰子失效时清掉攻击力加成。 */
    public static void clearAttackBonus(net.minecraft.world.entity.player.Player player) {
        clearAttackBonus((LivingEntity) player);
    }

    public static void clearAttackBonus(LivingEntity holder) {
        if (holder == null) return;
        com.merlinkitsune.astral_dice.component.ModAttachments.setSykesAttackBonus(holder, 0);
        com.merlinkitsune.astral_dice.item.sign.SignAttributeUtil.remove(holder,
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, ATTACK_BONUS_KEY);
    }


    /** 目标死亡时解除印记绑定。 */
    @SubscribeEvent
    public static void onMarkedDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        java.util.UUID owner = getOwner(entity);
        if (owner == null) return;
        clearOwner(entity);
    }

    /** 调试/取证辅助：给目标施满 20 层（供探针使用，不在玩法路径上）。 */
    public static void fillStacks(LivingEntity target) {
        target.addEffect(new MobEffectInstance(ModEffects.ABYSS_MARK, DURATION_TICKS, MAX_STACKS - 1, false, true));
    }

    /** 慢速与印记无关，保留常量引用避免未使用导入告警。 */
    static final net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> SLOW_REF = MobEffects.MOVEMENT_SLOWDOWN;
}
