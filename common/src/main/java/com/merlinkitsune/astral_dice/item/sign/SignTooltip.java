package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class SignTooltip {
    private static final String ATTRIBUTES = "tooltip.astral_dice.sign.attributes";

    private SignTooltip() {
    }

    public static void appendSummary(ItemStack stack, List<Component> tooltip, Player player,
                                     boolean equipped, String activationKey) {
        var bonuses = SignLevelUpgrade.passiveBonuses(stack);
        var platform = AstralDicePlatforms.get();
        if (platform != null) {
            bonuses = bonuses.add(platform.signPassiveSkillBonuses(stack, player, equipped));
        }
        tooltip.add(Component.translatable(ATTRIBUTES,
                signed(bonuses.attackPower()), signed(bonuses.defensePower()),
                signedPercent(bonuses.movementSpeedPercent()), signed(bonuses.maxHealth()))
                .withStyle(ChatFormatting.GRAY));
        Component key = activationKey == null ? null : highlight(activationKey);
        tooltip.add(skillStatus(stack, player, equipped, key));
        String hintKey = AiSignText.isAiSign(stack)
                ? "tooltip.astral_dice.sign.upgrade_hint_ai"
                : "tooltip.astral_dice.sign.upgrade_hint";
        tooltip.add(Component.translatable(hintKey, highlight("Shift"))
                .withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.empty());
    }

    /** The same line supplies a localized text fallback to consumers without tooltip component rendering. */
    public static List<String> attributeValues(FormattedText line) {
        if (line instanceof Component component
                && component.getContents() instanceof TranslatableContents contents
                && ATTRIBUTES.equals(contents.getKey()) && contents.getArgs().length == 4) {
            return Arrays.stream(contents.getArgs())
                    .map(value -> value instanceof Component text ? text.getString() : String.valueOf(value))
                    .toList();
        }
        return List.of();
    }

    private static Component skillStatus(ItemStack stack, Player player, boolean equipped, Component key) {
        if (player == null) {
            return key == null ? unbound() : Component.translatable("tooltip.astral_dice.sign.key_hint", key)
                    .withStyle(ChatFormatting.WHITE);
        }
        if (!equipped) {
            return Component.translatable("tooltip.astral_dice.sign.equip_stand").withStyle(ChatFormatting.GRAY);
        }
        if (!CurioSlotUtil.hasDiceEquipped(player)) {
            return Component.translatable("tooltip.astral_dice.sign.equip_die").withStyle(ChatFormatting.GRAY);
        }
        long now = player.level().getGameTime();
        String activeSign = ModAttachments.getSignActiveLockSign(player);
        if (activeSign != null && !activeSign.isEmpty()) {
            var currentSign = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (currentSign == null || !activeSign.equals(currentSign.toString())) {
                Component owner = Component.translatableWithFallback("item." + activeSign.replace(':', '.'), activeSign);
                return Component.translatable("msg.astral_dice.sign_active_in_effect", owner)
                        .withStyle(ChatFormatting.YELLOW);
            }
            if (key != null && stack.getItem() instanceof InkShadowSignItem
                    && InkShadowSignManager.SIGN_ID.equals(activeSign)
                    && ModAttachments.getSignActiveLockEnd(player) > now) {
                return Component.translatable("tooltip.astral_dice.sign.place_exit_gate", key)
                        .withStyle(ChatFormatting.YELLOW);
            }
            return Component.translatable("tooltip.astral_dice.sign.skill_in_effect")
                    .withStyle(ChatFormatting.YELLOW);
        }
        long end = ModAttachments.getSignActiveCooldownEnd(player);
        if (end > now) {
            long remainingTicks = end - now;
            long seconds = (remainingTicks - 1) / 20 + 1;
            String time = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            var cooldown = Component.translatable("tooltip.astral_dice.sign.cooldown_remaining", time)
                    .withStyle(ChatFormatting.RED);
            if (key != null && canUseCurrentCore(stack, player, remainingTicks)) {
                cooldown.append(Component.translatable("tooltip.astral_dice.sign.cooldown_current_core", key));
            }
            return cooldown;
        }
        Component blocked = activationRequirement(stack, player);
        if (blocked != null) return blocked;
        if (key == null) return unbound();
        if (needsServerContext(stack)) {
            return Component.translatable("tooltip.astral_dice.sign.cooldown_complete", key)
                    .withStyle(ChatFormatting.GRAY);
        }
        return Component.translatable("tooltip.astral_dice.sign.skill_ready", key)
                .withStyle(ChatFormatting.GREEN);
    }

    private static Component activationRequirement(ItemStack stack, Player player) {
        if (stack.getItem() instanceof LukaSignItem && !LukaRide.canStartOnLand(player)) {
            return Component.translatable("msg.astral_dice.luka_need_land").withStyle(ChatFormatting.GRAY);
        }
        if (stack.getItem() instanceof MegasSignItem
                && MegasSignItem.countHandCards(player) < MegasSignItem.MIN_CARDS_TO_ACTIVATE) {
            Component minimum = highlight(Integer.toString(MegasSignItem.MIN_CARDS_TO_ACTIVATE));
            return Component.translatable("tooltip.astral_dice.sign.need_hand_cards", minimum)
                    .withStyle(ChatFormatting.GRAY);
        }
        if (stack.getItem() instanceof NardisSignItem) {
            NardisCardGrant cards = NardisCardGrant.check(player, stack);
            if (cards.atLimit()) {
                return Component.translatable("msg.astral_dice.nardis_card_limit").withStyle(ChatFormatting.GRAY);
            }
            if (!cards.hasSpace()) {
                Component slots = highlight(Integer.toString(cards.freeSlotsRequired()));
                return Component.translatable("msg.astral_dice.nardis_inventory_full", slots)
                        .withStyle(ChatFormatting.GRAY);
            }
        }
        if (stack.getItem() instanceof KomachiSignItem) {
            int limit = AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS;
            if (EffectCardPeriod.getMaxAllowed(player) >= limit) {
                return Component.translatable("tooltip.astral_dice.sign.effect_card_limit",
                        highlight(Integer.toString(limit))).withStyle(ChatFormatting.GRAY);
            }
            if (EffectCardPeriod.getBonusPlays(player) > 0) {
                return Component.translatable("tooltip.astral_dice.sign.komachi_active_used").withStyle(ChatFormatting.GRAY);
            }
        }
        return null;
    }

    // These casts depend on placement, targets, or data only the server can validate.
    private static boolean needsServerContext(ItemStack stack) {
        var item = stack.getItem();
        if (item instanceof BaseSignItem sign && sign.selectorActionId() != null) return true;
        return item instanceof LukaSignItem || item instanceof InkShadowSignItem || item instanceof SouriSignItem
                || item instanceof SherrySignItem || item instanceof SykesSignItem
                || item instanceof FannySignItem;
    }

    private static boolean canUseCurrentCore(ItemStack stack, Player player, long remainingTicks) {
        if (!CurrentCoreChipItem.isEquipped(player)) return false;
        long maxCooldown = ModAttachments.getSignActiveMaxCooldown(player);
        if (maxCooldown <= 0 && stack.getItem() instanceof BaseSignItem sign) {
            maxCooldown = sign.activeCooldownBaseTicks(player);
        }
        int cost = CurrentCoreChipItem.instantCooldownCost(remainingTicks, maxCooldown);
        return cost > 0 && ChargeManager.getStacks(player) >= cost;
    }

    private static Component unbound() {
        return Component.translatable("tooltip.astral_dice.sign.key_unbound").withStyle(ChatFormatting.GRAY);
    }

    private static Component highlight(String text) {
        return Component.literal(text).withStyle(ChatFormatting.YELLOW);
    }

    public static Component signed(int value) {
        return signed(value, "");
    }

    static Component signedPercent(int value) {
        return signed(value, "%");
    }

    private static Component signed(int value, String suffix) {
        return Component.literal((value >= 0 ? "+" : "") + value + suffix)
                .withStyle(value < 0 ? ChatFormatting.RED : ChatFormatting.GREEN);
    }

    public static int attributeColor(String value) {
        return value.startsWith("-") ? 0xFFFF5555 : 0xFF55FF55;
    }
}
