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
import com.merlinkitsune.astral_dice.network.ChatNotices;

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

    @Override
    protected boolean usesListTargetSelector() {
        return true;
    }

    @Override
    protected com.merlinkitsune.astral_dice.target.ListTargetRequest createListTargetRequest(
            ServerPlayer player, ItemStack stack) {
        boolean hasTeam = PartyRelations.hasTeam(player);
        com.merlinkitsune.astral_dice.target.ListTargetScope scope = hasTeam
                ? com.merlinkitsune.astral_dice.target.ListTargetScope.TEAMMATES_ONLY
                : com.merlinkitsune.astral_dice.target.ListTargetScope.ALL_PLAYERS;
        return com.merlinkitsune.astral_dice.target.ListTargetRequest.playersAndMaids(
                        ACTION_ID, scope, EmaSignItem::applyListGift)
                .includeSelf(false)
                .requiresDice(true)
                .gateActiveSkill(true)
                .build();
    }

    private static void applyListGift(ServerPlayer player, LivingEntity target) {
        var pending = SignSelectionGate.take(player, ACTION_ID);
        if (pending == null) return;
        ItemStack equipped = SignEquipCheck.findActiveSign(player, ModItems.EMA_SIGN.get());
        if (equipped.isEmpty() || !isActiveSkillSource(player, equipped) || !canListTarget(player, target)) return;
        var validTarget = com.merlinkitsune.astral_dice.target.ListTargetRequest.retain(target);
        boolean opened = ShopCardChoiceMenu.open(player,
                () -> validTarget.getAsBoolean() && isEquipped(player) && isActiveSkillSource(player, equipped)
                        && canListTarget(player, target),
                card -> {
                    giveGift(player, target, card);
                    completeTargetedSkill(player, pending.stack());
                });
        if (!opened) sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.ema_no_choice");
    }

    private static boolean canListTarget(ServerPlayer actor, LivingEntity target) {
        if (actor == null || target == null || target == actor || !target.isAlive() || target.isSpectator()) {
            return false;
        }
        return !PartyRelations.hasTeam(actor) || PartyRelations.isSameTeam(actor, target);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return holder != null && SignEquipCheck.isEquipped(holder, ModItems.EMA_SIGN.get());
    }

    public static boolean canTarget(LivingEntity actor, LivingEntity target) {
        return actor != null && target != null && target != actor && target.isAlive() && !target.isSpectator()
                && target.level() == actor.level() && PlayerLikeTargets.isPlayerLike(target)
                && TeamTargets.isFriendly(actor, target);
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
                            && canTarget(player, target) && com.merlinkitsune.astral_dice.target.TargetRangeRules.withinRange(TargetType.PLAYER_OR_REGISTERED, range, player, target),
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
        net.minecraft.network.chat.Component cardName = card.getHoverName().copy();
        if (target instanceof Player recipient && VitaminPillChipItem.wouldDiscardCreativeCard(recipient, card)) {
            recipient.drop(card, false);
        } else if (!PlayerLikeTargets.giveCard(giver, target, card)) {
            target.spawnAtLocation((net.minecraft.server.level.ServerLevel) target.level(), card);
        }
        Attempt.take(target, "giving");
        if (battle) {
            PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.EMA_BATTLE_GIFT, GIFT_DURATION_TICKS));
            ChatNotices.sendToOther(giver, target, "msg.astral_dice.ema_battle_gift_received",
                    giver.getDisplayName(), cardName);
        } else {
            FriendlyHealing.heal(giver, target, GIFT_HEALING);
            PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.EMA_SWIFT_GIFT, GIFT_DURATION_TICKS));
            ChatNotices.sendToOther(giver, target, "msg.astral_dice.ema_swift_gift_received",
                    giver.getDisplayName(), cardName);
        }
        recordActiveCooldown(giver, SIGN_ID);
        CurrentCoreChipItem.onActiveSkillUsed(giver);
    }

    /** 实体动作赠卡结算（服务端，由选择会话确认后触发）。 */
    public static boolean giveGiftForEntity(LivingEntity giver, LivingEntity target, ItemStack card) {
        if (giver == null || target == null || giver.level().isClientSide() || card == null || card.isEmpty()
                || !canTarget(giver, target)) {
            return false;
        }
        ItemStack gift = card.copyWithCount(1);
        boolean battle = ModItems.isCombatCard(gift);
        net.minecraft.network.chat.Component cardName = gift.getHoverName().copy();
        if (target instanceof Player recipient && VitaminPillChipItem.wouldDiscardCreativeCard(recipient, gift)) {
            recipient.drop(gift, false);
        } else if (!PlayerLikeTargets.giveCardFrom(giver, target, gift)
                && target.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            target.spawnAtLocation(serverLevel, gift);
        }
        if (battle) {
            PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.EMA_BATTLE_GIFT, GIFT_DURATION_TICKS));
            ChatNotices.sendToOther(giver, target, "msg.astral_dice.ema_battle_gift_received",
                    giver.getDisplayName(), cardName);
        } else {
            FriendlyHealing.heal(giver, target, GIFT_HEALING);
            PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.EMA_SWIFT_GIFT, GIFT_DURATION_TICKS));
            ChatNotices.sendToOther(giver, target, "msg.astral_dice.ema_swift_gift_received",
                    giver.getDisplayName(), cardName);
        }
        return true;
    }

    public static boolean giftActive(LivingEntity holder) {
        return holder != null && (holder.hasEffect(ModEffects.EMA_BATTLE_GIFT)
                || holder.hasEffect(ModEffects.EMA_SWIFT_GIFT));
    }
    public static float giftDamageBonus(LivingEntity attacker) {
        return attacker.hasEffect(ModEffects.EMA_BATTLE_GIFT) ? BATTLE_DAMAGE_BONUS : 0.0F;
    }

    /** The hand stack is still present when a card is applied and its play is recorded. */
    public static boolean hasEnoughEffectCards(LivingEntity holder) {
        if (holder == null) return false;
        int count = 0;
        if (holder instanceof Player player) {
            for (ItemStack item : player.getInventory().getNonEquipmentItems()) {
                if (ModItems.isEffectCard(item)) {
                    count += item.getCount();
                    if (count > EFFECT_CARD_THRESHOLD) return true;
                }
            }
            return false;
        }
        var handler = PlayerLikeTargets.find(holder);
        Iterable<ItemStack> slots = handler != null ? handler.inventory(holder)
                : java.util.List.of(holder.getMainHandItem(), holder.getOffhandItem());
        for (ItemStack item : slots) {
            if (ModItems.isEffectCard(item)) {
                count += item.getCount();
                if (count > EFFECT_CARD_THRESHOLD) return true;
            }
        }
        return false;
    }

    public static boolean qualifiesForExtraPlay(LivingEntity holder) {
        return isEquipped(holder) && hasEnoughEffectCards(holder);
    }

    public static int extraPlaysThisRound(LivingEntity holder) {
        int bonus = ModAttachments.getEmaCycleBonus(holder);
        return bonus > 0 && isEquipped(holder) ? bonus : 0;
    }

    public static float cardHealingBonus(LivingEntity holder, LivingEntity target) {
        return cardHealingBonus(holder, target, hasEnoughEffectCards(holder));
    }

    public static float cardHealingBonus(LivingEntity holder, LivingEntity target, boolean enoughEffectCards) {
        if (holder == null || target == null || !enoughEffectCards) return 0.0F;
        int bonus = SignSkillUpgrade.EMA_CARD_HEALING.value(SignEquipCheck.findActiveSign(holder, ModItems.EMA_SIGN.get()), 0);
        return bonus > 0 && TeamTargets.isFriendly(holder, target) ? bonus : 0.0F;
    }

    public static void copyDeliveredCards(LivingEntity giver, LivingEntity receiver, ItemStack delivered,
                                          boolean fullAudienceEvent) {
        copyDeliveredCards(giver, receiver, delivered, fullAudienceEvent, null);
    }

    private static boolean inGlobalEventRecipients(LivingEntity giver, java.util.Set<Player> globalEventRecipients) {
        if (globalEventRecipients == null) return true;
        if (giver instanceof Player player) return globalEventRecipients.contains(player);
        Player owner = com.merlinkitsune.astral_dice.apiimpl.ActorAuthority.owner(giver);
        return owner != null && globalEventRecipients.contains(owner);
    }

    static void copyDeliveredCards(LivingEntity giver, LivingEntity receiver, ItemStack delivered,
                                   boolean fullAudienceEvent, java.util.Set<Player> globalEventRecipients) {
        if (delivered.isEmpty() || !ModItems.isCardItem(delivered)) return;
        if (globalEventRecipients != null && !globalEventRecipients.contains(receiver)) return;
        if (giver != null && receiver != giver && isEquipped(giver)
                && inGlobalEventRecipients(giver, globalEventRecipients)
                && TeamTargets.isFriendly(giver, receiver)) {
            var copy = delivered.copy();
            if (giver instanceof Player player) {
                boolean canReceive = !VitaminPillChipItem.wouldDiscardCreativeCard(player, copy);
                VitaminPillChipItem.giveCopiedCard(player, copy);
                if (canReceive && copy.isEmpty()) {
                    var respawn = Attempt.find(receiver, "revival");
                    if (respawn != null && player.getUUID().equals(respawn.source)) Adv.pair(player, receiver, "h21");
                    var gift = Attempt.find(receiver, "giving");
                    if (gift != null && player.getUUID().equals(gift.source))
                        Attempt.begin(receiver, "gift").forTicks(GIFT_DURATION_TICKS).source = player.getUUID();
                }
            } else {
                com.merlinkitsune.astral_dice.item.card.CardSettlement.giveCopiedToActor(giver, copy);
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

    @Override
    public void clearEntitySignData(LivingEntity owner, ItemStack stack) {
        super.clearEntitySignData(owner, stack);
        if (owner != null && !owner.level().isClientSide()) {
            SignChoiceSessions.clear(owner.getUUID());
            ModAttachments.setEmaCycleBonus(owner, 0);
        }
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        return SignEntitySkills.deny("ema", owner, "needs_choice_session");
    }
}
