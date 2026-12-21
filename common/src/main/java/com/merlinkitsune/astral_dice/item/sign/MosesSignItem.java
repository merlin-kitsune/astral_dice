package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.effect.WeaknessRevealEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import java.util.Optional;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 枪匠立牌。只有施加者能锁定目标骰点、消耗破绽。 */
public class MosesSignItem extends BaseSignItem
        implements SignHooks.DodgeCounter {
    private static final Logger LOGGER = LoggerFactory.getLogger(MosesSignItem.class);
    private static final String BROKEN_EFFECT_ID = "astral_dice:moses_broken";
    public static final int COUNTER_PER_MARK = 1;

    static {
        TargetSelectionRegistry.register(new TargetSelectionAction() {
            @Override
            public String id() {
                return "moses_apply_broken";
            }

            @Override
            public TargetType targetType() {
                return TargetType.ENEMY_OR_RIVAL;
            }

            @Override
            public void onStarted(ServerPlayer player) {
                // 进入选择模式瞬间的「请选择敌对目标」提示(门控后提示点 = 会话开始,而非确认之后)
                sendReadyPrompt(player);
            }

            @Override
            public void apply(ServerPlayer player, LivingEntity target) {
                if (!applyBroken(player, target)) return;
                recordActiveCooldown(player, "astral_dice:moses_sign");
                CurrentCoreChipItem.onActiveSkillUsed(player);
                LOGGER.debug("[Astral Dice][TargetSelection] moses_apply_broken applied to {}({}) by {}",
                        target.getId(), target.getName().getString(), player.getName().getString());
            }
        });
    }

    public MosesSignItem(Properties properties) {
        super(properties);
    }

    public static void sendReadyPrompt(Player player) {
        if (player instanceof ServerPlayer) {
            sendSignActionBar(player, "msg.astral_dice.moses_ready");
        }
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        DiceCombatEvents.cancelWeaknessRevealDecay(player);
        WeaknessRevealEffect.removeAll(player);
    }

    @Override
    protected String selectorActionId() {
        return "moses_apply_broken";
    }

    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity player) {
        return SignEquipCheck.isEquipped(player, ModItems.MOSES_SIGN.get());
    }

    /** 施加破绽。已有归属的破绽或施加失败时保留当前冷却。 */
    public static boolean applyBroken(Player player, LivingEntity target) {
        return applyBroken((LivingEntity) player, target);
    }

    static boolean canApplyBroken(LivingEntity player, LivingEntity target) {
        if (player == null || player.level().isClientSide() || !player.isAlive() || !isEquipped(player)) return false;
        if (target == null || target == player || target.level() != player.level() || !target.isAlive()) return false;
        return PartyRelations.isHostileTo(player, target)
                && (!target.hasEffect(ModEffects.control(SignControls.Kind.BROKEN))
                || ModAttachments.getMosesBrokenSource(target).isEmpty());
    }

    static boolean applyBroken(LivingEntity player, LivingEntity target) {
        if (!canApplyBroken(player, target)) return false;
        if (target.hasEffect(ModEffects.control(SignControls.Kind.BROKEN))) {
            // Older saves have no caster on this effect and can receive a new mark.
            ModEffectRemoval.remove(target, ModEffects.control(SignControls.Kind.BROKEN));
            if (target.hasEffect(ModEffects.control(SignControls.Kind.BROKEN))) return false;
        }
        if (!target.addEffect(new MobEffectInstance(ModEffects.control(SignControls.Kind.BROKEN),
                MobEffectInstance.INFINITE_DURATION, 0, false, true))) return false;
        ModAttachments.setMosesBrokenSource(target, Optional.of(player.getUUID()));
        SignControls.applied(player, target, SignControls.Kind.BROKEN);
        forgetMarkTimer(target);
        if (player instanceof Player owner) sendSignActionBar(owner, "msg.astral_dice.moses_apply");
        return true;
    }

    /** 锁零只读。被标记者进攻时，单纯被闪避不会消耗破绽。 */
    public static boolean locksRoll(Player owner, LivingEntity target) {
        return locksRoll((LivingEntity) owner, target);
    }

    public static boolean locksRoll(LivingEntity owner, LivingEntity target) {
        if (owner == null || target == null) return false;
        var mark = target.getEffect(ModEffects.control(SignControls.Kind.BROKEN));
        return mark != null && mark.isInfiniteDuration()
                && ModAttachments.getMosesBrokenSource(target).filter(owner.getUUID()::equals).isPresent()
                && isEquipped(owner) && PartyRelations.isHostileTo(owner, target);
    }

    /** 仅在攻击或反击确实扣除生命或伤害吸收后调用。 */
    public static void confirmAttack(Player owner, LivingEntity target) {
        confirmAttack((LivingEntity) owner, target);
    }

    public static void confirmAttack(LivingEntity owner, LivingEntity target) {
        if (!locksRoll(owner, target)) return;
        if (removeBroken(target)) CounterStateManager.grantEntity(owner, COUNTER_PER_MARK);
    }

    static boolean removeBroken(LivingEntity target) {
        var effect = ModEffects.control(SignControls.Kind.BROKEN);
        ModEffectRemoval.remove(target, effect);
        if (target.hasEffect(effect)) return false;
        ModAttachments.setMosesBrokenSource(target, Optional.empty());
        forgetMarkTimer(target);
        return true;
    }

    private static void forgetMarkTimer(LivingEntity target) {
        if (target instanceof Player player) EffectTimerGuard.forget(player, BROKEN_EFFECT_ID);
    }

    /** 闪避成功和实际触发反击分别奖励一层。 */
    public static void onDodgeCounter(Player player, LivingEntity target) {
        onDodgeCounter((LivingEntity) player, target);
    }

    public static void onDodgeCounter(LivingEntity player, LivingEntity target) {
        if (player == null || player.level().isClientSide() || target == null || target == player) return;
        if (isEquipped(player)) {
            WeaknessRevealEffect.addStacks(player, WeaknessRevealEffect.STACKS_PER_TRIGGER);
        }
    }

    @Override
    public void handleDodgeCounter(Player player, LivingEntity target) {
        onDodgeCounter(player, target);
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("moses", owner, "needs_player_session");
    }
}
