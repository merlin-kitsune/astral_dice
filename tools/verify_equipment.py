"""Exercise the actual common equipment resolver and StarEngine API against in-memory inventories."""
import subprocess
import tempfile
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
ASTRAL = 'com.merlinkitsune.astral_dice.'
JAVA = ROOT / 'common/src/main/java'
COMMON = '''import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
'''
STUBS = {
    'top.theillusivec4.curios.common.inventory.DynamicStackHandler': '''class DynamicStackHandler {
        public static boolean isItemValid(SlotContext slot, ItemStack stack) {
            if (slot.cosmetic()) return com.merlinkitsune.astral_dice.item.CompanionEquipment.restoringCurio(slot, stack);
            return com.merlinkitsune.astral_dice.item.CompanionEquipment.acceptsCurio(slot, stack);
        }
        public static boolean insertItem(SlotContext slot, ItemStack stack) { return isItemValid(slot, stack); }
    }''',
    'top.theillusivec4.curios.common.capability.CurioInventoryCapability': '''class CurioInventoryCapability {
        public static class CurioInventoryWrapper {
            public static boolean readTag(SlotContext slot, ItemStack stack) {
                java.util.function.BooleanSupplier restore = () ->
                    top.theillusivec4.curios.common.inventory.DynamicStackHandler.isItemValid(slot, stack);
                return restore.getAsBoolean();
            }
        }
    }''',
    'top.theillusivec4.curios.common.capability.CurioInventory': '''class CurioInventory {
        public static boolean loadInventoryConfiguration(SlotContext slot, ItemStack stack) {
            return top.theillusivec4.curios.common.inventory.DynamicStackHandler.isItemValid(slot, stack);
        }
        public static boolean init(SlotContext slot, ItemStack stack, boolean nested) {
            java.util.function.BooleanSupplier restore = () -> nested
                ? top.theillusivec4.curios.common.inventory.DynamicStackHandler.insertItem(slot, stack)
                : top.theillusivec4.curios.common.inventory.DynamicStackHandler.isItemValid(slot, stack);
            return restore.getAsBoolean();
        }
    }''',
    'net.minecraft.world.entity.LivingEntity': '''class LivingEntity {
        public ObjectLevel level(){return new net.minecraft.server.level.ServerLevel();}
        public static class ObjectLevel { public boolean isClientSide(){return false;} }
    }''',
    'net.minecraft.server.level.ServerLevel': '''class ServerLevel extends LivingEntity.ObjectLevel {
        public ServerLevel getServer(){return this;} public boolean isSameThread(){return true;}
    }''',
    'net.minecraft.world.entity.player.Player': 'class Player extends LivingEntity {}',
    'net.minecraft.world.item.Item': 'class Item { public School school = School.GENERIC; }',
    'net.minecraft.world.item.Items': 'class Items { public static final Item AIR = new Item(); }',
    'com.merlinkitsune.starengine.combat.PartyRelations': '''class PartyRelations {
        public static java.util.UUID companionOwner(LivingEntity h){return null;}
    }''',
    'net.minecraft.world.item.ItemStack': '''class ItemStack {
        public static final ItemStack EMPTY = new ItemStack(null);
        public Item item;
        public ItemStack(Item i){item=i;}
        public boolean isEmpty(){return item==null;}
        public Item getItem(){return item;}
        public boolean is(Item i){return item==i;}
        public int getCount(){return isEmpty()?0:1;}
        public ItemStack copy(){return new ItemStack(item);}
    }''',
    'net.minecraft.core.registries.BuiltInRegistries':
        'class BuiltInRegistries { public static Item[] ITEM = {}; }',
    'top.theillusivec4.curios.api.SlotContext':
        'record SlotContext(String identifier, LivingEntity entity, int index, boolean cosmetic, boolean visible) {}',
    'item.CurioSlotUtil': '''class CurioSlotUtil {
        public static final java.util.Map<String, CurioSlotUtil> handlers = new java.util.HashMap<>();
        public ItemStack stack = ItemStack.EMPTY;
        public boolean enabled = true;
        public static java.util.Optional<CurioSlotUtil> equipmentHandler(LivingEntity h, String id){
            return java.util.Optional.ofNullable(handlers.get(id));
        }
        public CurioSlotUtil getStacks(){return this;}
        public int getSlots(){return 1;}
        public ItemStack getStackInSlot(int i){return stack;}
        static boolean equipmentActive(CurioSlotUtil h,int index){return h.enabled;}
    }''',
    'item.chip.BaseChipItem': '''class BaseChipItem extends Item {
        public static int balance, writes;
        public static final java.util.Set<Item> modifiers = new java.util.HashSet<>();
        public static void setChipAttributes(SlotContext ctx,ItemStack s,boolean on){
            if (!(s.item instanceof BaseChipItem)) return;
            if (on) modifiers.add(s.item); else modifiers.remove(s.item);
            if(ctx.identifier().contains("/")) {writes++; balance += on?1:-1;}
        }
        public void removedFromSource(LivingEntity h,ItemStack s){}
    }''',
    'item.chip.AdrenalineChipItem': '''class AdrenalineChipItem extends BaseChipItem {
        public static void reconcileArmor(LivingEntity h){}
    }''',
    'item.chip.CompanionChips': '''class CompanionChips {
        public static boolean allowed = true;
        public static boolean enabled(LivingEntity h){return allowed;}
    }''',
    'item.dice.DiceCurioItem': '''class DiceCurioItem extends Item {
        public static boolean isDiceItem(ItemStack s){return s.item instanceof DiceCurioItem;}
        public int slots = 2;
        public static int equipmentCapacity(ItemStack s,boolean bonus){
            return s.isEmpty()?0:((DiceCurioItem)s.item).slots+(bonus?1:0);
        }
        public static void refreshChipSlotCountForEntity(LivingEntity h){}
    }''',
    'item.sign.BaseSignItem': '''class BaseSignItem extends Item {
        public static int ticks;
        public void removedFromSource(LivingEntity h,ItemStack s,ItemStack previous){}
        public void tickEquipped(SlotContext ctx,ItemStack s){ticks++;}
    }''',
    'item.sign.MimiSignItem': 'class MimiSignItem extends BaseSignItem {}',
    'item.sign.AddonSignRegistry': '''class AddonSignRegistry {
        public static final Item sign = new Item();
        public static int removed;
        public static boolean fail;
        public static ItemStack last;
        public static LivingEntity holder;
        public static boolean isAddonSign(ItemStack s){return s.is(sign);}
        public static AddonSignRegistry find(ItemStack s){return isAddonSign(s)?new AddonSignRegistry():null;}
        public java.util.function.BiConsumer<LivingEntity,ItemStack> onUnequip(){
            return (h,s)->{
                removed++; holder=h; last=s;
                if (fail) throw new IllegalStateException("test unequip failure");
            };
        }
    }''',
    'item.sign.SignDiceState': 'class SignDiceState { public static void suspendEntitySkills(LivingEntity h){} }',
    'shop.ChipResearch': '''class ChipResearch {
        public static final ChipResearch ADVANCED = new ChipResearch();
        public LivingEntity permitted;
        public boolean unlocked(LivingEntity h){return h == permitted;}
        public boolean unlocked(int mask){return (mask & 16) != 0;}
        public static Item locked;
        public static boolean locked(LivingEntity h,ItemStack s){return s.item==locked;}
    }''',
    'shop.ChipShopCatalog': 'class ChipShopCatalog { public enum School { GENERIC, A, B, C } }',
    'shop.ChipSchoolRules': '''class ChipSchoolRules {
        public static School schoolOf(ItemStack s){return s.item.school;}
        public static boolean tryInclude(java.util.Set<School> set, School c) {
            if(c==School.GENERIC || set.contains(c)) return true;
            return set.size()<2 && set.add(c);
        }
    }''',
}


