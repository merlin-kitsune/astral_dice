package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Combat and attribute rewards. The class name is retained for existing integrations. */
public final class SignLevelSixUpgrade {
    public static final int LEVEL = 4;
    private static final int STAR_COIN_DROP_POINTS = 5;
    private static final int LOOTING_LEVEL = 2;
    private static final int FIRE_PROTECTION_LEVEL = 1;
    public static final int RESPIRATION_LEVEL = 2;
    private static final int RANGED_DAMAGE = 2;
    private static final int GUN_DAMAGE = 1;
    private static final int EFFECT_CARD_DAMAGE = 2;

    private static final SignLevelUpgrade.StatBonuses LOOT_STATS = new SignLevelUpgrade.StatBonuses(0, 4, 0, 0);
    private static final SignLevelUpgrade.StatBonuses FIRE_STATS = new SignLevelUpgrade.StatBonuses(3, 0, 4, 0);
    public static final SignLevelUpgrade.StatBonuses RESPIRATION_STATS = new SignLevelUpgrade.StatBonuses(3, 4, 0, 0);

    private SignLevelSixUpgrade() {
    }

    static SignLevelUpgrade.StatBonuses passiveStats(String path) {
        if (Group.LOOT.includes(path)) return LOOT_STATS;
        if (Group.FIRE_PROTECTION.includes(path)) return FIRE_STATS;
        if (Group.RESPIRATION.includes(path)) return RESPIRATION_STATS;
        return SignLevelUpgrade.NO_BONUSES;
    }

    public static float starCoinDropChance(float base, Entity actor) {
        if (!(actor instanceof Player player) || !Group.LOOT.isActive(player)) return base;
        return Math.min(1.0F, base + STAR_COIN_DROP_POINTS / 100.0F);
    }

    public static int lootingLevel(Entity entity) {
        return entity instanceof Player player && Group.LOOT.isActive(player) ? LOOTING_LEVEL : 0;
    }

    public static int fireProtectionLevel(Entity entity) {
        return entity instanceof Player player && Group.FIRE_PROTECTION.isActive(player) ? FIRE_PROTECTION_LEVEL : 0;
    }

    public static int respirationLevel(Entity entity) {
        return entity instanceof Player player && Group.RESPIRATION.isActive(player) ? RESPIRATION_LEVEL : 0;
    }

    static int respirationLevelForSign(ItemStack activeSign) {
        return Group.RESPIRATION.isUnlocked(activeSign) ? RESPIRATION_LEVEL : 0;
    }

    public static float addProjectileDamage(LivingEntity target, DamageSource source, float amount) {
        if (amount <= 0.0F || target.level().isClientSide() || !(source.getEntity() instanceof Player player)) return amount;
        int bonus = switch (DamageRuleRegistry.hitCategory(source, target)) {
            case RANGED -> RANGED_DAMAGE;
            case GUN -> GUN_DAMAGE;
            default -> 0;
        };
        return bonus > 0 && Group.PROJECTILE_DAMAGE.isActive(player) ? amount + bonus : amount;
    }

    public static int effectCardDamageBonus(Player player) {
        return effectCardDamageBonus((LivingEntity) player);
    }

    public static int effectCardDamageBonus(LivingEntity player) {
        return Group.PROJECTILE_DAMAGE.isActive(player) ? EFFECT_CARD_DAMAGE : 0;
    }

    static Component bonusDescription(String path) {
        MutableComponent description = Component.empty();
        if (Group.LOOT.includes(path)) {
            appendDescription(description, "loot", SignTooltip.signed(LOOT_STATS.defensePower()),
                    SignTooltip.signedPercent(STAR_COIN_DROP_POINTS),
                    enchantment("looting", LOOTING_LEVEL));
        }
        if (Group.FIRE_PROTECTION.includes(path)) {
            appendDescription(description, "fire", SignTooltip.signed(FIRE_STATS.attackPower()),
                    SignTooltip.signed(FIRE_STATS.maxHealth()),
                    enchantment("fire_protection", FIRE_PROTECTION_LEVEL));
        }
        if (Group.RESPIRATION.includes(path)) {
            appendDescription(description, "respiration", SignTooltip.signed(RESPIRATION_STATS.attackPower()),
                    SignTooltip.signed(RESPIRATION_STATS.defensePower()),
                    enchantment("respiration", RESPIRATION_LEVEL));
        }
        if (Group.PROJECTILE_DAMAGE.includes(path)) {
            appendDescription(description, "projectile", SignTooltip.signed(RANGED_DAMAGE),
                    SignTooltip.signed(GUN_DAMAGE), SignTooltip.signed(EFFECT_CARD_DAMAGE));
        }
        return description;
    }

    private static void appendDescription(MutableComponent description, String key, Object... args) {
        if (!description.getSiblings().isEmpty()) {
            description.append(" · ");
        }
        description.append(Component.translatable("tooltip.astral_dice.sign_level_six." + key, args));
    }

    private static Component enchantment(String id, int level) {
        return Component.translatable("enchantment.minecraft." + id).append(" ")
                .append(Component.translatable("enchantment.level." + level));
    }

    private enum Group {
        LOOT(Set.of("parunan_sign", "mimi_sign", "lulu_sign", "fanny_sign", "haiqing_sign", "ren_sign",
                "zhao_sign", "teru_sign", "hanna_sign", "kangel_sign", "jill_sign", "al_sign", "claude_sign")),
        FIRE_PROTECTION(Set.of("jasmine_sign", "misaki_sign", "padman_sign", "papara_sign", "bonnie_sign",
                "pandaman_sign", "mamushi_sign", "sherry_sign", "ame_sign", "inkshadow_sign", "dorothy_sign",
                "z3000_sign", "hiro_sign", "luka_sign", "gemini_sign")),
        RESPIRATION(Set.of("fen_sign", "nancy_lu_sign", "nardis_sign", "lingling_sign",
                "souri_sign", "alana_sign", "deepseek_sign")),
        PROJECTILE_DAMAGE(Set.of("komachi_sign", "rin_sign", "moses_sign", "megas_sign", "sykes_sign", "ema_sign", "gpt_sign"));

        private final Set<String> signs;
        private final Predicate<ItemStack> unlocked = this::isUnlocked;

        Group(Set<String> signs) {
            this.signs = signs;
        }

        private boolean includes(String path) {
            return signs.contains(path);
        }

        private boolean isUnlocked(ItemStack stack) {
            return SignLevelUpgrade.level(stack) >= LEVEL
                    && includes(SignLevelUpgrade.astralSignPath(stack));
        }

        private boolean isWornBy(LivingEntity player) {
            return CurioSlotUtil.hasAnyCurioMatching(player, unlocked);
        }

        private boolean isActive(LivingEntity player) {
            return PlayerLikeTargets.supports(player, PlayerLikeTargets.Capability.SIGNS)
                    && CurioSlotUtil.hasDiceEquipped(player) && isWornBy(player);
        }
    }
}
