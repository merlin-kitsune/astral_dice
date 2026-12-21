package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.advancement.TrialGoals;
import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.FriendlyHealing;

import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.shop.ShopCardChoiceMenu;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.target.SignSelectionGate;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class EmaSignItem extends BaseSignItem {
    public static final int HIRO_INITIAL_LAYERS = 1;
    public static final String SIGN_ID = "astral_dice:ema_sign";
    public static final String ACTION_ID = "astral_dice:ema_gift";
    public static final int GIFT_DURATION_TICKS = 120 * 20;
    public static final int BATTLE_ATTACK_BONUS = 3;
    public static final float BATTLE_DAMAGE_BONUS = 1.0F;
    public static final float GIFT_HEALING = 4.0F;
    public static final double GIFT_SPEED_BONUS = 0.10D;
    public static final int EFFECT_CARD_THRESHOLD = 5;
    public static final int EXTRA_EFFECT_CARD_PLAYS = 1;
    public static final int UPGRADED_CARD_HEALING = SignSkillUpgrade.EMA_CARD_HEALING.upgradedValue();
    public static final int SHERRY_INITIAL_LAYERS = 2;
    public static final int SHERRY_MINIMUM_LAYERS = 1;
    public static final int HANNA_INITIAL_LAYERS = 1;

    static {
        TargetSelectionRegistry.register(new GiftAction());
    }

    public EmaSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String selectorActionId() {
        return ACTION_ID;
    }

    public static boolean isEquipped(Player player) {
        return player != null && SignEquipCheck.isEquipped(player, ModItems.EMA_SIGN.get());
    }

    public static boolean canTarget(Player player, LivingEntity target) {
        return target != null && target != player && target.isAlive() && !target.isSpectator()
                && target.level() == player.level() && PlayerLikeTargets.isPlayerLike(target)
                && TeamTargets.isFriendly(player, target);
    }

    private static final class GiftAction implements TargetSelectionAction {
        @Override
        public String id() {
            return ACTION_ID;
        }

        @Override
        public TargetType targetType() {
            return TargetType.PLAYER_OR_REGISTERED;
        }

        @Override
        public void apply(ServerPlayer player, LivingEntity target) {
            var pending = SignSelectionGate.take(player, ACTION_ID);
            if (pending == null) return;
            ItemStack equipped = SignEquipCheck.findActiveSign(player, ModItems.EMA_SIGN.get());
            if (equipped.isEmpty() || !isActiveSkillSource(player, equipped) || !canTarget(player, target)) return;
            double range = radius();
            boolean opened = ShopCardChoiceMenu.open(player,
                    () -> isEquipped(player) && isActiveSkillSource(player, equipped)
                            && canTarget(player, target) && player.distanceToSqr(target) <= range * range,
                    card -> {
                        giveGift(player, target, card);
                        completeTargetedSkill(player, pending.stack());
                    });
            if (!opened) sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.ema_no_choice");
        }
    }

    private static void giveGift(ServerPlayer giver, LivingEntity target, ItemStack card) {
        Attempt.begin(target, "giving").source = giver.getUUID();
        boolean battle = ModItems.isCombatCard(card);
        if (target instanceof Player recipient && VitaminPillChipItem.wouldDiscardCreativeCard(recipient, card)) {
            recipient.drop(card, false);
        } else if (!PlayerLikeTargets.giveCard(giver, target, card)) {
            target.spawnAtLocation((net.minecraft.server.level.ServerLevel) target.level(), card);
        }
        Attempt.take(target, "giving");
        if (battle) {
            PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.EMA_BATTLE_GIFT, GIFT_DURATION_TICKS));
        } else {
            FriendlyHealing.heal(giver, target, GIFT_HEALING);
            PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.EMA_SWIFT_GIFT, GIFT_DURATION_TICKS));
        }
        recordActiveCooldown(giver, SIGN_ID);
        CurrentCoreChipItem.onActiveSkillUsed(giver);
    }

    public static boolean giftActive(Player player) {
        return player.hasEffect(ModEffects.EMA_BATTLE_GIFT) || player.hasEffect(ModEffects.EMA_SWIFT_GIFT);
    }
    public static float giftDamageBonus(LivingEntity attacker) {
        return attacker.hasEffect(ModEffects.EMA_BATTLE_GIFT) ? BATTLE_DAMAGE_BONUS : 0.0F;
    }

    /** The hand stack is still present when a card is applied and its play is recorded. */
    public static boolean hasEnoughEffectCards(Player player) {
        int count = 0;
        for (ItemStack item : player.getInventory().getNonEquipmentItems()) {
            if (ModItems.isEffectCard(item)) {
                count += item.getCount();
                if (count > EFFECT_CARD_THRESHOLD) return true;
            }
        }
        return false;
    }

    public static boolean qualifiesForExtraPlay(Player player) {
        return isEquipped(player) && hasEnoughEffectCards(player);
    }

    public static int extraPlaysThisRound(Player player) {
        int bonus = ModAttachments.getEmaCycleBonus(player);
        return bonus > 0 && isEquipped(player) ? bonus : 0;
    }

    public static float cardHealingBonus(Player player, LivingEntity target) {
        int bonus = SignSkillUpgrade.EMA_CARD_HEALING.value(player, 0);
        return bonus > 0 && TeamTargets.isFriendly(player, target) && hasEnoughEffectCards(player) ? bonus : 0.0F;
    }

    public static void copyDeliveredCards(LivingEntity giver, LivingEntity receiver, ItemStack delivered,
                                          boolean fullAudienceEvent) {
        copyDeliveredCards(giver, receiver, delivered, fullAudienceEvent, null);
    }

    static void copyDeliveredCards(LivingEntity giver, LivingEntity receiver, ItemStack delivered,
                                   boolean fullAudienceEvent, java.util.Set<Player> globalEventRecipients) {
        if (delivered.isEmpty() || !ModItems.isCardItem(delivered)) return;
        if (globalEventRecipients != null && !globalEventRecipients.contains(receiver)) return;
        if (giver instanceof Player player && receiver != player && isEquipped(player)
                && (globalEventRecipients == null || globalEventRecipients.contains(player))
                && TeamTargets.isFriendly(player, receiver)) {
            var copy = delivered.copy();
            boolean canReceive = !VitaminPillChipItem.wouldDiscardCreativeCard(player, copy);
            VitaminPillChipItem.giveCopiedCard(player, copy);
            if (canReceive && copy.isEmpty()) {
                var respawn = Attempt.find(receiver, "revival");
                if (respawn != null && player.getUUID().equals(respawn.source)) Adv.pair(player, receiver, "h21");
                var gift = Attempt.find(receiver, "giving");
                if (gift != null && player.getUUID().equals(gift.source))
                    Attempt.begin(receiver, "gift").forTicks(GIFT_DURATION_TICKS).source = player.getUUID();
            }
        }
        if (!fullAudienceEvent || !(receiver instanceof Player recipient)) return;
        for (Player teammate : PartyRelations.collectTeamPlayers(recipient)) {
            if (teammate == giver || !teammate.isAlive()) continue;
            if (globalEventRecipients != null && !globalEventRecipients.contains(teammate)) continue;
            if (isEquipped(teammate)) VitaminPillChipItem.giveCopiedCard(teammate, delivered.copy());
        }
    }

    static boolean hasTeammate(Player player) {
        return hasTeammate((LivingEntity) player);
    }

    static boolean hasTeammate(LivingEntity actor) {
        if (actor == null) return false;
        for (Player teammate : TeamTargets.collectTeamPlayers(actor)) {
            if (teammate.isAlive() && isEquipped(teammate)) return true;
        }
        return false;
    }

    /** Persistent for the current equipment session, including when the player relogs. */
    static boolean beginTeammateEquip(Player player) {
        if (ModAttachments.getEmaTeammateEquip(player) != 0) return false;
        ModAttachments.setEmaTeammateEquip(player, 1);
        return hasTeammate(player);
    }

    static void endTeammateEquip(Player player) {
        Attempt.take(player, "initial");
        Attempt.take(player, "guardian");
        Attempt.take(player, "blessing");
        Attempt.take(player, "reasoning");
        ModAttachments.setEmaTeammateEquip(player, 0);
    }
}
