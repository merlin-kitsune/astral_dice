package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.sign.LinglingSignManager;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** 怪力乱神的拾取与丢出转换。 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class LinglingSignEvents {

    private LinglingSignEvents() {
    }

    // ── §4.2 拾取路障 ⇒ 自动转强化拒止 ─────────────────────────────────────────

    @SubscribeEvent
    public static void onItemPickup(EntityItemPickupEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        // 立牌离身时拾取到的强化拒止卡牌要立即变回路障（不等下一个 10t 对账）。
        // Forge 的 EntityItemPickupEvent 在**入包之前**派发（见本类 §4.2 说明）：直接改掉落物内容，
        // 让它以路障形态入包，规则①的「立即」才算成立。
        LinglingSignManager.reconcileInventory(player);
        ItemEntity itemEntity = event.getItem();
        if (!LinglingSignManager.hasSign(player)) {
            ItemStack picked = itemEntity.getItem();
            if (LinglingSignManager.isRepulsion(picked)) {
                itemEntity.setItem(LinglingSignManager.toBarricade(picked));
            }
            return;
        }
        // 立牌在位仍需骰子才恢复「路障 ⇒ 强化拒止」的入包转换（与 neo 的同名判断一致，也和本文件
        // onItemToss 的 isEquipped 口径对齐）——本批只改「没有立牌」那一支，不放开骰子前提。
        if (!LinglingSignManager.isEquipped(player)) return;
        ItemStack stack = itemEntity.getItem();
        if (!LinglingSignManager.isBarricade(stack)) return;
        // 只换掉落物内容(数量不变);不取消拾取、不入背包、不丢弃 ⇒ 原版随后正常入包
        itemEntity.setItem(LinglingSignManager.toRepulsion(stack.copy(), player));
    }

    // ── §4.5 丢出强化拒止 ⇒ 入世前替换为路障 ───────────────────────────────────

    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.level().isClientSide) return;
        if (!LinglingSignManager.isEquipped(player)) return;
        ItemEntity entity = event.getEntity();
        ItemStack stack = entity.getItem();
        if (!LinglingSignManager.isRepulsion(stack)) return;
        entity.setItem(LinglingSignManager.toBarricade(stack));
    }
}
