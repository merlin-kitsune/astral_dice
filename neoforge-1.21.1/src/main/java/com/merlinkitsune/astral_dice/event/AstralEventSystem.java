package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.LivingPageItem;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Optional;
import com.merlinkitsune.astral_dice.network.ActionBarPayload;

import com.merlinkitsune.starengine.event.EventTargetCollector;
import com.merlinkitsune.starengine.combat.PartyRelations;
/**
 * 事件系统:事件触发后的统一附加效果。
 * 事件本体由各立牌自行实现(大侦探主动的随机事件、秘密侦探击杀「隐匿调查」目标触发的调查阶段);
 * 本类只负责在事件触发后应用立牌增益(大侦探 +3 星币)与调查员立牌被动(活体书页)。
 */
public final class AstralEventSystem {
    private AstralEventSystem() {
    }

    /** 事件效果的作用半径(格)。2026-10-03 用户裁决:取代旧口径的「32 格 + 仅队友」。 */
    public static final double EVENT_TARGET_RADIUS = 64.0D;

    /**
     * 附加效果层入口(2026-10-10 事件体系重写):由 {@link AstralEventDispatcher} 在算好作用域后调用,
     * 避免重复计算目标集合。语义与 {@link #onEventTriggered} 完全一致 ——
     * 立牌增益({@code applySignBuffs})+ 调查员立牌被动({@code applyRinSignPassive})。
     */
    public static void applyEventBonus(Player triggerer, String eventId, java.util.List<Player> targets) {
        if (triggerer.level().isClientSide()) return;
        applySignBuffs(targets);
        applyRinSignPassive(triggerer, eventId, targets);
    }

    // 事件触发后的统一附加效果:立牌被动(如大侦探 +3 星币)与调查员立牌联动

    /** 每次已接收的调查击杀都单独结算，包括同一 tick 的连续击杀。 */
    static void applyInvestigationKillBonus(java.util.List<Player> targets) {
        applySignBuffs(targets);
        for (Player player : targets) {
            if (holdsSign(player, ModItems.RIN_SIGN.get())) {
                giveItem(player, LivingPageItem.createFor(player));
            }
        }
    }

    public static void onEventTriggered(Player triggerer, String eventId) {
        if (triggerer.level().isClientSide()) return;
        // 兼容入口(2026-10-10 事件体系重写):非注册表事件且非已知遗留 id ⇒ 记一条警告(不改变既有行为)。
        // ⚠️ 兼容入口的 id 是外部裸字符串:必须 tryParse 安全解析(非法字符返回 null),
        //    否则 ResourceLocation 构造会抛 ResourceLocationException(审计 2026-10-10 P3)。
        net.minecraft.resources.ResourceLocation parsed = net.minecraft.resources.ResourceLocation.tryParse(
                com.merlinkitsune.astral_dice.event.AstralEventIds.NAMESPACE + ":" + eventId);
        if ((parsed == null || AstralEventRegistry.get(parsed).isEmpty())
                && !com.merlinkitsune.astral_dice.event.AstralEventDispatcher.isLegacy(eventId)) {
            org.slf4j.LoggerFactory.getLogger(AstralEventSystem.class).warn("AP_EVENT_UNKNOWN: {}:src=legacy", eventId);
        }
        // 2026-10-03 用户裁决:事件效果按「队伍 + 64 格」广播(口径见 PartyRelations#collectEventTargets)——
        //   触发者有队伍 = 全队 ∪ 64 格内非队友;无队伍 = 全部无队伍玩家 ∪ 64 格内所有玩家。
        java.util.List<Player> targets = PartyRelations.collectEventTargets(triggerer, EVENT_TARGET_RADIUS);
        applySignBuffs(targets);
        applyRinSignPassive(triggerer, eventId, targets);
    }

    // 调查阶段事件触发时的附加效果(该事件属于事件系统):大侦探立牌 +3 星币、调查员立牌被动
    public static void triggerInvestigationEvent(Player triggerer) {
        onEventTriggered(triggerer, "investigation");
    }

    // 立牌增益挂钩:事件影响范围内,持有所需立牌的玩家各获得对应增益。
    private static void applySignBuffs(java.util.List<Player> targets) {
        // 大侦探立牌:受事件影响且持有该立牌者各获得 3 星币(2026-10-03 起按事件目标集合发放)
        for (Player player : targets) {
            if (holdsSign(player, ModItems.FANNY_SIGN.get())) {
                giveStarCoins(player, 3);
            }
        }
    }

