import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.chip.BaseChipItem;
import com.merlinkitsune.astral_dice.item.chip.CompanionChips;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.sign.*;
import com.merlinkitsune.astral_dice.shop.AddonChipRegistry;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import com.merlinkitsune.starengine.api.astral.EquipmentAccess.*;
import com.merlinkitsune.starengine.api.astral.chip.AddonChipSpec;
import com.merlinkitsune.starengine.api.astral.chip.ChipEquipScope;
import com.merlinkitsune.starengine.api.content.chip.ChipCategory;
import com.merlinkitsune.starengine.api.content.chip.ChipSchool;
import java.util.*;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.common.inventory.DynamicStackHandler;
import top.theillusivec4.curios.common.capability.CurioInventory;
import top.theillusivec4.curios.common.capability.CurioInventoryCapability;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import static net.minecraft.world.item.ItemStack.EMPTY;

public class EquipmentTest {
    static final CompanionEquipment api = CompanionEquipment.INSTANCE;
    static final LivingEntity maid = new LivingEntity();
    static final ItemStack[] bag = new ItemStack[30];
    static final String id = "test:bag";
    static int open = 10;

    static Edit edit(int index, ItemStack stack) {
        return new Edit(Slot.external(id, index), bag[index], stack);
    }
    static Reason check(Edit... edits) { return api.previewChange(maid, List.of(edits)); }

    static ItemStack addon(String id, ChipEquipScope scope, boolean advanced, boolean allowed) {
        var item = new Item();
        AddonChipRegistry.register(new AddonChipSpec("test:" + id, () -> item, 1,
                ChipSchool.GENERIC, ChipCategory.SUPPORT, advanced, null, scope,
                holder -> allowed && holder == maid, 0, 1));
        return new ItemStack(item);
    }

    static void checkAddons() {
        var sign = new ItemStack(AddonSignRegistry.sign);
        var advanced = addon("advanced", ChipEquipScope.MAID_ONLY, true, true);
        var owner = addon("owner", ChipEquipScope.OWNER_ONLY, false, true);
        var denied = addon("denied", ChipEquipScope.BOTH, false, false);
        assert api.classify(sign) == Kind.SIGN && api.classify(advanced) == Kind.CHIP;
        assert check(edit(2, new ItemStack(new Item()))) == Reason.WRONG_SLOT;
        assert check(edit(2, sign)) == Reason.OK;
        assert check(edit(2, sign), edit(3, sign.copy())) == Reason.DUPLICATE;
        assert check(edit(2, owner)) == Reason.INVALID;
        assert check(edit(2, denied)) == Reason.INVALID;
        assert check(edit(2, advanced)) == Reason.LOCKED;
        ChipResearch.ADVANCED.permitted = maid;
        assert check(edit(2, advanced)) == Reason.OK;
        assert check(edit(2, advanced), edit(3, advanced.copy())) == Reason.DUPLICATE;
        // A registered add-on can use a plain Item. Exercise reconciliation, not only the preview.
        AddonChipRegistry.freeze();
        assert api.commitChange(maid, List.of(edit(2, advanced), edit(3, sign)), () -> {
            bag[2] = advanced;
            bag[3] = sign;
            return true;
        }) == Reason.OK;
        CompanionEquipment.tick(maid);
        assert api.loadout(maid).active(advanced) && api.loadout(maid).activeSign() == sign;
        ChipResearch.ADVANCED.permitted = null;
        CompanionEquipment.tick(maid);
        assert !api.loadout(maid).active(advanced) && AddonSignRegistry.removed == 0;
        ChipResearch.ADVANCED.permitted = maid;
        CompanionEquipment.tick(maid);
        assert api.loadout(maid).active(advanced) && BaseChipItem.writes == 0;
        var die = bag[0];
        bag[0] = EMPTY;
        api.changed(maid);
        assert api.loadout(maid).activeSign().isEmpty() && AddonSignRegistry.removed == 0;
        bag[0] = die;
        api.changed(maid);
        assert api.commitChange(maid, List.of(edit(2, EMPTY), edit(3, EMPTY)), () -> {
            bag[2] = EMPTY;
            bag[3] = EMPTY;
            return true;
        }) == Reason.OK;
        assert AddonSignRegistry.removed == 1 && AddonSignRegistry.last == sign;
        assert AddonSignRegistry.holder == maid && BaseChipItem.writes == 0;
        // A source may shrink the old stack before it notifies us. The callback still needs a sign.
        var consumed = sign.copy();
        bag[3] = consumed;
        api.changed(maid);
        consumed.item = null;
        bag[3] = EMPTY;
        api.changed(maid);
        CompanionEquipment.tick(maid);
        assert AddonSignRegistry.removed == 2 && AddonSignRegistry.last != consumed;
        assert AddonSignRegistry.last.is(AddonSignRegistry.sign);
        bag[0] = EMPTY;
        bag[2] = sign;
        bag[3] = sign.copy();
        api.changed(maid);
        bag[3] = EMPTY;
        api.changed(maid);
        assert AddonSignRegistry.removed == 2; // A duplicate was never the equipped sign.
        AddonSignRegistry.fail = true;
        bag[2] = EMPTY;
        api.changed(maid);
        CompanionEquipment.tick(maid);
        AddonSignRegistry.fail = false;
        assert AddonSignRegistry.removed == 3 && AddonSignRegistry.last == sign;
        bag[0] = die;
        api.changed(maid);
        ChipResearch.ADVANCED.permitted = null;
    }

