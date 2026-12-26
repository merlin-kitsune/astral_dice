package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public final class SignCounterTransfer {
    public record EquippedCounters(LivingEntity wearer, SignStackCounters counters) {
        public void clear(ItemStack stack) {
            if (wearer instanceof Player player) {
                counters.clearSignData(player, stack);
            } else {
                counters.clearEntitySignData(wearer, stack);
            }
        }
    }

    public record EquippedSign(LivingEntity wearer, BaseSignItem sign) {
        public void clearDataOnly(ItemStack stack) {
            clearSignDataOnly(wearer, sign, stack);
        }
    }

    public static final class QuickMove {
        final AbstractContainerMenu menu;
        final int slotIndex;
        final LivingEntity wearer;
        final ItemStack source;
        final BaseSignItem sign;
        final ItemStack snapshot;
        final ItemStack[] beforeSlots;
        final ItemStack beforeCarried;
        final QuickMove previous;
        boolean splitHandled;
        boolean directRemoved;
        boolean ended;

        QuickMove(AbstractContainerMenu menu, int slotIndex, LivingEntity wearer,
                  ItemStack source, BaseSignItem sign, ItemStack snapshot,
                  ItemStack[] beforeSlots, ItemStack beforeCarried, QuickMove previous) {
            this.menu = menu;
            this.slotIndex = slotIndex;
            this.wearer = wearer;
            this.source = source;
            this.sign = sign;
            this.snapshot = snapshot;
            this.beforeSlots = beforeSlots;
            this.beforeCarried = beforeCarried;
            this.previous = previous;
        }
    }

    private static final ThreadLocal<QuickMove> QUICK_MOVE = new ThreadLocal<>();
    private static final ThreadLocal<Player> CLICKING_PLAYER = new ThreadLocal<>();
    private static final StackWalker CALLER_WALKER = StackWalker.getInstance();
    // Server thread only; ItemStack inherits identity equality so WeakHashMap tracks exact slot instances.
    private static final Map<ItemStack, WeakReference<LivingEntity>> TRACKED_WEARERS = new WeakHashMap<>();

    private SignCounterTransfer() {}

    /**
     * Returns {@code true} only when the exact immediate caller of Curios's stack handler mutation
     * ({@code setStackInSlot} / {@code extractItem} / {@code insertItem}) is an internal Curios
     * inventory reconstruction/deserialization frame (across Curios 5.x, 9.x, and 15.x) or Forge's
     * temporary occupied-slot capacity probe ({@code SlotItemHandler#getMaxStackSize(ItemStack)}).
     *
     * <p>Inspecting only the single immediate caller frame is stateless (cannot leak on exceptions),
     * version-independent (immune to lambda-index shifts across Curios minor versions such as 9.5.1 vs 9.6.1),
     * and preserves genuine external mutations performed synchronously inside Curios event callbacks
     * or genuine {@code SlotItemHandler} writes ({@code set} / {@code initialize} / {@code remove}).
     */
    static boolean isInternalCuriosReconstructionCall() {
        return CALLER_WALKER.walk(frames -> frames
                .filter(frame -> !isInternalHookFrame(frame.getClassName()))
                .findFirst()
                .map(frame -> isNonMutatingHandlerCaller(frame.getClassName(), frame.getMethodName()))
                .orElse(false));
    }

    static boolean isNonMutatingHandlerCaller(String className, String methodName) {
        return isCuriosReconstructionFrame(className, methodName)
                || isSlotCapacityProbeFrame(className, methodName);
    }

    static boolean isSlotCapacityProbeFrame(String className, String methodName) {
        if (className == null || methodName == null) return false;
        if ("net.minecraftforge.items.SlotItemHandler".equals(className)
                || "net.neoforged.neoforge.items.SlotItemHandler".equals(className)) {
            // Forge 1.20.1 SlotItemHandler#getMaxStackSize(ItemStack) (SRG m_5866_) temporarily
            // writes ItemStack.EMPTY and restores currentStack via setStackInSlot to probe capacity.
            return "getMaxStackSize".equals(methodName) || "m_5866_".equals(methodName);
        }
        return false;
    }

    static boolean isInternalHookFrame(String className) {
        return SignCounterTransfer.class.getName().equals(className)
                || "net.minecraftforge.items.ItemStackHandler".equals(className)
                || "net.neoforged.neoforge.items.ItemStackHandler".equals(className)
                || "top.theillusivec4.curios.common.inventory.DynamicStackHandler".equals(className);
    }

    static boolean isCuriosReconstructionFrame(String className, String methodName) {
        if (className == null || methodName == null) return false;
        if ("top.theillusivec4.curios.common.event.CuriosEventHandler".equals(className)
                || "top.theillusivec4.curios.common.CuriosCommonEvents".equals(className)) {
            return "onDatapackSync".equals(methodName)
                    || methodName.startsWith("lambda$onDatapackSync$")
                    || "entityConstructing".equals(methodName)
                    || methodName.startsWith("lambda$entityConstructing$");
        }
        if ("top.theillusivec4.curios.common.capability.CurioInventoryCapability$CurioInventoryWrapper".equals(className)
                || "top.theillusivec4.curios.common.capability.CurioInventoryCapability".equals(className)) {
            return "loadStacks".equals(methodName)
                    || "readTag".equals(methodName)
                    || methodName.startsWith("lambda$readTag$");
        }
        if ("top.theillusivec4.curios.common.capability.CurioInventory".equals(className)) {
            return "init".equals(methodName)
                    || methodName.startsWith("lambda$init$")
                    || "loadInventoryConfiguration".equals(methodName)
                    || methodName.startsWith("lambda$loadInventoryConfiguration$");
        }
        return false;
    }

    static boolean isDirectCleanupSign(Class<?> signClass) {
        if (signClass == null) return false;
        return SignStackCounters.class.isAssignableFrom(signClass)
                || PadmanSignItem.class.isAssignableFrom(signClass)
                || AmeSignItem.class.isAssignableFrom(signClass)
                || PaparaSignItem.class.isAssignableFrom(signClass)
                || HannaSignItem.class.isAssignableFrom(signClass)
                || AlanaSignItem.class.isAssignableFrom(signClass)
                || AlSignItem.class.isAssignableFrom(signClass)
                || DorothySignItem.class.isAssignableFrom(signClass)
                || InkShadowSignItem.class.isAssignableFrom(signClass)
                || KomachiSignItem.class.isAssignableFrom(signClass)
                || FenSignItem.class.isAssignableFrom(signClass)
                || NancyLuSignItem.class.isAssignableFrom(signClass)
                || PandamanSignItem.class.isAssignableFrom(signClass)
                || SherrySignItem.class.isAssignableFrom(signClass)
                || HiroSignItem.class.isAssignableFrom(signClass)
                || LinglingSignItem.class.isAssignableFrom(signClass)
                || Z3000SignItem.class.isAssignableFrom(signClass)
                || SykesSignItem.class.isAssignableFrom(signClass)
                || BonnieSignItem.class.isAssignableFrom(signClass)
                || MimiSignItem.class.isAssignableFrom(signClass)
                || MegasSignItem.class.isAssignableFrom(signClass)
                || ZhaoSignItem.class.isAssignableFrom(signClass)
                || TeruSignItem.class.isAssignableFrom(signClass)
                || MamushiSignItem.class.isAssignableFrom(signClass)
                || KangelSignItem.class.isAssignableFrom(signClass)
                || GptSignItem.class.isAssignableFrom(signClass)
                || GeminiSignItem.class.isAssignableFrom(signClass)
                || ClaudeSignItem.class.isAssignableFrom(signClass)
                || DeepseekSignItem.class.isAssignableFrom(signClass)
                || NardisSignItem.class.isAssignableFrom(signClass)
                || JillSignItem.class.isAssignableFrom(signClass)
                || EmaSignItem.class.isAssignableFrom(signClass)
                || LukaSignItem.class.isAssignableFrom(signClass);
    }

    private static boolean isDirectCleanupSign(BaseSignItem sign) {
        return sign != null && isDirectCleanupSign(sign.getClass());
    }

    public static void trackEquipped(LivingEntity wearer, ItemStack stack) {
        if (wearer == null || wearer.level().isClientSide() || stack == null || stack.isEmpty()) return;
        if (!(stack.getItem() instanceof BaseSignItem)) return;
        TRACKED_WEARERS.put(stack, new WeakReference<>(wearer));
        if (!(wearer instanceof Player)) {
            if (stack.getItem() instanceof SherrySignItem) SherrySignItem.trackCompanion(wearer);
            if (stack.getItem() instanceof ZhaoSignItem) ZhaoSignItem.trackCompanion(wearer);
            if (stack.getItem() instanceof TeruSignItem) TeruSignItem.trackEntityCaster(wearer);
            if (stack.getItem() instanceof KangelSignItem) KangelSignItem.trackCompanion(wearer);
            if (stack.getItem() instanceof AmeSignItem) AmeSignItem.trackCompanion(wearer);
            if (com.merlinkitsune.astral_dice.party.TokenWallet.isAiSign(stack)) AiSignRuntime.trackCompanion(wearer);
        }
    }

    public static void untrack(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            TRACKED_WEARERS.remove(stack);
        }
    }

    private static void clearSignDataOnly(LivingEntity wearer, BaseSignItem sign, ItemStack stack) {
        if (wearer == null || sign == null || stack == null || stack.isEmpty()) return;
        untrack(stack);
        if (!isDirectCleanupSign(sign)) return;
        if (wearer instanceof Player player) {
            sign.clearSignData(player, stack);
        } else {
            sign.clearEntitySignData(wearer, stack);
            ActorSigns.removed(wearer, sign);
        }
    }

    private static void clearRemovedSign(LivingEntity wearer, BaseSignItem sign, ItemStack stack) {
        if (wearer == null || sign == null || stack == null || stack.isEmpty()) return;
        if (wearer instanceof Player player) {
            SignReequipCooldown.removed(player, sign);
        }
        clearSignDataOnly(wearer, sign, stack);
    }

    /**
     * During resize Curios can still write an old stack index after its render entry
     * is gone. The builder reads that separate list. Skip only our extra hook for
     * this missing context; loseStacks supplies its own context to onUnequip.
     */
    public static SlotContext standContext(Function<Integer, SlotContext> builder, int slot) {
        if (builder == null || slot < 0) return null;
        try {
            return builder.apply(slot);
        } catch (IndexOutOfBoundsException removedSlot) {
            return null;
        }
    }

    /**
     * Authoritative slot-mutation cleanup for direct Curios handler removals/overwrites
     * ({@code extractItem} / {@code setStackInSlot}), even when Curios never emits {@code onUnequip}.
     */
    public static void onCuriosSlotRemoved(SlotContext ctx, ItemStack removed) {
        if (ctx == null || removed == null || removed.isEmpty()) return;
        LivingEntity holder = ctx.entity();
        if (holder == null || holder.level().isClientSide()) return;
        if (ctx.cosmetic() || !"stand".equals(ctx.identifier())) return;
        if (!(removed.getItem() instanceof BaseSignItem sign)) return;
        if (isInternalCuriosReconstructionCall()) return;
        QuickMove move = QUICK_MOVE.get();
        if (move != null && move.source == removed) {
            move.directRemoved = true;
        }
        clearRemovedSign(holder, sign, removed);
    }

    /**
     * Authoritative slot-insertion hook for direct Curios handler writes ({@code setStackInSlot} /
     * {@code insertItem}): immediately tracks the live stack for every server-side non-cosmetic
     * {@code "stand"} wearer (including non-player companions before their first {@code curioTick}),
     * and starts mandatory player re-equip cooldowns on genuine same-tick removal + re-insertion.
     */
    public static void onCuriosSlotInserted(SlotContext ctx, ItemStack inserted) {
        if (ctx == null || inserted == null || inserted.isEmpty()) return;
        LivingEntity holder = ctx.entity();
        if (holder == null || holder.level().isClientSide()) return;
        if (ctx.cosmetic() || !"stand".equals(ctx.identifier())) return;
        if (!(inserted.getItem() instanceof BaseSignItem sign)) return;
        trackEquipped(holder, inserted);
        if (isInternalCuriosReconstructionCall()) return;
        if (holder instanceof Player player) {
            SignReequipCooldown.equipped(player, sign);
        }
        if (sign instanceof MimiSignItem) {
            com.merlinkitsune.astral_dice.item.dice.DiceCurioItem.refreshChipSlotCountForEntity(holder);
        }
        if (sign instanceof KangelSignItem || sign instanceof AmeSignItem) {
            KangelSignItem.refreshTeamDefense(holder);
        }
    }

    public static SignStackCounters equippedCounters(Player player, ItemStack stack) {
        if (player == null || player.level().isClientSide() || !(stack.getItem() instanceof SignStackCounters counters)) {
            return null;
        }
        return SignEquipCheck.hasStandStack(player, stack) ? counters : null;
    }

    public static EquippedSign resolveEquippedSign(Player actor, ItemStack stack) {
        if (actor == null || actor.level().isClientSide() || stack == null || stack.isEmpty()
                || !(stack.getItem() instanceof BaseSignItem sign)) {
            return null;
        }
        if (SignEquipCheck.hasStandStack(actor, stack)) {
            return new EquippedSign(actor, sign);
        }
        WeakReference<LivingEntity> ref = TRACKED_WEARERS.get(stack);
        LivingEntity owner = ref == null ? null : ref.get();
        if (owner == null || !owner.isAlive() || owner.isRemoved()) {
            if (ref != null) TRACKED_WEARERS.remove(stack);
            return null;
        }
        if (SignEquipCheck.hasStandStack(owner, stack)) {
            return new EquippedSign(owner, sign);
        }
        TRACKED_WEARERS.remove(stack);
        return null;
    }

    public static EquippedCounters resolveEquippedCounters(Player actor, ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof SignStackCounters counters)) {
            return null;
        }
        EquippedSign equipped = resolveEquippedSign(actor, stack);
        return equipped == null ? null : new EquippedCounters(equipped.wearer(), counters);
    }

    static <S> List<S> findNewlyPlacedTargets(S[] beforeSlots, S[] afterSlots, int sourceIndex,
                                              S beforeCarried, S afterCarried, Predicate<S> matchesSign) {
        List<S> targets = new ArrayList<>(2);
        if (afterSlots != null) {
            for (int i = 0; i < afterSlots.length; i++) {
                if (i == sourceIndex) continue;
                S before = (beforeSlots != null && i < beforeSlots.length) ? beforeSlots[i] : null;
                S after = afterSlots[i];
                if (after != before && matchesSign.test(after)) {
                    targets.add(after);
                }
            }
        }
        if (afterCarried != beforeCarried && matchesSign.test(afterCarried)) {
            targets.add(afterCarried);
        }
        return targets;
    }

    static <S> void reconcileNoSplitTransfer(
            S[] beforeSlots, S[] afterSlots, int sourceIndex,
            S beforeCarried, S afterCarried, S fallbackSnapshot,
            boolean splitHandled, boolean directRemoved,
            Predicate<S> matchesSign,
            Consumer<S> clearWithCooldown,
            Consumer<S> clearDataOnly) {
        if (splitHandled) return;
        List<S> transferred = findNewlyPlacedTargets(
                beforeSlots, afterSlots, sourceIndex, beforeCarried, afterCarried, matchesSign);
        if (transferred.isEmpty()) {
            if (!directRemoved) {
                clearWithCooldown.accept(fallbackSnapshot);
            }
            return;
        }
        boolean needCooldown = !directRemoved;
        for (S target : transferred) {
            if (needCooldown) {
                clearWithCooldown.accept(target);
                needCooldown = false;
            } else {
                clearDataOnly.accept(target);
            }
        }
    }

    public static Player pushClickingPlayer(Player player) {
        Player previous = CLICKING_PLAYER.get();
        CLICKING_PLAYER.set(player);
        return previous;
    }

    public static void popClickingPlayer(Player previous) {
        if (previous == null) CLICKING_PLAYER.remove();
        else CLICKING_PLAYER.set(previous);
    }

    public static Player currentClickingPlayer() {
        return CLICKING_PLAYER.get();
    }

    public static QuickMove beginQuickMove(AbstractContainerMenu menu, Player player, int slotIndex) {
        if (menu == null || slotIndex < 0 || slotIndex >= menu.slots.size()) return null;
        ItemStack source = menu.getSlot(slotIndex).getItem();
        EquippedSign equipped = resolveEquippedSign(player, source);
        if (equipped == null) return null;

        ItemStack snapshot = source.copy();
        ItemStack[] beforeSlots = new ItemStack[menu.slots.size()];
        for (int i = 0; i < beforeSlots.length; i++) {
            beforeSlots[i] = menu.slots.get(i).getItem();
        }
        ItemStack beforeCarried = menu.getCarried();
        QuickMove move = new QuickMove(
                menu, slotIndex, equipped.wearer(), source, equipped.sign(),
                snapshot, beforeSlots, beforeCarried, QUICK_MOVE.get());
        QUICK_MOVE.set(move);
        return move;
    }

    public static void endQuickMove(QuickMove move, boolean reconcile) {
        if (move == null || move.ended) return;
        move.ended = true;
        try {
            if (reconcile && !move.splitHandled
                    && move.slotIndex >= 0 && move.slotIndex < move.menu.slots.size()
                    && (move.source.isEmpty() || move.menu.getSlot(move.slotIndex).getItem() != move.source)) {
                untrack(move.source);
                ItemStack[] afterSlots = new ItemStack[move.menu.slots.size()];
                for (int i = 0; i < afterSlots.length; i++) {
                    afterSlots[i] = move.menu.slots.get(i).getItem();
                }
                reconcileNoSplitTransfer(
                        move.beforeSlots, afterSlots, move.slotIndex, move.beforeCarried,
                        move.menu.getCarried(), move.snapshot,
                        move.splitHandled, move.directRemoved,
                        s -> s != null && !s.isEmpty() && s.getItem() == move.sign,
                        target -> clearRemovedSign(move.wearer, move.sign, target),
                        target -> clearSignDataOnly(move.wearer, move.sign, target));
            }
        } finally {
            if (QUICK_MOVE.get() == move) {
                if (move.previous == null) QUICK_MOVE.remove();
                else QUICK_MOVE.set(move.previous);
            }
        }
    }

    public static ItemStack quickMove(AbstractContainerMenu menu, Player player, int slotIndex) {
        QuickMove move = beginQuickMove(menu, player, slotIndex);
        if (move == null) return menu.quickMoveStack(player, slotIndex);
        boolean completed = false;
        try {
            ItemStack result = menu.quickMoveStack(player, slotIndex);
            completed = true;
            return result;
        } finally {
            endQuickMove(move, completed);
        }
    }

    public static void afterSplit(ItemStack source, ItemStack moved) {
        QuickMove move = QUICK_MOVE.get();
        // 部分饰品后端覆写了快捷转移。各后端都用 split 取得实际送入背包的那一份。
        if (move != null && move.source == source && source.isEmpty() && !moved.isEmpty()) {
            move.splitHandled = true;
            untrack(source);
            untrack(moved);
            if (move.directRemoved) {
                clearSignDataOnly(move.wearer, move.sign, moved);
            } else {
                clearRemovedSign(move.wearer, move.sign, moved);
            }
        }
    }
}