    // 调查员立牌被动:自身触发事件(击杀"隐匿调查"目标),或**受事件影响**
    // (目标集合由 PartyRelations#collectEventTargets 给出:有队伍 = 全队 ∪ 64 格内非队友;
    //  无队伍 = 全部无队伍玩家 ∪ 64 格内所有玩家)后,佩戴调查员立牌的玩家各获得一张"活体书页"。
    // 半径 = EVENT_TARGET_RADIUS(64 格);兼容入口:未指定事件 ID 时按默认签名去重(供外部直接调用)。
    public static void applyRinSignPassive(Player triggerer) {
        applyRinSignPassive(triggerer, "sign_effect");
    }

    /**
     * 带事件 ID 的被动触发。
     *
     * <p>去重规则:同一玩家(触发者)发出的同一事件 ID,在 2 tick 窗口内被重复分发时
     * (如多立牌槽导致 onKill 多次调用),每个佩戴调查员立牌的玩家只获得一次"活体书页",
     * 避免"1 次事件导致重复给牌"。不同事件 ID / 不同触发者 / 超过窗口的真实重复不受影响。
     */
    public static void applyRinSignPassive(Player triggerer, String eventId) {
        applyRinSignPassive(triggerer, eventId,
                PartyRelations.collectEventTargets(triggerer, EVENT_TARGET_RADIUS));
    }

    /**
     * 带「已算好的目标集合」的被动触发(由 {@link #onEventTriggered} 传入,避免重复计算)。
     *
     * <p>目标集合口径见 {@link PartyRelations#collectEventTargets} —— 2026-10-03 用户裁决:
     * 有队伍 = 全队 ∪ 64 格内非队友;无队伍 = 全部无队伍玩家 ∪ 64 格内所有玩家
     * (旧口径为「自身 ∪ 32 格 ∪ 队内,无队伍时全服」)。
     *
     * <p>去重规则不变:同一玩家(触发者)发出的同一事件 ID,在 2 tick 窗口内被重复分发时
     * (如多立牌槽导致 onKill 多次调用),每个佩戴调查员立牌的玩家只获得一次"活体书页"。
     */
    public static void applyRinSignPassive(Player triggerer, String eventId, java.util.List<Player> targets) {
        if (!(triggerer.level() instanceof ServerLevel)) return;
        long now = triggerer.level().getGameTime();
        String signature = triggerer.getUUID() + "|" + eventId;
        for (Player sp : targets) {
            if (!holdsSign(sp, ModItems.RIN_SIGN.get())) continue;
            // 同一事件 2 tick 窗口内已给过 → 跳过(防多槽重复分发)
            if (signature.equals(com.merlinkitsune.astral_dice.component.ModAttachments.getRinGiftSignature(sp))
                    && now - com.merlinkitsune.astral_dice.component.ModAttachments.getRinGiftTick(sp) <= 2) {
                continue;
            }
            com.merlinkitsune.astral_dice.component.ModAttachments.setRinGiftSignature(sp, signature);
            com.merlinkitsune.astral_dice.component.ModAttachments.setRinGiftTick(sp, now);
            // 活体书页为专属牌,绑定获得者 —— 走唯一入口(见 LivingPageItem#createFor 的 javadoc)
            giveItem(sp, LivingPageItem.createFor(sp));
        }
    }

    private static boolean holdsSign(Player player, net.minecraft.world.item.Item signItem) {
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(signItem)).isPresent();
    }

    private static void giveStarCoins(Player player, int count) {
        giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), count));
    }

    /**
     * 发物品：卡牌走专属入口（{@code VitaminPillChipItem.giveCard}），其余物品（星币/星币袋/活体书页）一律走
     * 全模组中央漏斗 {@link ResourceConversion#giveItem} —— 钱包开启且「获得即入钱包」打开时，
     * 星币/星币袋在漏斗内被折算进钱包（不进物品栏）并立刻推一次余额。
     *
     * <p>⚠️ 2026-10-11 修复「天降之物没进钱包」：此前本方法直接 {@code getInventory().add(item)}，
     * 绕开了钱包漏斗 ⇒ 持大侦探立牌的玩家在每次事件触发后都会在物品栏多出 3 枚星币**物品**。
     */
    private static void giveItem(Player player, ItemStack item) {
        if (ModItems.isCardItem(item)) {
            VitaminPillChipItem.giveCard(player, item);
        } else {
            ResourceConversion.giveItem(player, item);
        }
    }
}
