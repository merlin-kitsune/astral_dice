package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 立牌装备判定统一入口（等价重构）：
 * 原 22 个立牌类各自维护的 {@code static boolean isEquipped(Player)} 均为
 * 「已佩戴骰子（总闸门）+ Curios 中存在该立牌」的同一套判定，收敛到此单一实现。
 */
public final class SignEquipCheck {
    private SignEquipCheck() {
    }

    /**
     * 立牌是否**在位**（只看 Curios {@code stand} 槽，**不含骰子闸门**）。
     *
     * <p>2026-10-27 用户裁决「强化拒止必须依附于怪力乱神立牌」引入：这是**合法性**判据，
     * 不是**功能性**判据 —— 换骰子只让功能暂时不生效，不该把强化拒止销毁；只有立牌离身才算失去依附。
     */
    public static boolean hasSign(Player player, Item signItem) {
        return hasSign((LivingEntity) player, signItem);
    }

    public static boolean hasSign(LivingEntity player, Item signItem) {
        if (CompanionEquipment.merged(player)) return signItem != null && CompanionEquipment.INSTANCE.loadout(player).sign().is(signItem);
        if (player == null || signItem == null) return false;
        var curios = CuriosApi.getCuriosInventory(player);
        if (curios.isEmpty()) return false;
        var standOpt = curios.get().getStacksHandler("stand");
        if (standOpt.isEmpty()) return false;
        var stacks = standOpt.get().getStacks();
        for (int i = 0; i < stacks.getSlots(); i++) {
            if (stacks.getStackInSlot(i).is(signItem)) return true;
        }
        return false;
    }

    /** 是否佩戴了 {@code signItem} 且已佩戴骰子（被动统计的前提）。 */
    public static boolean isEquipped(Player player, Item signItem) {
        return isEquipped((LivingEntity) player, signItem);
    }

    public static boolean isEquipped(LivingEntity player, Item signItem) {
        return !findActiveSign(player, signItem).isEmpty();
    }

    /** 装备中的可用立牌。骰子与立牌必须同时在对应饰品中。 */
    public static ItemStack findActiveSign(LivingEntity holder, Item signItem) {
        if (signItem == null) return ItemStack.EMPTY;
        return findActiveSign(holder, stack -> stack.is(signItem));
    }

    public static ItemStack findActiveSign(LivingEntity holder, java.util.function.Predicate<ItemStack> matches) {
        if (holder == null || matches == null) return ItemStack.EMPTY;
        if (!CurioSlotUtil.hasDiceEquipped(holder) || !(holder instanceof Player)
                && !com.merlinkitsune.astral_dice.target.PlayerLikeTargets.supports(holder,
                    com.merlinkitsune.astral_dice.target.PlayerLikeTargets.Capability.SIGNS)) return ItemStack.EMPTY;
        if (CompanionEquipment.merged(holder)) {
            ItemStack active = CompanionEquipment.INSTANCE.loadout(holder).activeSign();
            return !active.isEmpty() && matches.test(active) ? active : ItemStack.EMPTY;
        }
        var curios = CuriosApi.getCuriosInventory(holder);
        if (curios.isEmpty()) return ItemStack.EMPTY;
        var standOpt = curios.get().getStacksHandler("stand");
        if (standOpt.isEmpty()) return ItemStack.EMPTY;
        var stand = standOpt.get();
        var stacks = stand.getStacks();
        var activeStates = stand.getActiveStates();
        for (int i = 0; i < stacks.getSlots(); i++) {
            if (i < activeStates.size() && !activeStates.get(i)) continue;
            ItemStack s = stacks.getStackInSlot(i);
            if (!s.isEmpty() && matches.test(s)) return s;
        }
        return ItemStack.EMPTY;
    }

    /** 检查非外观 {@code stand} 槽位中是否直接持有该精确物品栈引用。 */
    public static boolean hasStandStack(LivingEntity holder, ItemStack target) {
        if (CompanionEquipment.merged(holder)) return target != null && !target.isEmpty() && CompanionEquipment.INSTANCE.loadout(holder).sign() == target;
        if (holder == null || target == null || target.isEmpty()) return false;
        var curios = CuriosApi.getCuriosInventory(holder);
        if (curios.isEmpty()) return false;
        var standOpt = curios.get().getStacksHandler("stand");
        if (standOpt.isEmpty()) return false;
        var stacks = standOpt.get().getStacks();
        for (int i = 0; i < stacks.getSlots(); i++) {
            if (stacks.getStackInSlot(i) == target) return true;
        }
        return false;
    }

    /** 收集实体非外观 {@code stand} 槽中所有当前激活且生效的立牌（需同时佩戴骰子，非玩家需支持 {@code SIGNS}）。 */
    public static java.util.List<BaseSignItem> collectActiveSigns(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide() || !CurioSlotUtil.hasDiceEquipped(holder)) {
            return java.util.List.of();
        }
        if (!(holder instanceof Player) && !com.merlinkitsune.astral_dice.target.PlayerLikeTargets.supports(holder,
                com.merlinkitsune.astral_dice.target.PlayerLikeTargets.Capability.SIGNS)) {
            return java.util.List.of();
        }
        if (CompanionEquipment.merged(holder)) {
            var sign = CompanionEquipment.INSTANCE.loadout(holder).activeSign();
            return sign.getItem() instanceof BaseSignItem item ? java.util.List.of(item) : java.util.List.of();
        }
        var curios = CuriosApi.getCuriosInventory(holder);
        if (curios.isEmpty()) return java.util.List.of();
        var standOpt = curios.get().getStacksHandler("stand");
        if (standOpt.isEmpty()) return java.util.List.of();
        var stand = standOpt.get();
        var stacks = stand.getStacks();
        var activeStates = stand.getActiveStates();
        java.util.List<BaseSignItem> signs = new java.util.ArrayList<>(stacks.getSlots());
        for (int i = 0; i < stacks.getSlots(); i++) {
            if (i < activeStates.size() && !activeStates.get(i)) continue;
            ItemStack s = stacks.getStackInSlot(i);
            if (!s.isEmpty() && s.getItem() instanceof BaseSignItem sign) {
                signs.add(sign);
            }
        }
        return signs;
    }
}
