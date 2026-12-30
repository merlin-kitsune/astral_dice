package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem;
import com.merlinkitsune.astral_dice.item.chip.BaseChipItem;
import com.merlinkitsune.astral_dice.item.chip.CompanionChips;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.MimiSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignDiceState;
import com.merlinkitsune.astral_dice.shop.AddonChipRegistry;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.shop.ChipSchoolRules;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import com.merlinkitsune.starengine.api.astral.EquipmentAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** One authoritative view. Only the physical inventory owners write or serialize stacks. */
public final class CompanionEquipment implements EquipmentAccess {
    public static final CompanionEquipment INSTANCE = new CompanionEquipment();
    private final Map<String, Source> sources = new ConcurrentSkipListMap<>();
    private final List<Consumer<Change>> listeners = new CopyOnWriteArrayList<>();
    private final Map<LivingEntity, State> known = new WeakHashMap<>();
    private final Set<LivingEntity> writing = Collections.newSetFromMap(new IdentityHashMap<>());
    private CompanionEquipment() {}

    @Override public Runnable registerSource(String id, Source source) {
        if (!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) throw new IllegalArgumentException(id);
        if (sources.putIfAbsent(id, source) != null) throw new IllegalStateException(id);
        return new Runnable() {
            private boolean removed;
            @Override public synchronized void run() {
                if (!removed) sources.remove(id, source);
                removed = true;
            }
        };
    }

    private record CuriosOnly(Class<? extends LivingEntity> type) {}
    private final List<CuriosOnly> curiosTypes = new CopyOnWriteArrayList<>();

    @Override public Runnable registerCuriosOnly(Class<? extends LivingEntity> type) {
        Objects.requireNonNull(type);
        var registration = new CuriosOnly(type);
        curiosTypes.add(registration);
        return () -> curiosTypes.removeIf(entry -> entry == registration);
    }

    private boolean curiosOnly(LivingEntity holder) {
        if (holder == null || holder instanceof Player) return false;
        for (var entry : curiosTypes) if (entry.type().isInstance(holder)) return true;
        return false;
    }

    public static boolean merged(LivingEntity holder) {
        return INSTANCE.curiosOnly(holder) || INSTANCE.hasExternalSource(holder);
    }

    @Override public boolean hasExternalSource(LivingEntity holder) {
        if (holder == null || holder instanceof Player || sources.isEmpty() || curiosOnly(holder)) return false;
        for (Source source : sources.values()) if (source.supports(holder)) return true;
        return false;
    }

    @Override public Kind classify(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Kind.OTHER;
        if (stack.getItem() instanceof DiceCurioItem || DiceCurioItem.isDiceItem(stack)) return Kind.DICE;
        if (stack.getItem() instanceof BaseSignItem || AddonSignRegistry.isAddonSign(stack)) return Kind.SIGN;
        if (stack.getItem() instanceof BaseChipItem || AddonChipRegistry.find(stack).isPresent()) return Kind.CHIP;
        return Kind.OTHER;
    }

