package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import com.merlinkitsune.astral_dice.shop.RecurrenceProgress;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

import java.util.Optional;
import java.util.UUID;

public final class RecurrenceChipItem extends BaseChipItem {
    public static final int REFRESH_BONUS = 3;
    public static final int DURATION_TICKS = 5 * 60 * 20;
    private static final String SLOT = "chip";

    public RecurrenceChipItem(Properties properties) {
        super(properties);
    }

    public static void bind(ItemStack stack, UUID owner, UUID serial) {
        stack.set(ModDataComponents.OWNER_UUID.get(), Optional.of(owner));
        stack.set(ModDataComponents.RECURRENCE_SERIAL.get(), serial);
    }

    private static UUID serial(ItemStack stack) {
        return stack.get(ModDataComponents.RECURRENCE_SERIAL.get());
    }

    private static boolean boundTo(Player player, ItemStack stack) {
        return stack.getItem() instanceof RecurrenceChipItem
                && stack.getOrDefault(ModDataComponents.OWNER_UUID.get(), Optional.<UUID>empty()).filter(player.getUUID()::equals).isPresent();
    }

    public static boolean isAuthorized(Player player, ItemStack stack, RecurrenceProgress progress) {
        return boundTo(player, stack) && progress.authorizes(serial(stack));
    }

    private static boolean canUse(Player player, ItemStack stack) {
        if (player.level().isClientSide()) return boundTo(player, stack) && serial(stack) != null;
        return isAuthorized(player, stack, ChipShopState.get(player).recurrence());
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return context.entity() instanceof Player player && !context.cosmetic()
                && canUse(player, stack) && super.canEquip(context, stack);
    }

    @Override
    public boolean canUnequip(SlotContext context, ItemStack stack) {
        if (context.cosmetic() || !(context.entity() instanceof Player player)) return true;
        if (player.level().isClientSide()) {
            return !boundTo(player, stack) || !player.hasEffect(ModEffects.RECURRENCE);
        }
        return !canUse(player, stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() && !canUse(player, player.getItemInHand(hand))) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        return super.use(level, player, hand);
    }

    @Override
    public void onUnequip(SlotContext context, ItemStack newStack, ItemStack stack) {
        if (context.cosmetic() || !(context.entity() instanceof Player player) || player.level().isClientSide()) return;
        ChipShopState state = ChipShopState.get(player);
        RecurrenceProgress progress = state.recurrence();
        if (progress.slot() == context.index() && isAuthorized(player, stack, progress)
                && !isAuthorized(player, newStack, progress)) {
            reset(player, state);
        }
    }

    /** Use the real functional slot so forced removals are seen even without an unequip callback. */
    public static void tick(Player player, boolean hasDice) {
        ChipShopState state = ChipShopState.get(player);
        RecurrenceProgress progress = state.recurrence();
        if (progress.serial().isEmpty() || progress.redeemed()) return;
        var slots = CuriosApi.getCuriosInventory(player)
                .flatMap(inventory -> inventory.getStacksHandler(SLOT))
                .map(handler -> handler.getStacks())
                .orElse(null);
        if (slots != null) {
            for (int index = 0; index < slots.getSlots(); index++) {
                ItemStack stack = slots.getStackInSlot(index);
                if (isAuthorized(player, stack, progress)) {
                    tickEquipped(player, state, stack, index, hasDice);
                    return;
                }
            }
        }
        if (progress.slot() >= 0) reset(player, state);
    }

    private static void tickEquipped(Player player, ChipShopState state, ItemStack stack, int slot, boolean hasDice) {
        RecurrenceProgress progress = state.recurrence();
        if (progress.slot() >= 0 && progress.slot() != slot) {
            state = reset(player, state);
            progress = state.recurrence();
        }
        var effect = ModEffects.RECURRENCE;
        long now = player.level().getGameTime();
        if (!hasDice || !player.isAlive()) {
            if (progress.readyAt() > 0L) {
                ChipShopState.store(player, state.withRecurrence(progress.pause(now)));
            }
            if (player.hasEffect(effect)) PlayerEffectProtection.removeNow(player, effect);
            return;
        }
        if (progress.slot() < 0) {
            if (!progress.refreshGranted()) state = state.withUpgradeRefreshesGranted(REFRESH_BONUS);
            progress = progress.start(slot, now + DURATION_TICKS);
            ChipShopState.store(player, state.withRecurrence(progress));
        } else if (progress.readyAt() == 0L) {
            progress = progress.start(slot, now + progress.pausedTicks());
            ChipShopState.store(player, state.withRecurrence(progress));
        }
        int remaining = progress.remaining(now);
        if (remaining == 0) {
            ChipShopState.store(player, state.withVouchersGranted(1).withRecurrence(progress.redeem()));
            stack.setCount(0);
            PlayerEffectProtection.removeNow(player, effect);
            return;
        }
        var indicator = player.getEffect(effect);
        // A saved vanilla effect can show a longer duration after reconnecting to a running server.
        if (indicator != null && (indicator.isInfiniteDuration() || indicator.getDuration() > remaining + 1L)) {
            PlayerEffectProtection.removeNow(player, effect);
            indicator = null;
        }
        if (indicator == null || indicator.getDuration() + 1 < remaining) {
            PlayerEffectProtection.apply(player, new MobEffectInstance(effect, remaining, 0, false, false, true));
        }
    }

    private static ChipShopState reset(Player player, ChipShopState state) {
        ChipShopState reset = state.withRecurrence(state.recurrence().reset());
        ChipShopState.store(player, reset);
        PlayerEffectProtection.removeNow(player, ModEffects.RECURRENCE);
        return reset;
    }
}
