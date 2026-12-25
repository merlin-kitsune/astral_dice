package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatform;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Fixed level recipes for sign stacks. The platform owns storage and synchronization. */
public final class SignLevelUpgrade {
    public static final int MAX_LEVEL = 6;
    public static final String REWARD_LINE_KEY = "tooltip.astral_dice.sign_level_reward";
    public static final String REWARD_CONTINUATION_KEY = REWARD_LINE_KEY + ".continuation";
    private static final int STAT_UPGRADE_LEVEL = 3;
    private static final int SHOP_REWARD_LEVEL = 6;
    public static final StatBonuses NO_BONUSES = new StatBonuses(0, 0, 0, 0);
    private static final StatBonuses DEFENSE_STATS = new StatBonuses(1, 2, 2, 0);
    private static final StatBonuses MOVEMENT_STATS = new StatBonuses(2, 1, 0, 5);
    private static final StatBonuses ATTACK_STATS = new StatBonuses(2, 1, 2, 0);
    public static final String STAR_COIN = "astral_dice:star_coin";
    private static final String STAR_PLATE = "astral_dice:star_plate";
    private static final String GOLDEN_STAR_PLATE = "astral_dice:golden_star_plate";
    private static final String NETHER_STAR = "minecraft:nether_star";

    private static final List<Cost> COSTS = List.of(
            new Cost(3, 15, STAR_PLATE, 1),
            new Cost(6, 20, STAR_PLATE, 3),
            new Cost(9, 25, STAR_PLATE, 6),
            new Cost(12, 30, GOLDEN_STAR_PLATE, 2),
            new Cost(15, 40, GOLDEN_STAR_PLATE, 5),
            new Cost(18, 50, NETHER_STAR, 1));

    private SignLevelUpgrade() {
    }

    public static boolean isSign(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof BaseSignItem;
    }

    /** Level zero is the fallback for a sign that predates level storage. */
    public static int level(ItemStack stack) {
        if (!isSign(stack)) return -1;
        AstralDicePlatform platform = AstralDicePlatforms.get();
        return platform == null ? -1 : platform.signLevel(stack);
    }

    public static Cost nextCost(int currentLevel) {
        return currentLevel >= 0 && currentLevel < COSTS.size() ? COSTS.get(currentLevel) : null;
    }

    public static ItemStack resultFor(ItemStack input, int currentLevel) {
        ItemStack result = input.copy();
        setUpgradeLevel(result, currentLevel + 1);
        return result;
    }

    /** Update upgrade progress while preserving the bound stack's current counters and other data. */
    public static void applyLevel(ItemStack source, ItemStack result) {
        setUpgradeLevel(source, level(result));
    }

    private static void setUpgradeLevel(ItemStack stack, int level) {
        var platform = AstralDicePlatforms.get();
        platform.setSignLevel(stack, level);
        if (level >= SHOP_REWARD_LEVEL - 1) {
            // Signs that reach LV5 under this reward order have not yet received the one-time refreshes.
            platform.setSignShopRefreshPending(stack, level == SHOP_REWARD_LEVEL - 1);
        }
    }

    public static Reward rewardAt(ItemStack stack, int targetLevel) {
        if (!isSign(stack)) return null;
        if (targetLevel == 2) return Reward.MAX_HEALTH;
        if (targetLevel == SHOP_REWARD_LEVEL) return Reward.CHIP_SHOP_REFRESHES;
        if (targetLevel != 1) return null;

        return levelOneReward(astralSignPath(stack));
    }

    static String astralSignPath(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && "astral_dice".equals(id.getNamespace()) ? id.getPath() : "";
    }

    private static Reward levelOneReward(String path) {
        return switch (path) {
            case "misaki_sign", "padman_sign", "papara_sign", "bonnie_sign", "fen_sign", "nancy_lu_sign",
                 "moses_sign", "teru_sign", "nardis_sign", "mamushi_sign", "sherry_sign", "ame_sign",
                 "lingling_sign", "souri_sign", "inkshadow_sign", "dorothy_sign", "alana_sign", "z3000_sign",
                 "hiro_sign", "claude_sign", "gemini_sign" -> Reward.ATTACK_POWER;
            case "jasmine_sign", "lulu_sign", "komachi_sign", "rin_sign", "pandaman_sign", "ren_sign",
                 "zhao_sign", "megas_sign", "deepseek_sign", "sykes_sign", "luka_sign" -> Reward.DEFENSE_POWER;
            case "parunan_sign", "mimi_sign", "fanny_sign", "haiqing_sign", "hanna_sign", "kangel_sign",
                 "jill_sign", "al_sign", "ema_sign", "gpt_sign" -> Reward.STAR_COIN_REFUND;
            default -> null;
        };
    }