    @Override public List<Item> equipmentItems() {
        List<Item> items = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM)
            if (classify(new ItemStack(item)) != Kind.OTHER) items.add(item);
        return List.copyOf(items);
    }

    /** Live, effective equipment only. Inventory snapshots must use copies instead. */
    static List<ItemStack> activeStacks(LivingEntity holder) {
        return INSTANCE.loadout(holder).entries().stream().filter(Entry::active).map(Entry::stack).toList();
    }

    private record Cell(ItemStack stack, boolean enabled) {}
    private Map<Slot, Cell> read(LivingEntity holder, boolean includeEmpty) {
        Map<Slot, Cell> slots = new LinkedHashMap<>();
        for (String group : List.of("dice", "stand", "chip")) {
            var handler = CurioSlotUtil.equipmentHandler(holder, group).orElse(null);
            if (handler == null) continue;
            var stacks = handler.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (includeEmpty || !stack.isEmpty())
                    slots.put(Slot.curio(group, i), new Cell(stack, CurioSlotUtil.equipmentActive(handler, i)));
            }
        }
        if (!(holder instanceof Player) && !curiosOnly(holder)) sources.forEach((id, source) -> {
            if (!source.supports(holder)) return;
            int size = source.size(holder);
            for (int i = 0; i < size; i++) {
                ItemStack stack = source.stack(holder, i);
                if (includeEmpty || !stack.isEmpty())
                    slots.put(Slot.external(id, i), new Cell(stack, source.enabled(holder, i)));
            }
        });
        return slots;
    }

    public static String group(Kind kind) {
        return switch (kind) {
            case DICE -> "dice";
            case SIGN -> "stand";
            case CHIP -> "chip";
            default -> "";
        };
    }

    @Override public Loadout loadout(LivingEntity holder) { return resolve(holder, read(holder, false)); }

    private Loadout resolve(LivingEntity holder, Map<Slot, Cell> slots) {
        List<Entry> entries = new ArrayList<>();
        ItemStack dice = ItemStack.EMPTY, sign = ItemStack.EMPTY;
        for (var pair : slots.entrySet()) {
            Slot slot = pair.getKey();
            ItemStack stack = pair.getValue().stack();
            Kind kind = classify(stack);
            if (kind == Kind.OTHER) continue;
            Reason reason = Reason.OK;
            if (!pair.getValue().enabled()) reason = Reason.INACTIVE;
            else if (!slot.external() && !slot.group().equals(group(kind))) reason = Reason.WRONG_SLOT;
            else if (stack.getCount() != 1) reason = Reason.INVALID;
            else if (kind == Kind.DICE) {
                if (!dice.isEmpty()) reason = Reason.DUPLICATE;
                else dice = stack;
            } else if (kind == Kind.SIGN) {
                if (!sign.isEmpty()) reason = Reason.DUPLICATE;
                else sign = stack;
            }
            entries.add(new Entry(slot, kind, stack, reason));
        }
        int capacity = DiceCurioItem.equipmentCapacity(dice, sign.getItem() instanceof MimiSignItem);
        int occupied = 0;
        Set<Item> chips = new HashSet<>();
        Set<School> schools = EnumSet.noneOf(School.class);
        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            if (!e.active() || e.kind() == Kind.DICE) continue;
            Reason reason = Reason.OK;
            if (dice.isEmpty()) reason = Reason.NO_DICE;
            else if (e.kind() == Kind.CHIP) {
                if (!holder.level().isClientSide()
                        && (ChipResearch.locked(holder, e.stack()) || AddonChipRegistry.isAdvancedLocked(holder, e.stack())))
                    reason = Reason.LOCKED;
                else if (!AddonChipRegistry.canEquip(holder, e.stack()))
                    reason = Reason.INVALID;
                else if (chips.contains(e.stack().getItem())) reason = Reason.DUPLICATE;
                else if (occupied >= capacity) reason = Reason.CAPACITY;
                else if (!ChipSchoolRules.tryInclude(schools, ChipSchoolRules.schoolOf(e.stack())))
                    reason = Reason.SCHOOL_LIMIT;
                else {
                    chips.add(e.stack().getItem());
                    occupied++;
                }
            }
            if (reason != Reason.OK) entries.set(i, new Entry(e.slot(), e.kind(), e.stack(), reason));
        }
        return new Loadout(entries, capacity);
    }

    private static final StackWalker CALLERS = StackWalker.getInstance();

    /**
     * Curios validates the saved stack in a temporary handler before publishing the replacement
     * inventory. The public slot context has no restore flag. Match only the direct call into the
     * nearest validator, never an arbitrary operation further down a load/event call stack.
     * Physical slot tags still apply. resolve() enforces research, capacity and duplicates when
     * the completed inventory becomes visible. Never grant a new equip based on missing data.
     */
    public static boolean restoringCurio(SlotContext context, ItemStack stack) {
        if (context.index() < 0 || stack.getCount() != 1
                || !merged(context.entity())) return false;
        Kind kind = INSTANCE.classify(stack);
        if (kind == Kind.OTHER || !group(kind).equals(context.identifier())) return false;
        return CALLERS.walk(frames -> {
            var it = frames.iterator();
            while (it.hasNext()) {
                var frame = it.next();
                if (!"isItemValid".equals(frame.getMethodName())
                        || !"top.theillusivec4.curios.common.inventory.DynamicStackHandler".equals(frame.getClassName()))
                    continue;
                if (!it.hasNext()) return false;
                var caller = it.next();
                String name = caller.getMethodName();
                return switch (caller.getClassName()) {
                    case "top.theillusivec4.curios.common.capability.CurioInventoryCapability$CurioInventoryWrapper" ->
                            name.equals("readTag") || name.startsWith("lambda$readTag$");
                    case "top.theillusivec4.curios.common.capability.CurioInventory" ->
                            name.equals("init") || name.startsWith("lambda$init$")
                                    || name.equals("loadInventoryConfiguration");
                    default -> false;
                };
            }
            return false;
        });
    }

    public static boolean acceptsCurio(SlotContext context, ItemStack stack) {
        LivingEntity holder = context.entity();
        if (context.cosmetic() || !merged(holder) || holder.level().isClientSide()) return true;
        if (restoringCurio(context, stack)) return true;
        var handler = CurioSlotUtil.equipmentHandler(holder, context.identifier()).orElse(null);
        if (handler == null || context.index() < 0 || context.index() >= handler.getStacks().getSlots()) return false;
        var current = handler.getStacks().getStackInSlot(context.index());
        if (current == stack) return true;
        var edit = new Edit(Slot.curio(context.identifier(), context.index()), current, stack);
        return INSTANCE.previewChange(holder, List.of(edit)) == Reason.OK;
    }

    @Override public Reason previewChange(LivingEntity holder, List<Edit> edits) {
        if (holder == null || holder instanceof Player || edits.isEmpty()) return Reason.INVALID;
        Map<Slot, Cell> cells = read(holder, true);
        Loadout before = resolve(holder, cells);
        Set<Slot> destinations = new HashSet<>();
        boolean adding = false;
        for (Edit edit : edits) {
            Slot slot = edit.slot();
            Cell old = cells.get(slot);
            if (old == null || !destinations.add(slot)) return Reason.INVALID;
            if (old.stack() != edit.expected() && !(old.stack().isEmpty() && edit.expected().isEmpty()))
                return Reason.STALE;
            if (!edit.incoming().isEmpty()) {
                if (!old.enabled()) return Reason.INACTIVE;
                if (classify(edit.incoming()) == Kind.OTHER) return Reason.WRONG_SLOT;
                adding = true;
            }
            cells.put(slot, new Cell(edit.incoming(), old.enabled()));
        }
        // Never trap retained equipment. A new higher-priority Curios slot must not silently
        // displace an existing external stack, even when the incoming stack itself would win.
        if (!adding) return Reason.OK;
        Loadout next = resolve(holder, cells);
        // Retained chips still occupy physical space. Recheck even on a die replacement
        // or loss of the bonus sign, including zero-capacity dice. Removals stay unrestricted.
        if (!next.dice().isEmpty() && next.entries().stream()
                .filter(e -> e.kind() == Kind.CHIP && e.reason() != Reason.INACTIVE).count() > next.chipCapacity())
            return Reason.CAPACITY;
        for (Entry e : next.entries()) {
            if (e.active() || e.kind() == Kind.SIGN && e.reason() == Reason.NO_DICE) continue;
            if (destinations.contains(e.slot())) return e.reason();
            // Re-equipping a die while the owner is offline must not require removing retained chips.
            if (e.reason() == Reason.LOCKED) continue;
            boolean unchanged = before.entries().stream().anyMatch(old -> old.slot().equals(e.slot())
                    && old.reason() == e.reason());
            if (!unchanged) return e.reason();
        }
        return Reason.OK;
    }

    @Override public Reason commitChange(LivingEntity holder, List<Edit> edits, BooleanSupplier atomicWrite) {
        if (holder == null || !serverThread(holder)
                || !writing.add(holder)) return Reason.REJECTED;
        try {
            Reason result = previewChange(holder, edits);
            if (result != Reason.OK) return result;
            if (!atomicWrite.getAsBoolean()) return Reason.REJECTED;
        } finally {
            writing.remove(holder);
        }
        changed(holder);
        return Reason.OK;
    }

    @Override public Runnable observe(Consumer<Change> listener) {
        Consumer<Change> registered = Objects.requireNonNull(listener)::accept;
        listeners.add(registered);
        return () -> listeners.remove(registered);
    }

    private record State(Loadout live, Loadout saved, boolean chipsEnabled) {
        static State capture(Loadout current, boolean chipsEnabled) {
            // Native inventories can shrink the removed stack to zero before notifying us.
            var saved = current.entries().stream()
                    .map(e -> new Entry(e.slot(), e.kind(), e.stack().copy(), e.reason())).toList();
            return new State(current, new Loadout(saved, current.chipCapacity()), chipsEnabled);
        }
        boolean same(Loadout next) {
            if (!live.equals(next)) return false;
            for (int i = 0; i < saved.entries().size(); i++)
                if (saved.entries().get(i).stack().getItem() != next.entries().get(i).stack().getItem())
                    return false;
            return true;
        }
    }

    private static SlotContext location(LivingEntity holder, Slot slot) {
        String name = slot.external() ? slot.source().replace(':', '/') : slot.group();
        return new SlotContext(name, holder, slot.index(), false, true);
    }

    private static boolean serverThread(LivingEntity holder) {
        return holder.level() instanceof net.minecraft.server.level.ServerLevel level
                && level.getServer().isSameThread();
    }

    @Override public void changed(LivingEntity holder) {
        if (holder == null || holder instanceof Player || !serverThread(holder) || !writing.add(holder)) return;
        try {
            reconcile(holder, merged(holder));
        } finally {
            writing.remove(holder);
        }
    }

    private static boolean applied(Loadout view, Slot slot, ItemStack stack) {
        return view.entries().stream().anyMatch(e -> e.kind() == Kind.CHIP && e.active()
                && e.slot().equals(slot) && e.stack() == stack);
    }

    private void reconcile(LivingEntity holder, boolean registered) {
        State old = known.get(holder);
        if (!registered && old == null) return;
        Loadout current = loadout(holder);
        // Capabilities are independent of the research mask. Query outside resolve(): a handler
        // can legitimately consult the current die to decide whether its chips are enabled.
        boolean chipsEnabled = current.entries().stream().anyMatch(e -> e.kind() == Kind.CHIP && e.active())
                && CompanionChips.enabled(holder);
        if (registered && old != null && old.chipsEnabled() == chipsEnabled && old.same(current)) return;
        Loadout before = old == null ? new Loadout(List.of(), 0) : old.saved();
        for (int i = 0; i < before.entries().size(); i++) {
            Entry e = before.entries().get(i);
            if (!e.slot().external()) continue; // Curios owns its actual removal events.
            ItemStack previous = old.live().entries().get(i).stack();
            if (e.kind() == Kind.CHIP && e.stack().getItem() instanceof BaseChipItem chip) {
                // An unrelated edit must not briefly remove a health modifier or reset counters.
                if (e.active() && old.chipsEnabled() && !(chipsEnabled && applied(current, e.slot(), previous))) {
                    BaseChipItem.setChipAttributes(location(holder, e.slot()), e.stack(), false);
                    if (chip instanceof AdrenalineChipItem) AdrenalineChipItem.reconcileArmor(holder);
                }
                if (current.entries().stream().noneMatch(now -> now.stack().is(chip)))
                    chip.removedFromSource(holder, e.stack());
            } else if (e.kind() == Kind.SIGN && e.stack() == before.sign() && current.sign() != previous) {
                ItemStack removed = previous.isEmpty() ? e.stack() : previous;
                if (e.stack().getItem() instanceof BaseSignItem sign) {
                    sign.removedFromSource(holder, previous, removed);
                } else {
                    var addon = AddonSignRegistry.find(e.stack());
                    if (addon != null) {
                        try {
                            addon.onUnequip().accept(holder, removed);
                        } catch (RuntimeException failure) {
                            // Finish reconciliation so the next tick cannot replay this removal.
                            System.getLogger("AstralDice/Equipment").log(System.Logger.Level.ERROR,
                                    "Add-on sign removal failed for " + e.stack().getItem(), failure);
                        }
                    }
                }
            }
        }
        if (!before.activeSign().isEmpty() && current.activeSign().isEmpty())
            SignDiceState.suspendEntitySkills(holder);
        DiceCurioItem.refreshChipSlotCountForEntity(holder);
        for (Entry e : current.entries()) {
            if (e.kind() != Kind.CHIP) continue;
            // Built-in chips derive modifier IDs from the item. An inactive Curios duplicate
            // must never clear the same modifier owned by a live stack in a different slot.
            if (!e.active() && chipsEnabled && current.entries().stream()
                    .anyMatch(other -> other.active() && other.stack().is(e.stack().getItem()))) continue;
            if (e.slot().external() && (!e.active() || !chipsEnabled || old != null && old.chipsEnabled()
                    && applied(old.live(), e.slot(), e.stack()))) continue;
            BaseChipItem.setChipAttributes(location(holder, e.slot()), e.stack(),
                    e.active() && chipsEnabled);
        }
        if (registered) known.put(holder, State.capture(current, chipsEnabled));
        else known.remove(holder);
        if (!before.entries().isEmpty() || !current.entries().isEmpty()) {
            Change change = new Change(holder, before, current);
            for (Consumer<Change> listener : listeners) listener.accept(change);
        }
    }

    /** External equipment has no Curios lifecycle. Never replay a Curios callback for a real Curios stack. */
    public static void tick(LivingEntity holder) {
        if (holder instanceof Player || holder.level().isClientSide()) return;
        if (!merged(holder) && !INSTANCE.known.containsKey(holder)) return;
        INSTANCE.changed(holder);
        State state = INSTANCE.known.get(holder);
        if (state == null) return;
        boolean adrenaline = false;
        for (Entry e : state.live().entries()) {
            if (!e.slot().external() || !e.active()) continue;
            if (e.stack().getItem() instanceof BaseSignItem sign)
                sign.tickEquipped(location(holder, e.slot()), e.stack());
            if (e.stack().getItem() instanceof AdrenalineChipItem) adrenaline = true;
        }
        if (adrenaline && state.chipsEnabled()) AdrenalineChipItem.reconcileArmor(holder);
    }
}
