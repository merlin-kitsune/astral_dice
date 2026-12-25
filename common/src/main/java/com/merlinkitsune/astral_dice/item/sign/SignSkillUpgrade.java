package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A stand's level-five skill reward. Durations are in ticks and chances are in percentage points. */
public enum SignSkillUpgrade {
    PARUNAN_DISCOUNT("parunan_sign", 15),
    JASMINE_ACTIVE_ATTACK("jasmine_sign", 3),
    JASMINE_FULL_STACK_DEFENSE("jasmine_sign", 3),
    MISAKI_ACTIVE_ATTACK("misaki_sign", 5),
    MISAKI_MEITO_COST("misaki_sign", 1),
    MIMI_RETURN_COUNT("mimi_sign", 40),
    LULU_HEAL_AMPLIFIER("lulu_sign", 1),
    KOMACHI_EXTRA_PLAYS("komachi_sign", 1),
    PADMAN_SPEED_PERCENT("padman_sign", 5),
    FANNY_TEAM_EVENT_COINS("fanny_sign", 3),
    RIN_PAGE_RANGE("rin_sign", 24),
    HAIQING_MARK_COINS("haiqing_sign", 5),
    PAPARA_POWER("papara_sign", 4),
    BONNIE_MARK_DAMAGE("bonnie_sign", 4),
    FEN_ACTIVE_ATTACK("fen_sign", 4),
    NANCY_PASSIVE_RANGE("nancy_lu_sign", 4),
    NANCY_HIDDEN_TICKS("nancy_lu_sign", 800),
    MOSES_DODGE_CHANCE("moses_sign", 10),
    MOSES_WEAKNESS_STACK_CAP("moses_sign", 5),
    PANDAMAN_TAUNT_RANGE("pandaman_sign", 20),
    REN_SHIELD_WAIT_TICKS("ren_sign", 4_800),
    ZHAO_TARGET_RANGE("zhao_sign", 24),
    ZHAO_CAST_FU_CARDS("zhao_sign", 2),
    TERU_TARGET_RANGE("teru_sign", 24),
    TERU_CAST_LAYERS("teru_sign", 4),
    NARDIS_TEMPORARY_CARDS("nardis_sign", 4),
    MAMUSHI_MORTAL_RANGE("mamushi_sign", 18),
    SHERRY_REASONING_CAP("sherry_sign", 5),
    SHERRY_THROW_DAMAGE("sherry_sign", 4),
    HANNA_FLOAT_TICKS("hanna_sign", 800),
    EMA_CARD_HEALING("ema_sign", 2),
    CLAUDE_BAN_TICKS("claude_sign", 900),
    HIRO_REVIVAL_STEALTH_TICKS("hiro_sign", 100),
    LUKA_MIN_SECONDS("luka_sign", 12),
    LUKA_DAMAGE_BONUS("luka_sign", 2),
    KANGEL_FAN_REDUCTION("kangel_sign", 2),
    AME_BASE_DEFENSE("ame_sign", 5),
    MEGAS_PRECISION_CARDS("megas_sign", 4),
    LINGLING_REPULSION_PLAYS("lingling_sign", 1),
    JILL_SPEED_TICKS("jill_sign", 1_800),
    SOURI_COUNTER_DAMAGE("souri_sign", 2),
    AL_GIFT_STARLIGHT("al_sign", 2),
    INKSHADOW_INVISIBILITY("inkshadow_sign", 1),
    DOROTHY_PASS_HEAL("dorothy_sign", 4),
    ALANA_ACTIVE_TICKS("alana_sign", 30 * 20),
    DEEPSEEK_ADVANCE("deepseek_sign", 6),
    DEEPSEEK_BONUS("deepseek_sign", 6),
    CLAUDE_PERMIT_PLAYS("claude_sign", 1),
    GPT_MAX_SCALES("gpt_sign", 4),
    GPT_BREATH_RADIUS("gpt_sign", 6),
    GEMINI_BRIGHT_SHADOW("gemini_sign", 1),
    SYKES_TENTACLE_TICKS("sykes_sign", 100),
    SYKES_AGGRO_RADIUS("sykes_sign", 12),
    Z3000_DRAG_DAMAGE("z3000_sign", 6),
    MISAKI_ACTIVE_DAMAGE("misaki_sign", 5);

    public static final int LEVEL = 5;
    private static final Map<String, SignSkillUpgrade> REWARDS;
    private static final Pattern COLORED_SPAN = Pattern.compile("§([9eac])([^§]*)(?:§7|$)");

    static {
        Map<String, SignSkillUpgrade> rewards = new HashMap<>();
        for (SignSkillUpgrade upgrade : values()) rewards.putIfAbsent(upgrade.signPath, upgrade);
        REWARDS = Map.copyOf(rewards);
    }

    private final String signPath;
    private final int improvedValue;
    private final Predicate<ItemStack> matchingSign = this::matches;

    SignSkillUpgrade(String signPath, int improvedValue) {
        this.signPath = signPath;
        this.improvedValue = improvedValue;
    }

    public static SignSkillUpgrade forStack(ItemStack stack) {
        if (!SignLevelUpgrade.isSign(stack)) return null;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && "astral_dice".equals(id.getNamespace()) ? REWARDS.get(id.getPath()) : null;
    }

    private boolean matches(ItemStack stack) {
        SignSkillUpgrade reward = forStack(stack);
        return reward != null && reward.signPath.equals(signPath);
    }

    public int upgradedValue() {
        return improvedValue;
    }

    public int value(ItemStack stack, int baseValue) {
        return SignLevelUpgrade.level(stack) >= LEVEL && matches(stack) ? improvedValue : baseValue;
    }

    public int value(Player player, int baseValue) {
        var platform = AstralDicePlatforms.get();
        if (platform == null || player == null) return baseValue;
        ItemStack sign = platform.findActiveSign(player, matchingSign);
        return SignLevelUpgrade.level(sign) >= LEVEL ? improvedValue : baseValue;
    }

    public int value(LivingEntity holder, int baseValue) {
        var platform = AstralDicePlatforms.get();
        if (platform == null || holder == null) return baseValue;
        ItemStack sign = platform.findActiveSign(holder, matchingSign);
        return SignLevelUpgrade.level(sign) >= LEVEL ? improvedValue : baseValue;
    }

    Component description() {
        String key = "tooltip.astral_dice.sign_level_three." + signPath;
        String text = Language.getInstance().getOrDefault(key);
        var spans = COLORED_SPAN.matcher(text);
        if (!spans.find()) return Component.translatable(key);

        // Keep ordinary text inheriting the unlocked or locked upgrade row color.
        var description = Component.empty();
        int start = 0;
        do {
            description.append(text.substring(start, spans.start()).replace("%%", "%"));
            ChatFormatting color = switch (spans.group(1)) {
                case "9" -> ChatFormatting.BLUE;
                case "a" -> ChatFormatting.GREEN;
                case "c" -> ChatFormatting.RED;
                default -> ChatFormatting.YELLOW;
            };
            description.append(Component.literal(spans.group(2).replace("%%", "%")).withStyle(color));
            start = spans.end();
        } while (spans.find());
        return description.append(text.substring(start).replace("%%", "%"));
    }
}
