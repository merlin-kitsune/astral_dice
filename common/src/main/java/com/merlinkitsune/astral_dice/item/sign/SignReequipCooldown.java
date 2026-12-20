package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 只惩罚施放者重新装备同种立牌。一次性伤害、已回收的控制和纯自强化不计。 */
public final class SignReequipCooldown {
    private SignReequipCooldown() {}

    // Curios 可在下一拍才比较槽位快照。捕获一次真实搬动，覆盖同拍取下再放回及同款互换。
    public record Slot(ItemStack before, BaseSignItem old) {
        public void finish(Player player) {
            ItemStack after = BaseSignItem.equippedSignStack(player);
            if (after == before) return;
            if (old != null) removed(player, old);
            if (after.getItem() instanceof BaseSignItem sign) equipped(player, sign);
        }
    }

    public static Slot capture(Player player) {
        if (player == null || player.level().isClientSide()) return null;
        ItemStack stack = BaseSignItem.equippedSignStack(player);
        return new Slot(stack, stack.getItem() instanceof BaseSignItem sign ? sign : null);
    }

    static boolean required(String id) {
        return switch (id) {
            // 发给他人的物品、治疗、状态、商店权益及联动奖励。
            case "parunan_sign", "lulu_sign", "fanny_sign", "haiqing_sign", "bonnie_sign", "fen_sign",
                 "pandaman_sign", "ren_sign", "zhao_sign", "teru_sign", "mamushi_sign", "hanna_sign",
                 "kangel_sign", "ame_sign", "jill_sign", "al_sign", "dorothy_sign", "deepseek_sign",
                 "ema_sign", "claude_sign", "gpt_sign" -> true;
            // 保留的反击层数、放置物或仍留在目标上的标记。
            case "moses_sign", "sherry_sign", "megas_sign", "souri_sign", "inkshadow_sign",
                 "sykes_sign", "z3000_sign" -> true;
            default -> false;
        };
    }

    static void removed(Player player, BaseSignItem sign) {
        if (player.level().isClientSide() || !player.isAlive()) return;
        var key = BuiltInRegistries.ITEM.getKey(sign);
        if (!"astral_dice".equals(key.getNamespace())) return;
        String id = key.getPath();
        SignControls.release(player, id);
        if (!required(id)) return;
        var before = ModAttachments.getSignReequip(player);
        var after = before.remove(id);
        if (after != before) ModAttachments.setSignReequip(player, after);
    }

    static void equipped(Player player, BaseSignItem sign) {
        if (player.level().isClientSide() || !player.isAlive()) return;
        var state = ModAttachments.getSignReequip(player);
        if (state.pending().isEmpty()) return;
        var key = BuiltInRegistries.ITEM.getKey(sign);
        if (!"astral_dice".equals(key.getNamespace()) || !state.pending().contains(key.getPath())) return;
        var next = state.equip(key.getPath(), player.level().getGameTime(), sign.registeredActiveCooldownTicks());
        ModAttachments.setSignReequip(player, next);
        if (SignActiveLockMachine.getSignActiveLockSignId(player).isEmpty()) finish(player);
    }

    /** 保留先前技能的生效期、减免池和更长的冷却。重装冷却忽略额外电池等减免。 */
    static void finish(Player player) {
        var state = ModAttachments.getSignReequip(player);
        if (state.until() == 0) return;
        if (state.until() > ModAttachments.getSignActiveCooldownEnd(player)) {
            ModAttachments.setSignActiveCooldownEnd(player, state.until());
            ModAttachments.setSignActiveMaxCooldown(player, state.ticks());
            ModAttachments.setSignActiveMaxCooldownBase(player, state.ticks());
        }
        ModAttachments.setSignReequip(player, state.clearDeadline());
    }
}
