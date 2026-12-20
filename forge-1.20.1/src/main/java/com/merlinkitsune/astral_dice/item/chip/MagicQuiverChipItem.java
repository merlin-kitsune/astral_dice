package com.merlinkitsune.astral_dice.item.chip;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.item.CuriosCompat;

import com.merlinkitsune.astral_dice.combat.SpellDamageContext;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem;

/** Refunds the damaging card that hit a previously marked target. */
public class MagicQuiverChipItem extends BaseChipItem {
    public static final int COOLDOWN_TICKS = 600;

    public MagicQuiverChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.MAGIC_QUIVER.get())).isPresent();
    }

    public static boolean canRefund(SpellDamageContext hit) {
        Player player = hit.attacker;
        return hit.hasCurio(ModItems.MAGIC_QUIVER.get())
                && CurioSlotUtil.hasDiceEquipped(player)
                && player.level().getGameTime() >= ModAttachments.getMagicQuiverCooldownEnd(player)
                && MarkManager.getLevel(hit.target) > 0
                && BaseEffectCardItem.isDamageEffectCard(ModDamageTypes.effectCard(hit.source));
    }

    /** The initial mark check runs before any effect of this hit applies a new mark. */
    public static void refundOnHit(SpellDamageContext hit) {
        Player player = hit.attacker;
        long now = player.level().getGameTime();
        if (!isEquipped(player) || now < ModAttachments.getMagicQuiverCooldownEnd(player)) return;
        ItemStack card = ModDamageTypes.effectCard(hit.source).copy();
        ModAttachments.setMagicQuiverCooldownEnd(player, now + COOLDOWN_TICKS);
        MarkManager.apply(hit.target);
        com.merlinkitsune.astral_dice.component.ModDataComponents.QUIVER_REFUND.set(card, true);
        VitaminPillChipItem.giveCard(player, card);
    }
}