    private static StatBonuses attributeBonuses(String path) {
        return switch (path) {
            case "parunan_sign", "mimi_sign", "lulu_sign", "komachi_sign", "fanny_sign", "rin_sign",
                 "haiqing_sign", "nancy_lu_sign", "pandaman_sign", "ren_sign", "zhao_sign", "teru_sign",
                 "mamushi_sign", "hanna_sign", "kangel_sign", "megas_sign", "lingling_sign", "jill_sign",
                 "souri_sign", "al_sign", "dorothy_sign", "deepseek_sign", "sykes_sign", "ema_sign", "claude_sign", "gpt_sign" -> DEFENSE_STATS;
            case "jasmine_sign", "papara_sign", "ame_sign", "hiro_sign", "luka_sign", "gemini_sign" -> MOVEMENT_STATS;
            case "misaki_sign", "bonnie_sign", "fen_sign", "moses_sign", "padman_sign", "nardis_sign",
                 "sherry_sign", "inkshadow_sign", "alana_sign", "z3000_sign" -> ATTACK_STATS;
            default -> NO_BONUSES;
        };
    }

    /** Total passive attribute bonuses unlocked by the stack's current level. */
    public static StatBonuses passiveBonuses(ItemStack stack) {
        int level = level(stack);
        if (level <= 0) return NO_BONUSES;

        String path = astralSignPath(stack);
        Reward levelOne = levelOneReward(path);
        int attack = levelOne == Reward.ATTACK_POWER ? levelOne.amount : 0;
        int defense = levelOne == Reward.DEFENSE_POWER ? levelOne.amount : 0;
        int health = level >= Reward.MAX_HEALTH.level ? Reward.MAX_HEALTH.amount : 0;
        StatBonuses stats = level >= STAT_UPGRADE_LEVEL ? attributeBonuses(path) : NO_BONUSES;
        StatBonuses combat = level >= SignLevelSixUpgrade.LEVEL
                ? SignLevelSixUpgrade.passiveStats(path) : NO_BONUSES;
        return new StatBonuses(attack + stats.attackPower() + combat.attackPower(),
                defense + stats.defensePower() + combat.defensePower(),
                health + stats.maxHealth() + combat.maxHealth(), stats.movementSpeedPercent());
    }

    public static int coinRefundForUpgrade(ItemStack input) {
        return Reward.STAR_COIN_REFUND.upgradeBonusFrom(input);
    }

    public static int shopRefreshesForUpgrade(ItemStack input) {
        int amount = Reward.CHIP_SHOP_REFRESHES.upgradeBonusFrom(input);
        // A legacy LV5 sign already earned this reward when it reached LV5.
        return amount > 0 && AstralDicePlatforms.get().signShopRefreshPending(input) ? amount : 0;
    }

    /** A completed die upgrade grants this reward once, based on the worn stand. */
    public static int shopRefreshesForDiceUpgrade(Player player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return 0;
        Reward reward = Reward.DICE_UPGRADE_SHOP_REFRESHES;
        return CurioSlotUtil.hasAnyCurioMatching(player, stand -> level(stand) >= reward.level) ? reward.amount : 0;
    }

