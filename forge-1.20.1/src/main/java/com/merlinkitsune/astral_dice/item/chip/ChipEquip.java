package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.merlinkitsune.starengine.item.CuriosCompat;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 筹码装备判定的通用入口（与 {@code isEquipped(Player)} 家族等价，但宿主放宽到 {@link LivingEntity}）。
 *
 * <p>forge 1.20.1 的 Curios 5.x 返回 {@code LazyOptional}，因此这里用
 * {@code getStacksHandler("chip")} + 逐槽比较，而不是 1.21.1 的 {@code findCurios}。
 */
public final class ChipEquip {

    private static final String CHIP_SLOT = "chip";

    private ChipEquip() {
    }

    public static boolean isEquipped(LivingEntity entity, Supplier<? extends Item> item) {
        return entity != null && item != null && active(entity, item.get());
    }

    static boolean active(LivingEntity entity, Item target) {
        if (CompanionEquipment.merged(entity)) return target != null && CompanionEquipment.INSTANCE.loadout(entity).chips().stream()
                .anyMatch(s -> s.is(target) && CompanionChips.usable(entity, s));
        return target != null && CuriosCompat.getCuriosInventory(entity)
                .flatMap(handler -> handler.findFirstCurio(stack -> stack.is(target) && CompanionChips.usable(entity, stack)))
                .isPresent();
    }

    // Physical ownership also includes temporarily suspended equipment (shop duplicate checks).
    public static List<ItemStack> equippedChips(LivingEntity entity) {
        if (CompanionEquipment.merged(entity)) return CompanionEquipment.INSTANCE.loadout(entity).chips();
        if (entity == null) return List.of();
        List<ItemStack> result = new ArrayList<>();
        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            ICurioStacksHandler stacks = handler.getStacksHandler(CHIP_SLOT).orElse(null);
            if (stacks == null) return;
            var inv = stacks.getStacks();
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (!stack.isEmpty() && stack.getItem() instanceof BaseChipItem) {
                    result.add(stack);
                }
            }
        });
        return result;
    }
}