def run(folder):
    # Use the Mojmap API. Forge production jars refer to reobfuscated Minecraft fields.
    props = (ROOT / 'neoforge-1.21.1/gradle.properties').read_text(encoding='utf8').splitlines()
    version = next(s.split('=')[1] for s in props if s.startswith('starengine_version='))
    artifact = ROOT / 'build/libs' / f'starengine-neoforge-1.21.1-{version}.jar'
    with ZipFile(artifact) as jar:
        assert any(n.endswith('/EquipmentAccess.class') for n in jar.namelist()), artifact
    for name, body in STUBS.items():
        if name.startswith(('item.', 'shop.')):
            name = ASTRAL + name
        path = folder / (name.replace('.', '/') + '.java')
        path.parent.mkdir(exist_ok=True, parents=True)
        path.write_text('package ' + name.rsplit('.', 1)[0] + ';\n' + COMMON + 'public ' + body, encoding='utf8')
    package = JAVA / ASTRAL.replace('.', '/')
    subprocess.run(['javac', '-proc:none', '-encoding', 'UTF-8', '-d', folder, '-cp', artifact,
                    package / 'item/CompanionEquipment.java', package / 'shop/AddonChipRegistry.java',
                    ROOT / 'tools/equipment-tests/EquipmentTest.java', *folder.rglob('*.java')], check=True)
    import os
    subprocess.run(['java', '-ea', '-cp', os.pathsep.join(map(str, (folder, artifact))), 'EquipmentTest'], check=True)


if __name__ == '__main__':
    with tempfile.TemporaryDirectory() as tmp:
        run(Path(tmp))
