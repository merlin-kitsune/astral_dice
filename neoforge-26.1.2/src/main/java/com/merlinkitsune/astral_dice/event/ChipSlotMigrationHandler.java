package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.common.data.CuriosSlotResources;

@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class ChipSlotMigrationHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChipSlotMigrationHandler.class);
    /** 筹码栏槽位 id（与 data/astral_dice/curios/slots/chip.json 同名）。 */
    private static final String CHIP = "chip";

    private ChipSlotMigrationHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDatapackSyncBefore(OnDatapackSyncEvent event) {
        // 15.0.1 起 Curios 在同步时自行解析槽位。原始数据只可消费一次，重复解析会清空全服槽位。
        if (event.getPlayer() == null && needsSlotPopulation()) {
            CuriosSlotResources resources = CuriosSlotResources.SERVER;
            if (resources.getSlots().isEmpty()) {
                try {
                    resources.populateData();
                } catch (RuntimeException ex) {
                    LOGGER.error("[Astral Dice] Curios 槽位数据解析失败，跳过本次筹码迁移", ex);
                    return;
                }
            }
        }
    }

    private static boolean needsSlotPopulation() {
        return ModList.get().getModContainerById("curios")
                .map(mod -> mod.getModInfo().getVersion().toString())
                .filter(version -> version.equals("15.0.0") || version.startsWith("15.0.0+"))
                .isPresent();
    }

    /**
     * Curios 15 用数据包基础尺寸搬移旧物品，筹码栏在骰子修饰符生效前为 0。
     * 仅在 Curios 确实重建此玩家库存时暂存物品，结束后按新尺寸恢复，包括装饰槽。
     */
    public static void migrate(ICuriosItemHandler inventory, Runnable load) {
        if (!(inventory.getWearer() instanceof ServerPlayer player)) {
            load.run();
            return;
        }
        ICurioStacksHandler previous = inventory.getStacksHandler(CHIP).orElse(null);
        List<SavedChip> saved = new ArrayList<>();
        try {
            if (previous != null) {
                take(previous.getStacks(), false, saved);
                take(previous.getCosmeticStacks(), true, saved);
            }
            load.run();
        } finally {
            // 即使此前没有筹码栏，恢复数据包后也必须在首个同步包之前算好尺寸。
            restore(player, inventory, previous, saved);
        }
    }

    private static void take(IDynamicStackHandler slots, boolean cosmetic, List<SavedChip> saved) {
        for (int i = 0; i < slots.getSlots(); i++) {
            ItemStack stack = slots.getStackInSlot(i);
            if (!stack.isEmpty()) {
                try {
                    slots.setStackInSlot(i, ItemStack.EMPTY);
                } finally {
                    if (slots.getStackInSlot(i).isEmpty()) {
                        saved.add(new SavedChip(i, cosmetic, stack));
                    }
                }
            }
        }
    }

    private static void restore(ServerPlayer player, ICuriosItemHandler inventory,
                                ICurioStacksHandler previous, List<SavedChip> saved) {
        ICurioStacksHandler current = null;
        try {
            current = inventory.getStacksHandler(CHIP).orElse(null);
        } catch (RuntimeException ex) {
            LOGGER.error("[Astral Dice] 无法读取重建后的筹码栏，退回已取出的筹码", ex);
        }
        if (current != null && current != previous) {
            try {
                DiceCurioItem.refreshChipSlotCount(player);
            } catch (RuntimeException ex) {
                LOGGER.error("[Astral Dice] 筹码栏尺寸刷新失败，按现有尺寸恢复", ex);
            }
        }
        List<SavedChip> rejected = new ArrayList<>();
        Set<Item> equipped = new HashSet<>();
        for (SavedChip chip : saved) {
            try {
                if (current != null && chip.putBack(current, current == previous)) {
                    if (!chip.cosmetic) equipped.add(chip.stack.getItem());
                    continue;
                }
            } catch (RuntimeException ex) {
                LOGGER.error("[Astral Dice] 筹码槽 {} 校验或写入失败，单独退回该物品", chip.index, ex);
            }
            rejected.add(chip);
        }

        // 以本次实际恢复的功能槽判断同款重复，避免在异常路径再次遍历所有饰品。
        for (SavedChip chip : rejected) {
            if (!chip.cosmetic) {
                try {
                    SlotContext context = new SlotContext(CHIP, player, chip.index, false, previous.isVisible());
                    ICurioItem.forEachModifier(chip.stack, context, (attribute, modifier) -> {
                        var instance = player.getAttribute(attribute);
                        if (instance != null) instance.removeModifier(modifier);
                    });
                } catch (RuntimeException ex) {
                    LOGGER.error("[Astral Dice] 筹码槽 {} 属性清除失败", chip.index, ex);
                }
                if (!equipped.contains(chip.stack.getItem())) {
                    CurioSlotUtil.notifyChipUnequipIfUntracked(player, null, chip.index, chip.stack);
                }
            }
            returnChip(player, inventory, chip.stack);
        }
    }

    private static void returnChip(ServerPlayer player, ICuriosItemHandler inventory, ItemStack stack) {
        // 迁移退回已有物品，满包时在原地生成物品实体，不走玩家主动丢弃事件。
        try {
            var bag = player.getInventory();
            if (stack.isStackable()) {
                // 创造模式的 Inventory.add 可能丢弃塞不下的部分，按实际余量逐格合并。
                while (!stack.isEmpty()) {
                    int merge = bag.getSlotWithRemainingSpace(stack);
                    if (merge < 0) break;
                    ItemStack existing = bag.getItem(merge);
                    int moved = Math.min(stack.getCount(), bag.getMaxStackSize(existing) - existing.getCount());
                    if (moved <= 0) break;
                    existing.grow(moved);
                    stack.shrink(moved);
                    bag.setChanged();
                }
                if (stack.isEmpty()) return;
            }
            int slot = bag.getFreeSlot();
            if (slot >= 0) {
                bag.setItem(slot, stack);
                return;
            }
            var level = player.level();
            var dropped = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), stack);
            dropped.setDefaultPickUpDelay();
            if (level.addFreshEntity(dropped)) return;
            // NeoForge 替换自定义掉落物时会丢弃原实体并取消添加，替代实体已排队。
            if (dropped.isRemoved() && stack.getItem().hasCustomEntity(stack)) return;
        } catch (RuntimeException ex) {
            LOGGER.error("[Astral Dice] 筹码退回失败，交由 Curios 处理", ex);
        }
        inventory.loseInvalidStack(stack);
    }

    private record SavedChip(int index, boolean cosmetic, ItemStack stack) {
        boolean putBack(ICurioStacksHandler handler, boolean rollback) {
            IDynamicStackHandler target = cosmetic ? handler.getCosmeticStacks() : handler.getStacks();
            // 重建中止时原槽尚在，直接回滚，避免新数据包的校验规则拒绝原物品。
            if (index >= target.getSlots() || !target.getStackInSlot(index).isEmpty()
                    || (!rollback && !target.isItemValid(index, stack))) {
                return false;
            }
            try {
                target.setStackInSlot(index, stack);
                return true;
            } catch (RuntimeException ex) {
                // 写入后的通知也可能抛异常，已落槽的物品不能再退回一次。
                if (ItemStack.matches(target.getStackInSlot(index), stack)) {
                    LOGGER.warn("[Astral Dice] 筹码槽 {} 已恢复，但写入通知失败", index, ex);
                    return true;
                }
                throw ex;
            }
        }
    }
}