    public static boolean matchesMaterial(ItemStack stack, String id) {
        return !stack.isEmpty() && id.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public static boolean isMaterial(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return switch (id) {
            case STAR_COIN, STAR_PLATE, GOLDEN_STAR_PLATE, NETHER_STAR, SignPotentialUpgrade.CORE_ID -> true;
            default -> false;
        };
    }

    /** Text before the localized reward that shares a row label with the dice-upgrade bonus. */
    public static String shopRewardPrefix() {
        String rowWithMarker = Component.translatable(REWARD_LINE_KEY, SHOP_REWARD_LEVEL, "\0").getString();
        int rewardStart = rowWithMarker.indexOf('\0');
        return rewardStart < 0 ? "" : rowWithMarker.substring(0, rewardStart);
    }

    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        int level = level(stack);
        if (level < 0) return;
        boolean awakened = SignPotentialUpgrade.isAwakened(stack);
        if (awakened) {
            tooltip.add(Component.translatable("tooltip.astral_dice.sign_potential_awakened")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(Component.translatable("tooltip.astral_dice.sign_level", level)
                    .withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.empty());

        String path = astralSignPath(stack);
        SignSkillUpgrade skillUpgrade = SignSkillUpgrade.forStack(stack);
        boolean shopRewardClaimed = level == SHOP_REWARD_LEVEL - 1 && shopRefreshesForUpgrade(stack) == 0;
        for (int rewardLevel = 1; rewardLevel <= MAX_LEVEL; rewardLevel++) {
            Reward reward = rewardAt(stack, rewardLevel);
            Component description = reward == null ? null : reward.description();
            if (rewardLevel == SignSkillUpgrade.LEVEL && skillUpgrade != null) {
                description = skillUpgrade.description();
            }
            if (rewardLevel == STAT_UPGRADE_LEVEL) {
                StatBonuses stats = attributeBonuses(path);
                if (stats != NO_BONUSES) description = stats.description();
            }
            if (rewardLevel == SignLevelSixUpgrade.LEVEL) {
                Component bonuses = SignLevelSixUpgrade.bonusDescription(path);
                if (!bonuses.getSiblings().isEmpty()) description = bonuses;
            }
            if (description == null) {
                description = Component.translatable("tooltip.astral_dice.sign_level_reward.none");
            }
            boolean alreadyGranted = rewardLevel == SHOP_REWARD_LEVEL && shopRewardClaimed;
            if (alreadyGranted) {
                description = Component.translatable("tooltip.astral_dice.sign_level_reward.chip_shop_refreshes_claimed",
                        Reward.CHIP_SHOP_REFRESHES.amount);
            }
            ChatFormatting color = level >= rewardLevel ? ChatFormatting.AQUA : ChatFormatting.GRAY;
            tooltip.add(Component.translatable(REWARD_LINE_KEY, rewardLevel, description)
                    .withStyle(alreadyGranted ? ChatFormatting.AQUA : color));
            if (rewardLevel == SHOP_REWARD_LEVEL) {
                tooltip.add(Component.translatable(REWARD_CONTINUATION_KEY,
                        Reward.DICE_UPGRADE_SHOP_REFRESHES.description()).withStyle(color));
            }
        }

        Cost next = nextCost(level);
        if (next != null) {
            tooltip.add(Component.empty());
            tooltip.add(next.description().withStyle(ChatFormatting.GRAY));
        }
        appendPotentialTooltip(stack, tooltip, awakened);
    }

    private static void appendPotentialTooltip(ItemStack stack, List<Component> tooltip, boolean awakened) {
        if (!(stack.getItem() instanceof SignPotentialUpgrade.Awakenable potential)) return;
        List<Component> description = potential.potentialDescription(stack);
        boolean eligible = SignPotentialUpgrade.canAwaken(stack);
        if (description.isEmpty() && !eligible) return;

        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.astral_dice.sign_potential_effects")
                .withStyle(awakened ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY));
        for (Component line : description) {
            tooltip.add(Component.empty().append(line).withStyle(ChatFormatting.GRAY));
        }
        if (eligible) {
            tooltip.add(Component.translatable("tooltip.astral_dice.sign_potential_eligible")
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    public record StatBonuses(int attackPower, int defensePower, int maxHealth, int movementSpeedPercent) {
        public StatBonuses add(StatBonuses other) {
            if (other == null || other == NO_BONUSES) return this;
            return new StatBonuses(
                    attackPower + other.attackPower,
                    defensePower + other.defensePower,
                    maxHealth + other.maxHealth,
                    movementSpeedPercent + other.movementSpeedPercent);
        }
        private Component description() {
            if (movementSpeedPercent > 0) {
                return Component.translatable("tooltip.astral_dice.sign_level_reward.stats_movement",
                        SignTooltip.signed(attackPower), SignTooltip.signed(defensePower), SignTooltip.signedPercent(movementSpeedPercent));
            }
            return Component.translatable("tooltip.astral_dice.sign_level_reward.stats_health",
                    SignTooltip.signed(attackPower), SignTooltip.signed(defensePower), SignTooltip.signed(maxHealth));
        }
    }

    public enum Reward {
        ATTACK_POWER(1, 2, "attack_power"),
        DEFENSE_POWER(1, 2, "defense_power"),
        STAR_COIN_REFUND(1, 10, "star_coin_refund"),
        MAX_HEALTH(2, 2, "max_health"),
        CHIP_SHOP_REFRESHES(SHOP_REWARD_LEVEL, 2, "chip_shop_refreshes"),
        DICE_UPGRADE_SHOP_REFRESHES(SHOP_REWARD_LEVEL, 1, "dice_upgrade_shop_refreshes");

        private final int level;
        private final int amount;
        private final String translationKey;

        Reward(int level, int amount, String translationKey) {
            this.level = level;
            this.amount = amount;
            this.translationKey = "tooltip.astral_dice.sign_level_reward." + translationKey;
        }

        public int passiveBonus(ItemStack stack) {
            if (this == STAR_COIN_REFUND || this == CHIP_SHOP_REFRESHES || this == DICE_UPGRADE_SHOP_REFRESHES) return 0;
            return SignLevelUpgrade.level(stack) >= this.level && rewardAt(stack, this.level) == this
                    ? this.amount : 0;
        }

        private int upgradeBonusFrom(ItemStack stack) {
            return SignLevelUpgrade.level(stack) == this.level - 1 && rewardAt(stack, this.level) == this
                    ? this.amount : 0;
        }

        private Component description() {
            return switch (this) {
                case ATTACK_POWER, DEFENSE_POWER, MAX_HEALTH ->
                        Component.translatable(translationKey, SignTooltip.signed(amount));
                default -> Component.translatable(translationKey, amount);
            };
        }
    }

    public record Cost(int experienceLevels, int starCoins, String catalystId, int catalystCount) {
        public boolean matches(ItemStack coins, ItemStack catalyst) {
            return coins.getCount() >= this.starCoins && catalyst.getCount() >= this.catalystCount
                    && matchesMaterial(coins, STAR_COIN) && matchesMaterial(catalyst, this.catalystId);
        }

        public MutableComponent description() {
            Component catalystName = Component.translatable("item." + this.catalystId.replace(':', '.'));
            return Component.translatable("tooltip.astral_dice.sign_upgrade_cost",
                    this.experienceLevels, this.starCoins, catalystName, this.catalystCount);
        }
    }
}
