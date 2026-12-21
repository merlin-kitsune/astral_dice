package com.merlinkitsune.astral_dice.target;

import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.card.CardSettlement;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 「类玩家目标」注册面（2026-11-08 用户裁决：**由附属模组注册的生物，与玩家一样拥有全部功能**）。
 *
 * <p>背景：本仓的目标选择器沿用前置库的 {@link TargetType#PLAYER}，其判定是
 * {@code entity instanceof Player}；附属模组（例：车万女仆的女仆生物）注册的角色既不是
 * {@link Player}，也不应该被当成普通怪物——它需要被「选玩家」的技能选中、被发牌、持有星光。
 *
 * <p>本类提供两件事：
 * <ol>
 *   <li><b>识别</b>：{@link #isPlayerLike(LivingEntity)} —— 原版玩家恒真，其余实体只有在
 *       {@link #register} 过 {@link Handler} 且 {@code matches} 成立时才算。「未注册的生物」因此
 *       不会被选择器放行（用户要求：选择器必须能区分注册生物与非注册生物）。</li>
 *   <li><b>发牌</b>：{@link #giveCard} —— 玩家走既有唯一漏斗
 *       {@link VitaminPillChipItem#giveCard(Player, Player, ItemStack)}；注册生物走它自己的
 *       {@link Handler#giveCard}（附属模组自己知道卡牌该怎么进它的物品栏）。</li>
 * </ol>
 *
 * <p>⚠️ 注册生物**不**获得星币账户（{@code StarEngineEconomy} 是前置库的玩家账户）——
 * 星光、卡牌、冷却这类 attachment 都可以挂在任意 {@link LivingEntity} 上，星币不行。
 */
public final class PlayerLikeTargets {

    private static final Logger LOGGER = LoggerFactory.getLogger(PlayerLikeTargets.class);

    /** 类玩家生物的发牌实现（附属模组注册）。 */
    public interface Handler {
        /** 这个实体是否归本 handler 管（应尽量窄，避免抢走别人的目标）。 */
        boolean matches(LivingEntity entity);

        default boolean ownsStack(LivingEntity actor, ItemStack stack) {
            if (actor == null || stack == null || stack.isEmpty()) return false;
            for (ItemStack candidate : inventory(actor)) if (candidate == stack) return true;
            return false;
        }

        default Iterable<ItemStack> inventory(LivingEntity actor) {
            return java.util.List.of(actor.getMainHandItem(), actor.getOffhandItem());
        }

        default void inventoryChanged(LivingEntity actor) {}

        default int freeSlots(LivingEntity actor) {
            return 0;
        }

        /**
         * 把一张卡交给该实体。
         *
         * @return 是否成功接收（{@code false} 记为主手满/无法接收，调用方据此决定是否掉地）
         */
        boolean giveCard(ServerPlayer giver, LivingEntity receiver, ItemStack card);

        /**
         * 把一件非卡牌物品（筹码 / 奖励）交给该实体。
         *
         * @return 是否已成功交付；{@code false} 时调用方负责掉地
         */
        default boolean giveItem(LivingEntity receiver, ItemStack stack) {
            return false;
        }

        /** 是否允许装备本模组立牌（需要 curios 的 {@code stand} 槽，见 G1 数据文件）。 */
        default boolean supportsSigns() {
            return false;
        }

        default boolean supportsSigns(LivingEntity actor) {
            return supportsSigns();
        }

        /** 是否允许装备本模组筹码（需要 curios 的 {@code chip} 槽）。 */
        default boolean supportsChips() {
            return false;
        }

        default boolean supportsChips(LivingEntity actor) {
            return supportsChips();
        }

        /** 是否允许使用本模组筹码商店（需要钱包与商店状态）。 */
        default boolean supportsShop() {
            return false;
        }
    }

    /** 能力位（{@link #supports} 的入参）。 */
    public enum Capability {
        SIGNS,
        CHIPS,
        SHOP
    }

    /** 注册表：id → handler（保持注册顺序，先注册先匹配）。 */
    private static volatile Map<ResourceLocation, Handler> handlers = Map.of();

    private PlayerLikeTargets() {
    }

    /** 注册一个类玩家生物族；重复 id 覆盖旧 handler（便于附属模组热改）。 */
    public static synchronized void register(ResourceLocation id, Handler handler) {
        if (id == null || handler == null) return;
        var next = new LinkedHashMap<>(handlers);
        next.put(id, handler);
        handlers = java.util.Collections.unmodifiableMap(next);
        LOGGER.info("AP_PLAYER_LIKE: registered id={}", id);
    }

    /** 是否是「类玩家」目标：原版玩家恒真，其余看注册的 handler。 */
    public static boolean isPlayerLike(LivingEntity entity) {
        if (entity == null) return false;
        if (entity instanceof Player) return true;
        for (Handler handler : handlers.values()) {
            if (handler.matches(entity)) return true;
        }
        return false;
    }

    public static boolean ownsStack(LivingEntity actor, ItemStack stack) {
        if (actor == null || stack == null || stack.isEmpty()) return false;
        for (Handler handler : handlers.values()) {
            if (handler.matches(actor)) return handler.ownsStack(actor, stack);
        }
        return false;
    }

    public static int freeSlots(LivingEntity actor) {
        if (actor == null) return 0;
        Handler handler = find(actor);
        return handler == null ? 0 : Math.max(0, handler.freeSlots(actor));
    }

    /**
     * 目标选择器的统一放行判据：前置库原判据 **或** 「会话要的是玩家 + 目标是类玩家生物」。
     *
     * <p>服务端确认（{@code TargetSelectionManager#confirm}）与客户端两处 UX 过滤
     * （准星射线 / 半径高亮）必须同源，否则会出现「客户端能选、服务端拒绝」。
     */
    public static boolean matchesSelection(TargetType type, Player selector, LivingEntity target) {
        if (type != TargetType.PLAYER || target == null || target == selector) return false;
        return isPlayerLike(target);
    }

    /**
     * 给类玩家目标发一张卡（玩家走唯一漏斗；注册生物走 handler）。
     *
     * @return 是否成功交出
     */
    public static boolean giveCard(ServerPlayer giver, LivingEntity receiver, ItemStack card) {
        return giveCardFrom(giver, receiver, card);
    }

    /** Keep the real giver for passives. The public inventory callback accepts only a server player or null. */
    public static boolean giveCardFrom(LivingEntity giver, LivingEntity receiver, ItemStack card) {
        if (receiver == null || receiver.level().isClientSide() || card == null || card.isEmpty()) return false;
        if (receiver instanceof Player player) {
            CardSettlement.give(giver, player, card, false);
            return true;
        }
        Handler handler = find(receiver);
        if (handler == null) return false;
        ItemStack delivered = card.copy();
        if (!handler.giveCard(giver instanceof ServerPlayer player ? player : null, receiver, card)) return false;
        CardSettlement.after("actor delivery", () -> CardSettlement.receivedByActor(giver, receiver, delivered));
        return true;
    }

    /** 找出匹配该实体的 handler（玩家返回 {@code null}：玩家能力恒真，不走注册表）。 */
    public static Handler find(LivingEntity entity) {
        if (entity == null || entity instanceof Player) return null;
        for (Handler handler : handlers.values()) {
            if (handler.matches(entity)) return handler;
        }
        return null;
    }

    /** 能力查询：玩家恒真；注册生物看 handler 的能力位；未注册实体恒假。 */
    public static boolean supports(LivingEntity entity, Capability capability) {
        if (entity == null) return false;
        if (entity instanceof Player) return true;
        Handler handler = find(entity);
        if (handler == null) return false;
        return switch (capability) {
            case SIGNS -> handler.supportsSigns(entity);
            case CHIPS -> handler.supportsChips(entity);
            case SHOP -> handler.supportsShop();
        };
    }

    /**
     * 交付一件物品给目标：玩家走中央漏斗（星币入钱包 → 进包 → 掉地），注册生物走 handler。
     *
     * <p>两类接收方同口径：返回值只表示「是否已交付」，玩家分支恒 {@code true}
     * （进包失败由 {@code ResourceConversion.giveItem} 就地掉地，不会丢失）。客户端不发放，返回 {@code false}。
     */
    public static boolean giveItem(LivingEntity receiver, ItemStack stack) {
        if (receiver == null || receiver.level().isClientSide() || stack == null || stack.isEmpty()) return false;
        if (receiver instanceof Player player) {
            ResourceConversion.giveItem(player, stack);
            return true;
        }
        Handler handler = find(receiver);
        return handler != null && handler.giveItem(receiver, stack);
    }
}
