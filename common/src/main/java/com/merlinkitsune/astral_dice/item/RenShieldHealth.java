package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import net.minecraft.world.entity.player.Player;

/** 鼠鼠护盾自己的生命值。原版黄心仍显示护盾和普通伤害吸收的总和。 */
public final class RenShieldHealth {
    public static final float MAX = 6.0F;
    private static final float LEGACY_MAX = 10.0F;

    private RenShieldHealth() {
    }

    public static float remaining(Player player) {
        if (!RenShieldManager.isShielded(player)) return 0.0F;
        float value = ModAttachments.getRenShieldHealth(player);
        if (value < 0.0F) {
            // 旧存档只记录普通吸收基线。仅迁移一次，此后普通吸收的增减不再决定护盾耐久。
            value = legacyAmount(player);
            if (!player.level().isClientSide()) {
                ModAttachments.setRenShieldHealth(player, value);
                ModAttachments.setRenShieldBaselineAbsorption(player, 0.0F);
            }
        }
        // 旧存档可能还记有超过新上限的护盾。只收回多出的护盾黄心，保留其他来源的吸收。
        if (value > MAX && !player.level().isClientSide()) {
            float total = player.getAbsorptionAmount();
            ModAttachments.setRenShieldHealth(player, MAX);
            if (total > MAX) player.setAbsorptionAmount(Math.max(MAX, total - (value - MAX)));
        }
        return Math.min(MAX, value);
    }

    private static float legacyAmount(Player player) {
        return Math.min(LEGACY_MAX, Math.max(0.0F,
                player.getAbsorptionAmount() - ModAttachments.getRenShieldBaselineAbsorption(player)));
    }

    /** 给深渊试剂和效果恢复逻辑使用，排除护盾占用的黄心。 */
    public static float ordinary(Player player) {
        float shield = remaining(player);
        return Math.max(0.0F, player.getAbsorptionAmount() - shield);
    }

    /** 吸收药水移除时可能按整级扣除黄心，不允许它扣掉还未受到伤害的护盾。 */
    public static float protectExternalWrite(Player player, float amount) {
        if (amount >= MAX || player.level().isClientSide() || !RenShieldManager.isShielded(player)) return amount;
        // 存档加载时吸收和效果可能先于附件恢复，不能在 setter 里触发旧数据迁移。
        return Math.max(amount, Math.min(MAX, ModAttachments.getRenShieldHealth(player)));
    }

    static void refill(Player player, float ordinary) {
        ModAttachments.setRenShieldHealth(player, MAX);
        ModAttachments.setRenShieldBaselineAbsorption(player, 0.0F);
        player.setAbsorptionAmount(ordinary + MAX);
    }

    /** 平台已扣总吸收。只消耗本次实际抵扣的护盾值，破盾清理不得再扣一次黄心。 */
    public static void onAbsorbed(Player player, float absorbed) {
        if (!(absorbed > 0.0F) || player.level().isClientSide() || !RenShieldManager.isShielded(player)) return;
        float left = remaining(player) - absorbed;
        // 两次 float 余额相减可能留下小于总量一个 ULP 的残值。
        if (left <= Math.ulp(Math.max(MAX, player.getAbsorptionAmount()))) {
            ModAttachments.setRenShieldHealth(player, 0.0F);
            RenShieldManager.voidShield(player, "absorption_empty");
        } else {
            ModAttachments.setRenShieldHealth(player, left);
        }
    }

    /** 卸骰、移除效果或破盾时只取回还未花掉的部分。 */
    public static void release(Player player) {
        if (player.level().isClientSide()) return;
        float own = ModAttachments.getRenShieldHealth(player);
        // 旧版效果可能已被移除，仍按原基线收回剩余份额。新存档中 0 表示已结清。
        if (own == 0.0F && ModAttachments.getRenShieldBaselineAbsorption(player) == 0.0F) return;
        if (own < 0.0F) own = legacyAmount(player);
        ModAttachments.setRenShieldHealth(player, 0.0F);
        ModAttachments.setRenShieldBaselineAbsorption(player, 0.0F);
        if (own > 0.0F) player.setAbsorptionAmount(Math.max(0.0F, player.getAbsorptionAmount() - own));
    }
}
