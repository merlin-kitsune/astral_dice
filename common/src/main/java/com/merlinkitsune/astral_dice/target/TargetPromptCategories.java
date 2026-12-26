package com.merlinkitsune.astral_dice.target;

import com.merlinkitsune.astral_dice.item.sign.ClaudeSignItem;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 目标选择器 ActionBar 的「目标类别」词表。
 *
 * <p>选择中的提示只显示「选择的目标准类」，**不再拼接技能 / 效果牌名字**。
 * 附属可注册的单一类别有六种：{@link #HOSTILE}（敌对）、{@link #FRIENDLY}（友方）、
 * {@link #NEUTRAL}（中立）、{@link #ANY}（任意）、{@link #PLAYER}（玩家）、
 * {@link #MAID}（女仆）。
 *
 * <p>默认类别按会话 {@link TargetType} 推导，复合目标使用对应的本地化短语。
 * 附属模组可对**自己的动作 id** 覆写类别 —— 例：TLMDice 的女仆选择动作注册
 * {@link #MAID}。覆写只影响文案，不改变过滤语义。
 */
public final class TargetPromptCategories {

    private static final Logger LOGGER = LoggerFactory.getLogger(TargetPromptCategories.class);

    public static final String HOSTILE = "hostile";
    public static final String FRIENDLY = "friendly";
    public static final String NEUTRAL = "neutral";
    public static final String ANY = "any";
    public static final String PLAYER = "player";
    public static final String MAID = "maid";

    /** 为附属保留原有六种可注册的类别。 */
    private static final Set<String> ALLOWED =
            Set.of(HOSTILE, FRIENDLY, NEUTRAL, ANY, PLAYER, MAID);

    /** actionId → 类别（附属模组覆写；同一 id 后注册者覆盖先注册者）。 */
    private static final Map<String, String> BY_ACTION = new ConcurrentHashMap<>();

    private TargetPromptCategories() {
    }

    /**
     * 为某个动作 id 覆写提示类别（附属模组在客户端初始化时调用）。
     *
     * @param actionId {@code TargetSelectionRegistry} 里的动作 id
     * @param category 六种词之一；非法值记录 {@code AP_TARGET_CATEGORY_REJECT} 并忽略
     */
    public static void registerActionCategory(String actionId, String category) {
        if (actionId == null || actionId.isBlank() || category == null || !ALLOWED.contains(category)) {
            LOGGER.warn("AP_TARGET_CATEGORY_REJECT action={} category={}", actionId, category);
            return;
        }
        BY_ACTION.put(actionId, category);
        LOGGER.info("AP_TARGET_CATEGORY: action={} category={}", actionId, category);
    }

    /** 本次会话的提示类别：动作覆写优先，否则按 TargetType 推导。 */
    public static String categoryFor(String actionId, TargetType type) {
        String override = actionId == null ? null : BY_ACTION.get(actionId);
        if (override != null) {
            return override;
        }
        // Claude accepts allies or enemies through a narrower action filter on LIVING.
        if (ClaudeSignItem.ACTION_ID.equals(actionId)) return "ally_or_enemy";
        if (type == null) return ANY;
        return switch (type) {
            case PLAYER -> PLAYER;
            case PLAYER_OR_REGISTERED -> "player_or_registered";
            case ENEMY -> "hostile_or_neutral";
            case ENEMY_OR_RIVAL -> "enemy_or_rival";
            case CREATURE -> "creature";
            case CREATURE_OR_RIVAL -> "creature_or_rival";
            case NON_HOSTILE -> FRIENDLY;
            case LIVING -> ANY;
        };
    }

    public static Component name(String actionId, TargetType type) {
        return Component.translatable("msg.astral_dice.target_select.category." + categoryFor(actionId, type));
    }

    /** A null cancel key denotes a held card. A custom LIVING filter may still reject a target. */
    public static MutableComponent rejected(String actionId, TargetType type, Component cancelKey) {
        String category = categoryFor(actionId, type);
        if (ANY.equals(category)) {
            return cancelKey == null
                    ? Component.translatable("msg.astral_dice.target_select.prompt.hold.invalid")
                    : Component.translatable("msg.astral_dice.target_select.prompt.invalid", cancelKey);
        }
        Component label = Component.translatable("msg.astral_dice.target_select.category." + category);
        return cancelKey == null
                ? Component.translatable("msg.astral_dice.target_select.prompt.hold.rejected", label)
                : Component.translatable("msg.astral_dice.target_select.prompt.rejected", label, cancelKey);
    }
}
