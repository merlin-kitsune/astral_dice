package com.merlinkitsune.astral_dice.platform;

import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import java.util.List;
import com.merlinkitsune.starengine.api.astral.combat.AttackPowerModifier;
import com.merlinkitsune.starengine.api.astral.combat.DefensePowerModifier;
import com.merlinkitsune.starengine.api.astral.combat.DiceCombatFactor;
import com.merlinkitsune.starengine.api.astral.combat.ExtraDamageModifier;
import com.merlinkitsune.starengine.api.astral.combat.SpellDamageModifier;
import com.merlinkitsune.starengine.api.astral.combat.VictimDamageModifier;
import com.merlinkitsune.starengine.api.astral.playerlike.PlayerLikeHandler;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;

import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Astral Dice 的平台抽象:主项目 {@code common} 源码根里唯一允许出现的"平台身份"概念。
 *
 * <p>每个子项目(加载器线)在 {@code AstralDiceMod} 入口的初始化早期注册一份实现,
 * 之后 {@code common} 里的代码只通过 {@link AstralDicePlatforms} 取平台身份,
 * 加载器专属类型留在对应的平台子项目中。
 *
 */
public interface AstralDicePlatform {

    /** 平台标识为 {@code neoforge} 或 {@code forge}。 */
    String id();

    /**
     * 注册一个类玩家生物处理器。
     *
     * <p>标识符按 {@code namespace} / {@code path} 两段传入,由各线自行构造
     * {@code ResourceLocation} 或 {@code Identifier} —— 这两者在 26.1.2 线已分家,
     * {@code common} 不能出现其中任何一个类型。
     */
    void registerPlayerLike(String namespace, String path, PlayerLikeHandler handler);

    /**
     * 激活一件立牌。
     *
     * <p>两条 NeoForge 线使用实例方法 {@code BaseSignItem#activateFor(LivingEntity)}。
     * forge-1.20.1 是静态方法且会自行从 curios {@code stand} 槽解析已装备的立牌,
     * 故该线只把 {@code stack} 用于类型判定。
     */
    boolean activateSign(ItemStack stack, LivingEntity holder);

    /** A negative result means sign level storage is unavailable on this platform. */
    int signLevel(ItemStack stack);

    void setSignLevel(ItemStack stack, int level);

    boolean signShopRefreshPending(ItemStack stack);

    void setSignShopRefreshPending(ItemStack stack, boolean pending);

    boolean signAwakened(ItemStack stack);

    void markSignAwakened(ItemStack stack);

    List<String> unlockedSignPotentials(Player player);

    void setUnlockedSignPotentials(Player player, List<String> signs);

    /** Finds the equipped stand that supplies a skill while the player has a die equipped. */
    ItemStack findActiveSign(Player player, Predicate<ItemStack> matches);

    /** Finds the equipped stand that supplies a skill for a player or sign-capable registered actor. */
    default ItemStack findActiveSign(LivingEntity holder, Predicate<ItemStack> matches) {
        return holder instanceof Player player ? findActiveSign(player, matches) : ItemStack.EMPTY;
    }

    /** Passive-skill attribute bonuses displayed in the top summary bar of a sign tooltip. */
    default SignLevelUpgrade.StatBonuses signPassiveSkillBonuses(ItemStack stack, Player player, boolean equipped) {
        return SignLevelUpgrade.NO_BONUSES;
    }

    /** 实体身上是否有"骰子祝福"效果。 */
    boolean hasDiceBlessing(LivingEntity entity);

    AppliedStone prepareCardForEquipment(LivingEntity owner, AppliedStone card);

    /** Whether the entity type is enrolled through the dice combatant data tag. */
    boolean isTaggedDiceCombatant(LivingEntity entity);

    // ------------------------------------------------------------- B2 战斗注册口

    /** 骰战攻击力修饰器。各线实现负责转调 {@code CombatApiAdapters}（内部上下文类型各线各一份）。 */
    void registerAttackModifier(AttackPowerModifier modifier);

    /** 骰战防御力修饰器（仅战斗防御牌口径）。各线实现负责转调 {@code CombatApiAdapters}（内部上下文类型各线各一份）。 */
    void registerDefenseModifier(DefensePowerModifier modifier);

    /** 命中后额外加伤修饰器。各线实现负责转调 {@code CombatApiAdapters}（内部上下文类型各线各一份）。 */
    void registerExtraDamageModifier(ExtraDamageModifier modifier);

    /** 受击侧伤害倍率修饰器。各线实现负责转调 {@code CombatApiAdapters}（内部上下文类型各线各一份）。 */
    void registerVictimDamageModifier(VictimDamageModifier modifier);

    /** 骰战最终伤害因子。各线实现负责转调 {@code CombatApiAdapters}（内部上下文类型各线各一份）。 */
    void registerDiceCombatFactor(DiceCombatFactor modifier);

    /** 法伤加成修饰器。各线实现负责转调 {@code CombatApiAdapters}（内部上下文类型各线各一份）。 */
    void registerSpellDamageModifier(SpellDamageModifier modifier);

    // ------------------------------------------------------------- B3 效果 / 星界事件