    public static void main(String[] args) {
        Arrays.fill(bag, EMPTY);
        Source source = new Source() {
            public boolean supports(LivingEntity h) { return true; }
            public int size(LivingEntity h) { return bag.length; }
            public ItemStack stack(LivingEntity h, int i) { return bag[i]; }
            public boolean enabled(LivingEntity h, int i) { return i < open; }
        };
        var unregister = api.registerSource(id, source);
        assert !api.hasExternalSource(new Player());
        var die = new ItemStack(new DiceCurioItem());
        var sign = new ItemStack(new MimiSignItem());
        var a = new ItemStack(new BaseChipItem());
        var b = new ItemStack(new BaseChipItem());
        var c = new ItemStack(new BaseChipItem());
        var generic = new ItemStack(new BaseChipItem());
        var first = api.registerCuriosOnly(LivingEntity.class);
        var last = api.registerCuriosOnly(LivingEntity.class);
        first.run();
        first.run();
        bag[0] = die;
        assert api.loadout(maid).dice().isEmpty();
        assert !api.hasExternalSource(maid) && CompanionEquipment.merged(maid);
        assert !CompanionEquipment.merged(new Player());
        assert check(edit(1, sign)) != Reason.OK;
        bag[0] = EMPTY;
        // A temporary Curios table is not visible via equipmentHandler. A live insertion
        // (even nested inside a restore) must never use the saved-stack path.
        ChipResearch.locked = a.item;
        for (var item : List.of(a, sign, die)) {
            var group = CompanionEquipment.group(api.classify(item));
            var ctx = new SlotContext(group, maid, 0, false, true);
            assert !DynamicStackHandler.isItemValid(ctx, item);
            assert CurioInventoryCapability.CurioInventoryWrapper.readTag(ctx, item);
            assert CurioInventory.init(ctx, item, false);
            assert CurioInventory.loadInventoryConfiguration(ctx, item);
            var cosmetic = new SlotContext(group, maid, 0, true, true);
            assert CurioInventory.init(cosmetic, item, false);
            assert !CurioInventory.init(cosmetic, item, true);
            assert !CurioInventory.init(ctx, item, true);
            assert !CurioInventory.init(new SlotContext("other", maid, 0, false, true), item, false);
        }
        assert !CompanionEquipment.restoringCurio(new SlotContext("chip", maid, 0, false, true), a);
        last.run();
        assert api.hasExternalSource(maid);
        ChipResearch.locked = null;
        a.item.school = School.A;
        b.item.school = School.B;
        c.item.school = School.C;
        assert check(edit(0, a)) == Reason.NO_DICE;
        assert check(edit(9, sign)) == Reason.OK;
        for (int size : new int[]{10, 20, 30}) {
            open = size;
            assert check(edit(size - 1, die)) == Reason.OK;
            if (size < 30) assert check(edit(size, die)) == Reason.INACTIVE;
        }
        bag[0] = die;
        checkAddons();
        bag[29] = sign;
        bag[1] = a;
        assert api.loadout(maid).dice() == die && api.loadout(maid).activeSign() == sign;
        assert api.loadout(maid).chipCapacity() == 3;
        for (String group : List.of("dice", "stand", "chip")) {
            CurioSlotUtil.handlers.put(group, new CurioSlotUtil());
            var item = group.equals("dice") ? die : group.equals("stand") ? sign : a;
            assert check(new Edit(Slot.curio(group, 0), EMPTY, item.copy())) == Reason.DUPLICATE;
        }
        var slot = CurioSlotUtil.handlers.get("chip");
        slot.stack = b;
        assert check(edit(10, c)) == Reason.SCHOOL_LIMIT;
        assert check(edit(10, generic)) == Reason.OK;
        bag[10] = generic;
        assert check(edit(11, new ItemStack(new BaseChipItem()))) == Reason.CAPACITY;
        assert check(edit(1, b), new Edit(Slot.curio("chip", 0), b, a)) == Reason.OK;
        assert check(edit(1, EMPTY), edit(1, c)) == Reason.INVALID;
        assert check(new Edit(Slot.external(id, 1), a.copy(), EMPTY)) == Reason.STALE;
        var changes = new ArrayList<Change>();
        var stop = api.observe(changes::add);
        CompanionEquipment.tick(maid);
        assert BaseSignItem.ticks == 1 && BaseChipItem.balance == 2;
        assert BaseChipItem.writes == 2;
        assert api.commitChange(maid, List.of(edit(10, EMPTY)), () -> false) == Reason.REJECTED;
        assert api.commitChange(maid, List.of(edit(10, EMPTY), edit(20, generic)), () -> {
            bag[10] = EMPTY;
            api.changed(maid);
            bag[20] = generic;
            return true;
        }) == Reason.OK;
        assert changes.size() == 2 && BaseChipItem.balance == 2;
        assert BaseChipItem.writes == 4; // only the moved chip changed, the other modifier never dropped
        CompanionChips.allowed = false;
        api.changed(maid);
        assert BaseChipItem.balance == 0;
        CompanionChips.allowed = true;
        api.changed(maid);
        assert BaseChipItem.balance == 2;
        ChipResearch.locked = a.item;
        api.changed(maid);
        assert !api.loadout(maid).active(a) && bag[1] == a && BaseChipItem.balance == 1;
        assert check(edit(1, a.copy())) == Reason.LOCKED;
        assert check(edit(11, c)) == Reason.CAPACITY; // retained stacks still take physical space
        assert check(edit(20, c)) == Reason.OK; // but a locked school does not occupy a school quota
        generic.item = null;
        api.changed(maid);
        assert BaseChipItem.balance == 0 && changes.get(5).before().chips().size() == 2;
        bag[0] = EMPTY;
        CompanionEquipment.tick(maid);
        assert api.loadout(maid).activeSign().isEmpty() && api.loadout(maid).sign() == sign;
        assert BaseSignItem.ticks == 1;
        stop.run();
        assert check(edit(0, die)) == Reason.OK; // offline owner, locked chip remains suspended
        var low = new DiceCurioItem();
        low.slots = 0;
        assert check(edit(0, new ItemStack(low))) == Reason.CAPACITY; // two chips, only Mimi bonus
        bag[29] = EMPTY;
        slot.stack = EMPTY;
        assert check(edit(0, new ItemStack(low))) == Reason.CAPACITY; // locked chip, zero slots
        bag[1] = EMPTY;
        assert check(edit(0, new ItemStack(low))) == Reason.OK;
        bag[0] = die;
        bag[1] = a;
        ChipResearch.locked = null;
        slot.enabled = false;
        slot.stack = a.copy();
        api.changed(maid);
        assert BaseChipItem.modifiers.contains(a.item);
        bag[2] = b;
        api.changed(maid);
        assert BaseChipItem.modifiers.contains(a.item);
        assert BaseChipItem.modifiers.contains(b.item);
        bag[3] = new ItemStack(AddonSignRegistry.sign);
        api.changed(maid);
        unregister.run();
        unregister.run();
        CompanionEquipment.tick(maid);
        CompanionEquipment.tick(maid);
        assert AddonSignRegistry.removed == 4 && AddonSignRegistry.last == bag[3];
        assert !api.hasExternalSource(maid);
        System.out.println("PASS merged companion equipment, boundaries, moves, permissions, cleanup");
    }
}
