package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 忍者立牌。
 * 被动:每使用 3 张效果牌时(独立计数,与魔法秘典互不关联):
 * - 复制最后一张使用的效果牌并返回到物品栏;
 * - 伤害类效果牌伤害加成 +1(计数器"效果牌伤害增益"累计无上限;作为加成生效时静默上限 120,卸下立牌重置)。
 * 被动计数只保存在附件 {@code komachi_use_count} 中,<b>不再用任何效果承载/显示</b>
 * (原「忍者立牌出牌」计数效果 komachi_count 已删除)。
 *
 * <p>主动(忍术连击)= <b>一次性</b>:只把<b>当前出牌轮</b>的可出牌数 +1
 * ({@link EffectCardPeriod#grantBonusPlay});不累积、不跨轮保留、不产生任何常驻状态,
 * 周期结束时由 {@link EffectCardPeriod} 的出牌轮清理统一归零。
 * 效果牌冷却期间也可使用忍术连击，为本轮追加出牌次数。
 * 释放前置(任一不满足即不释放,
 * 且<b>不消耗</b>主动技能冷却 —— performSkill 以 SUCCESS 判定是否起冷却):
 * <ol>
 *   <li>出牌数上限已达封顶 {@link AstralGameplayConstants#MAX_EFFECT_CARD_PLAYS} → 拒绝(+1 无意义,且不得绕过封顶);</li>
 *   <li>本轮已授予过这次 +1 → 拒绝(一次性;同一轮内不叠加)。</li>
 * </ol>
 * 主动技能自身冷却中的拒绝仍由 {@link BaseSignItem#performSkillForCurio} 统一处理。
 */
@Mod.EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class KomachiSignItem extends BaseSignItem {
    /** 锁定(生效中)态的宽限时长(1:00):期内未出任何效果牌 ⇒ 强制重置出牌状态并起主动冷却 */
    public static final int LOCK_GRACE_TICKS = 1200;
    private static final String ACTOR_LOCK_ACTIVE = "astral_dice:komachi_lock_active";
    private static final String ACTOR_LOCK_PLAYED = "astral_dice:komachi_lock_played";
    private static final String ACTOR_LOCK_GRACE = "astral_dice:komachi_lock_grace";
    private static final String ACTOR_LOCK_LAST_TICK = "astral_dice:komachi_lock_last_tick";

    public KomachiSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        // 卸下立牌:重置被动计数与效果牌伤害增益(计数只存附件,无效果需要移除)。
        // 注意:出牌轮的一次性 +1 属于**出牌轮状态**(授予即已消耗),不随立牌装卸回收——
        // 若在此清除,会造成"上限在周期中途下降"的不变量违例(见 EffectCardPeriod#tick)。
        ModAttachments.setKomachiUseCount(player, 0);
        ModAttachments.setKomachiDamageBonus(player, 0);
    }

    @Override
    public void clearEntitySignData(net.minecraft.world.entity.LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        ModAttachments.setKomachiUseCount(holder, 0);
        ModAttachments.setKomachiDamageBonus(holder, 0);
    }

    /**
     * 是否佩戴本立牌(饰品槽)。死亡保留的累计值只在佩戴时作为加成生效——
     * 判定入口统一在 {@code SpellDamageRegistry},禁止在别处直接读原附件值做加成或显示加成。
     */
    public static boolean isEquipped(Player player) {
        return isEquipped((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        return SignEquipCheck.isEquipped(player, ModItems.KOMACHI_SIGN.get());
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        // 主动(忍术连击):一次性 —— 仅当前出牌轮 +1 张出牌数。释放前置见类注释(两条)。
        if (EffectCardPeriod.getMaxAllowed(player) >= AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS) {
            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.komachi_active_capped",
                    AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS);
            return InteractionResultHolder.fail(stack);
        }
        // 一次性授予:本轮已授予过则不再释放(不消耗主动技能冷却)
        if (!EffectCardPeriod.grantBonusPlay(player)) {
            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.komachi_active_used");
            return InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.success(stack);
    }

    /**
     * 第二批「三态化」第 4 条:忍者主动触发后**不立即进冷却**,锁定跟随出牌周期 ——
     * 冷却从"该轮出牌状态完全重置那一刻"开始({@link #onEffectCardRoundReset} →
     * {@code BaseSignItem#endLockAndStartCooldown})。宽限 1:00 从触发主动起算:
     * 期内自始至终未出任何效果牌 ⇒ 强制重置出牌状态并起冷却(见 {@code BaseSignItem#tickSignActiveLock})。
     * 锁定标记沿用 {@link BaseSignItem#KOMACHI_LOCK_ID},硬上界为 0(无自身计时器)。
     */
    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        beginActiveLock(player, BaseSignItem.KOMACHI_LOCK_ID, 0L);
        ModAttachments.setSignActiveLockGraceEnd(player, now + LOCK_GRACE_TICKS);
        return true;
    }

    // 主动技能 ActionBar:出牌数+1 与剩余出牌数(注册到主动技能响应事件)
    @SubscribeEvent
    public static void onSignActiveTriggered(com.merlinkitsune.starengine.event.SignActiveTriggeredEvent event) {
        if (event.getSignStack().is(ModItems.KOMACHI_SIGN.get())) {
            Player player = event.getPlayer();
            int remaining = Math.max(0,
                    com.merlinkitsune.astral_dice.item.card.EffectCardPeriod.getMaxAllowed(player)
                            - com.merlinkitsune.astral_dice.item.card.EffectCardPeriod.getPlayCount(player));
            sendSignActionBar(player, "msg.astral_dice.komachi_active", remaining);
            event.setHandled();
        }
    }

    // 每用 3 张效果牌，复制最后一张，并累计效果牌与筹码的伤害加成。
    public static void onEffectCardUsed(Player player, String cardType) {
        if (player.level().isClientSide()) return;
        if (!SignEquipCheck.isEquipped(player, ModItems.KOMACHI_SIGN.get())) return;

        int count = ModAttachments.getKomachiUseCount(player) + 1;
        ModAttachments.setKomachiUseCount(player, count);
        ModAttachments.setKomachiLastCard(player, cardType);
        if (count >= 3) {
            // 1. 复制最后一张使用的效果牌并返回到物品栏
            // 读回附件中的「最后一张效果牌」记录作为唯一来源(方法参数仅作兜底),保证跨周期/跨会话一致
            String lastCardType = ModAttachments.getKomachiLastCard(player);
            if (lastCardType == null || lastCardType.isEmpty()) lastCardType = cardType;
            // 复制的专属效果牌由 createCopyFor 统一绑定获得者(单一入口,杜绝漏绑)
            ItemStack card = BaseEffectCardItem.createCopyFor(lastCardType, player);
            if (!card.isEmpty()) {
                VitaminPillChipItem.giveCard(player, card);
                if (card.isEmpty() && Attempt.take(player, "copies") != null) Adv.award(player, "h35");
            }
            ModAttachments.setKomachiDamageBonus(player,
                    ModAttachments.getKomachiDamageBonus(player) + 1);
            ModAttachments.setKomachiUseCount(player, 0);
        }
    }

    public static void onEffectCardUsed(net.minecraft.world.entity.LivingEntity actor, String cardType) {
        if (actor instanceof Player player) {
            onEffectCardUsed(player, cardType);
            return;
        }
        if (actor == null || actor.level().isClientSide()) return;
        if (!SignEquipCheck.isEquipped(actor, ModItems.KOMACHI_SIGN.get())) return;

        int count = ModAttachments.getKomachiUseCount(actor) + 1;
        ModAttachments.setKomachiUseCount(actor, count);
        ModAttachments.setKomachiLastCard(actor, cardType);
        if (count >= 3) {
            String lastCardType = ModAttachments.getKomachiLastCard(actor);
            if (lastCardType == null || lastCardType.isEmpty()) lastCardType = cardType;
            ItemStack card = BaseEffectCardItem.createCopyFor(lastCardType, actor);
            if (!card.isEmpty()
                    && !com.merlinkitsune.astral_dice.target.PlayerLikeTargets.giveCardFrom(actor, actor, card)
                    && !card.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(
                        actor.level(), actor.getX(), actor.getY(), actor.getZ(), card);
            }
            ModAttachments.setKomachiDamageBonus(actor,
                    ModAttachments.getKomachiDamageBonus(actor) + 1);
            ModAttachments.setKomachiUseCount(actor, 0);
        }
    }

    static int computeActorLockTicks(boolean active, boolean played, int graceTicks, long deadline, long now) {
        return Tier1SignLogic.computeKomachiActorLockTicks(active, played, graceTicks, deadline, now);
    }

    private static int readActorLockTicks(net.minecraft.world.entity.LivingEntity actor) {
        if (actor == null || actor instanceof Player) return 0;
        var tag = actor.getPersistentData();
        return computeActorLockTicks(
                tag.getBoolean(ACTOR_LOCK_ACTIVE),
                tag.getBoolean(ACTOR_LOCK_PLAYED),
                tag.getInt(ACTOR_LOCK_GRACE),
                ModAttachments.getEffectCardCooldownEnd(actor),
                actor.level().getGameTime());
    }

    @Override
    protected int actorLockTicks(net.minecraft.world.entity.LivingEntity actor) {
        return readActorLockTicks(actor);
    }

    public static boolean isActorGraceExpired(net.minecraft.world.entity.LivingEntity actor) {
        if (actor == null || actor instanceof Player) return false;
        var tag = actor.getPersistentData();
        return tag.getBoolean(ACTOR_LOCK_ACTIVE) && !tag.getBoolean(ACTOR_LOCK_PLAYED)
                && tag.getInt(ACTOR_LOCK_GRACE) <= 0;
    }

    static void tickActorLock(net.minecraft.world.entity.LivingEntity actor) {
        if (actor == null || actor instanceof Player || actor.level().isClientSide()) return;
        var tag = actor.getPersistentData();
        if (!tag.getBoolean(ACTOR_LOCK_ACTIVE) || tag.getBoolean(ACTOR_LOCK_PLAYED)) return;
        long now = actor.level().getGameTime();
        if (tag.contains(ACTOR_LOCK_LAST_TICK) && tag.getLong(ACTOR_LOCK_LAST_TICK) == now) return;
        tag.putLong(ACTOR_LOCK_LAST_TICK, now);
        int grace = tag.getInt(ACTOR_LOCK_GRACE);
        if (grace > 0) {
            tag.putInt(ACTOR_LOCK_GRACE, grace - 1);
        }
    }

    static void reconcileActorLock(net.minecraft.world.entity.LivingEntity actor) {
        if (actor == null || actor instanceof Player || actor.level().isClientSide()) return;
        var tag = actor.getPersistentData();
        if (!tag.getBoolean(ACTOR_LOCK_ACTIVE)) return;
        if (readActorLockTicks(actor) > 0) return;
        tag.remove(ACTOR_LOCK_ACTIVE);
        tag.remove(ACTOR_LOCK_PLAYED);
        tag.remove(ACTOR_LOCK_GRACE);
        tag.remove(ACTOR_LOCK_LAST_TICK);
        ModAttachments.setEffectCardBonusPlays(actor, 0);
        ModAttachments.setEffectCardPlayCount(actor, 0);
        ModAttachments.setEffectCardCooldownEnd(actor, 0L);
        ModAttachments.setFuCardCycleBonus(actor, 0);
        ModAttachments.setLivingPageCycleBonus(actor, 0);
        ModAttachments.setRepulsionCycleBonus(actor, 0);
    }

    public static void onActorCardCommitted(net.minecraft.world.entity.LivingEntity actor) {
        if (actor == null || actor instanceof Player || actor.level().isClientSide()) return;
        var tag = actor.getPersistentData();
        if (tag.getBoolean(ACTOR_LOCK_ACTIVE)) {
            tag.putBoolean(ACTOR_LOCK_PLAYED, true);
            tag.putInt(ACTOR_LOCK_GRACE, 0);
        }
    }

    public static boolean canActivateForEntity(net.minecraft.world.entity.LivingEntity actor) {
        if (actor == null || actor.level().isClientSide() || !isEquipped(actor)) return false;
        var cycle = com.merlinkitsune.astral_dice.item.card.ActorCards.cycle(actor);
        if (cycle.maximum() >= AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS) return false;
        long now = actor.level().getGameTime();
        long deadline = ModAttachments.getEffectCardCooldownEnd(actor);
        return ModAttachments.getEffectCardBonusPlays(actor) <= 0 || (deadline > 0 && deadline <= now);
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        if (!canActivateForEntity(owner)) return false;
        long now = owner.level().getGameTime();
        long deadline = ModAttachments.getEffectCardCooldownEnd(owner);
        if (deadline > 0 && deadline <= now) {
            ModAttachments.setEffectCardPlayCount(owner, 0);
            ModAttachments.setEffectCardCooldownEnd(owner, 0L);
            ModAttachments.setFuCardCycleBonus(owner, 0);
            ModAttachments.setLivingPageCycleBonus(owner, 0);
            ModAttachments.setRepulsionCycleBonus(owner, 0);
        }
        ModAttachments.setEffectCardBonusPlays(owner, 1);
        var tag = owner.getPersistentData();
        tag.putBoolean(ACTOR_LOCK_ACTIVE, true);
        tag.putBoolean(ACTOR_LOCK_PLAYED, false);
        tag.putInt(ACTOR_LOCK_GRACE, LOCK_GRACE_TICKS);
        tag.remove(ACTOR_LOCK_LAST_TICK);
        return SignEntitySkills.ok("komachi", owner, LOCK_GRACE_TICKS);
    }
}