    /** 读本模组效果的层数（amplifier + 1）；没有该效果返回 0。{@code effectId} 为完整 id 字符串。 */
    int astralEffectLevel(LivingEntity entity, String effectId);

    /** 读本模组效果的剩余时长（tick）；没有该效果返回 0。 */
    int astralEffectRemainingTicks(LivingEntity entity, String effectId);

    /** 施加本模组效果；id 不识别或 {@code durationTicks <= 0} 时返回 false。 */
    boolean applyAstralEffect(LivingEntity entity, String effectId, int durationTicks, int amplifier);

    /** 当前登记的全部本模组效果 id（完整字符串）。 */
    Set<String> astralEffectIds();

    /** 按 id 查一条星界事件；未登记返回 {@code null}。 */
    AstralEvent findAstralEvent(String eventId);

    /**
     * 按 id 触发一条星界事件；{@code tierOwner} 可空（空走不带归因方的那条重载）。
     *
     * <p>返回是否真的触发；源不合法 / 事件未登记 / 触发器不在该事件的允许集合内都会返回 false。
     */
    boolean triggerAstralEvent(Player triggerer, Player tierOwner, String eventId, AstralEventTrigger source);

    // ------------------------------------------------------------- B4 经济识别 / 发放 / 配置只读

    /**
     * 星币面额：1 星币 = 1、1 星币袋 = 9，其它物品返回 0。
     */
    long starCoinValue(ItemStack stack);

    /**
     * 把玩家物品栏（36 格）与副手的全部星币/星币袋折算进钱包，并移除对应物品。
     *
     * <p>仅服务端有效；返回实际入账的面额合计，0 表示没有可存入货币或钱包不可用。
     */
    long depositCarriedStarCoins(Player player);

    /**
     * 用本模组的中央发放漏斗给玩家发一件物品：星币先进钱包（开关启用时），否则进物品栏，满则掉地。
     *
     * <p>仅服务端有效；返回是否已交给漏斗处理（false = 客户端 / 参数无效）。
     */
    boolean giveItemToPlayer(Player player, ItemStack stack);

    /** 将已完成的立牌升级奖励加入玩家的筹码商店刷新次数。仅服务端生效。 */
    void grantSignUpgradeShopRefreshes(Player player, int count);

    /** 星币钱包功能是否启用（读 COMMON 配置）。 */
    boolean walletFeatureEnabled();

    /** 「获得星币时直接存入钱包」是否生效（钱包关闭时恒 false）。 */
    boolean autoDepositOnObtain();

    /** actionbar 消息显示总时长（tick）。 */
    int actionBarDurationTicks();

    /** actionbar 消息淡出时长（tick）。 */
    int actionBarFadeTicks();

    // ------------------------------------------------------------- B5 客户端面 / 界面入口

    /**
     * 为玩家打开卡牌栏（服务端）。
     *
     * <p>未佩戴骰子时由实现方向玩家推送 actionbar 提示且不打开界面。
     * 返回是否真的打开了界面。
     */
    boolean openCardInventory(ServerPlayer player);

    /** 对当前目标生效的固定伤害加成。 */
    float outgoingFlatDamage(LivingEntity attacker, LivingEntity target);

    /** Maps Astral rarity tier index (1=rare, 2=epic, 3=legendary, 4=pinnacle, 5=bizarre) to MC Rarity. */
    net.minecraft.world.item.Rarity astralRarity(int tier);

    /** Reduces a player's active sign cooldown by a fraction of its max cooldown. */
    boolean reducePlayerSignCooldown(Player player, double fraction);

    /** Captures an owner's non-base combat bonuses for single-direction mirroring. */
    com.merlinkitsune.starengine.api.astral.combat.OwnerCombatSnapshot combatBonusSnapshot(Player owner);

    /** True while evaluating {@link #combatBonusSnapshot(Player)} on the current thread. */
    boolean isCombatSnapshotActive();

    /** Sets or clears a transient flat attack power bonus modifier on {@code entity}. */
    void setTransientAttackBonus(LivingEntity entity, String key, int points);

    /** Sets or clears a transient flat defense power bonus modifier on {@code entity}. */
    void setTransientDefenseBonus(LivingEntity entity, String key, int points);

    /** Forwards an addon dice item's Curios onEquip lifecycle into the host dice manager. */
    void onAddonDiceEquip(LivingEntity holder, ItemStack prevStack, ItemStack stack);

    /** Forwards an addon dice item's Curios onUnequip lifecycle into the host dice manager. */
    void onAddonDiceUnequip(LivingEntity holder, ItemStack newStack, ItemStack stack);

    /** Forwards an addon dice item's Curios tick lifecycle into the host dice manager. */
    void onAddonDiceTick(LivingEntity holder, ItemStack stack);

    /** Attempts to shift-right-click auto-equip a dice stack into the player's dice Curios slot. */
    boolean tryAutoEquipDice(Player player, ItemStack stack);

    /** Notifies the host Warp Engine chip that a registered companion teleported. */
    boolean triggerCompanionWarp(LivingEntity companion, Player owner,
                                 boolean causedByOwnerFollow, boolean usesPortalCooldown);
}
