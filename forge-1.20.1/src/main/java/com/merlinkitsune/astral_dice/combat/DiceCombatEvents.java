package com.merlinkitsune.astral_dice.combat;



import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.item.sign.FenSignItem;

import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.item.sign.GeminiSkill;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.CombatGoals;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess;
import com.merlinkitsune.astral_dice.item.sign.SignLevelSixEnchantments;
import com.merlinkitsune.starengine.item.CuriosCompat;
import com.merlinkitsune.starengine.event.ModEffectRemoval;

import com.merlinkitsune.starengine.api.astral.combat.CombatResolutionListeners;
import com.merlinkitsune.starengine.api.astral.combat.CombatResolutionView;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.effect.BerserkEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.astral_dice.item.sign.MosesSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.sign.LinglingSignManager;
import com.merlinkitsune.astral_dice.item.sign.PandamanSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignHookDispatcher;
import com.merlinkitsune.astral_dice.effect.WeaknessRevealEffect;
import com.merlinkitsune.astral_dice.event.NewSignEvents;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.ModTags;
import net.minecraft.ChatFormatting;
import com.merlinkitsune.starengine.api.astral.combat.CombatStatHooks;
import com.merlinkitsune.starengine.api.astral.combat.CombatStatContext;
import com.merlinkitsune.starengine.api.astral.combat.CombatStatStage;
import com.merlinkitsune.starengine.api.astral.combat.CombatStat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.common.ToolActions;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import com.merlinkitsune.astral_dice.item.chip.PerpetualMotionChipItem;
import com.merlinkitsune.astral_dice.item.chip.AdvancedPeripheralsChipItem;
import com.merlinkitsune.astral_dice.item.chip.BufferShieldChipItem;
import com.merlinkitsune.astral_dice.combat.DiceCombatContext;
import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.combat.DiceCombatAbilities;
import com.merlinkitsune.astral_dice.combat.DiceCombatParticipants;
import com.merlinkitsune.astral_dice.item.card.FateGuidanceCardItem;
import com.merlinkitsune.starengine.api.combat.HostileTargets;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

@Mod.EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class DiceCombatEvents {
    // 七咒倍率机制证据通道(AP_CURSE_APPLY):仅在倍率 >1 时输出。
    private static final Logger LOGGER = LoggerFactory.getLogger(DiceCombatEvents.class);
    // === 神秘遗物 (Enigmatic Legacy 2.30.1, modId `enigmaticlegacy`) 联动 ===
    // ⚠️ **物品 path 与 1.21.1 移植版完全相同,只有命名空间不同**(2026-09-30 逐项核对两版 jar 的 lang 物品表)。
    //    ⚠️ 本线 2.30.1 **没有「恩惠之典」**(the_bless 属移植版) ⇒ `ENIGMATIC_BLESS` 恒取到 AIR、
    //    该免疫分支在 1.20.1 上**不生效**(保留常量是为了命名空间一致与未来物品补齐)。
    private static final String ENIGMATIC_CURSED_RING = "enigmaticlegacy:cursed_ring";
    private static final String ENIGMATIC_ACKNOWLEDGMENT = "enigmaticlegacy:the_acknowledgment";
    private static final String ENIGMATIC_TWIST = "enigmaticlegacy:the_twist";
    private static final String ENIGMATIC_BLESS = "enigmaticaddons:the_bless";

    // AOE(顺劈/溅射/法伤波及)处理中:被波及目标不再进入骰战结算。
    // 用**深度计数**而非布尔:实测存在**嵌套**窗口 ——
    // 「活体书页命中(LivingPageImpact 开窗)→ 该伤害是 astral_dice:card_spell、命中法伤白名单
    //   ⇒ 进入 DamageEffectCardHandler → onHit 再触发定向爆破/电击手套的波及(内层再开窗)」。
    // 布尔实现下内层 endAoe() 会把守卫整体清零 ⇒ 外层剩余过程失去保护;
    // 深度计数只减回 1 ⇒ 外层始终受保护。
    // ⚠️ 一个「以玩家为 directEntity」的注入伤害就会让本窗口变成**递归入口** ⇒ 扩散/追加伤害源
    //    一律用 directEntity=null 的类型(true/skill/extra/unreducible_damage)。
    private static int aoeDepth = 0;
    // 范围波及和反击不建立玩家之间的临时敌对关系。
    static {
        com.merlinkitsune.starengine.combat.InternalDamageWindows.install(
                DiceCombatEvents::isInternalAoe,
                DiceCombatEvents::isInCounterChain);
        // 再把「试验假人应当算敌对目标」讲给库听:库的 combat/HostileTargets 是「敌对目标」的唯一入口,
        // 而它的判定点有一部分落在库内 —— target/SelectorTargets 的可选中判定(客户端射线/半径高亮/
        // 服务端确认)直接调它 ⇒ 消费方无法插手,故由库留 seam、本模组在此注入。
        // 未注入时库退回原口径(假人不算敌对),即本注入是**纯增益**、不影响其它实体。
        // 使用复合探针，避免多个附属直连库时互相顶掉。
        com.merlinkitsune.starengine.api.astral.AstralDiceApi.registerHostileProbe(
                DiceCombatEvents::isTrainingDummy);
    }

    // 当前是否处于反击链中(供骰战结算 / 闪避 / 反击入口判定)
    public static boolean isInCounterChain() {
        return Counterattack.isResolving();
    }

    // 当前是否处于本模组内部 AOE(顺劈/溅射/法伤波及)结算窗口。
    // 语义化只读入口:供受击记录等外部判定区分"主动攻击"与"内部波及"(禁止复制该标志)。
    public static boolean isInternalAoe() {
        return aoeDepth > 0;
    }

    /** 进入「本模组内部波及」窗口(**必须**与 {@link #endAoe()} 严格 try/finally 配对)。
     *  <p>用深度计数而非布尔:嵌套窗口的内层 {@code endAoe()} 只把深度减回 1,
     *  不会把守卫整体清零 ⇒ 外层剩余过程仍受保护。 */
    public static void beginAoe() {
        aoeDepth++;
    }

    /** 退出「本模组内部波及」窗口(与 {@link #beginAoe()} 严格配对;深度不会降到 0 以下)。 */
    public static void endAoe() {
        if (aoeDepth > 0) aoeDepth--;
    }

    // Tracks targets already handled by the current directional blast.
    private static java.util.Set<Entity> cardSplashResolved = null;

    /** 开启「本次用量」的扩散登记窗口。保存并恢复原值 ⇒ 与外层嵌套安全(同 {@link #beginAoe()} / {@link #endAoe()})。 */
    public static void runAsCardSplashResolution(Runnable action) {
        if (action == null) return;
        final java.util.Set<Entity> previous = cardSplashResolved;
        cardSplashResolved = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        try {
            action.run();
        } finally {
            cardSplashResolved = previous;
        }
    }

    /**
     * 登记一次扩散/波及命中(先到先得)。
     *
     * @return {@code false} = 该目标在**本次用量**内已经吃过一次扩散/波及 ⇒ 调用方**必须跳过它**。
     *         未开启登记窗口时恒返回 {@code true}(= 不干预)。
     */
    public static boolean markCardSplashHit(Entity entity) {
        final java.util.Set<Entity> set = cardSplashResolved;
        if (set == null || entity == null) return true;
        return set.add(entity);
    }

    // 检测玩家是否佩戴了七咒之戒(按物品 ID 识别,未安装该模组时返回 false)
    public static boolean hasEnigmaticCurse(Player player) {
        return hasEnigmaticCurse((LivingEntity) player);
    }

    public static boolean hasEnigmaticCurse(LivingEntity player) {
        Item ring = BuiltInRegistries.ITEM.get(new ResourceLocation(ENIGMATIC_CURSED_RING));
        if (ring == Items.AIR) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ring)).isPresent();
    }

    // 检测玩家是否手持指定神秘遗物+ 物品(如启示之证)
    public static boolean isHoldingEnigmaticItem(Player player, String itemId) {
        return isHoldingEnigmaticItem((LivingEntity) player, itemId);
    }

    public static boolean isHoldingEnigmaticItem(LivingEntity player, String itemId) {
        Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(itemId));
        if (item == Items.AIR) return false;
        return player.getMainHandItem().is(item) || player.getOffhandItem().is(item);
    }

    // 第四诅咒按神秘遗物配置折算进攻骰点和攻击牌点数，默认减少 50%。
    // 启示之证减轻 20 个百分点。护法爆发、倒转之启和恩惠之典完全免疫。
    // 骰点和牌点按同一个倍率折算，结算时在各自阶段加入。
    static double dicePointMultiplier(LivingEntity player) {
        if (!hasEnigmaticCurse(player)) return 1.0;
        if (player.hasEffect(ModEffects.MISAKI_BURST.get())
                || isHoldingEnigmaticItem(player, ENIGMATIC_TWIST)
                || isHoldingEnigmaticItem(player, ENIGMATIC_BLESS)) {
            // 爆发期间/持有免疫物品:不施加减益,造成全额点数
            return 1.0;
        }
        double cursePenalty = EnigmaticFourthCurse.forgePenalty();
        if (isHoldingEnigmaticItem(player, ENIGMATIC_ACKNOWLEDGMENT)) {
            cursePenalty = Math.max(0, cursePenalty - 0.2);
        }
        return 1.0 - cursePenalty;
    }

    // ============================================================================================
    // N1 + N2(审计 docs/features/attack-damage-chain-audit.md §2 不变量②③):受击侧吸收按**骰战终值**
    // 结算且**只扣一次**;鼠鼠护盾按剩余护盾钳制终值。两条写终值路径(玩家攻击 / 生物近战)共用
    // settleDiceDamage —— 将来任何新的写终值路径也必须走它,否则吸收会被平台双扣。
    // --------------------------------------------------------------------------------------------
    // 平台(1.20.1)在 actuallyHurt 里对吸收做了**两段**扣减(forge-1.20.1-47.4.10-sources.jar,
    // net/minecraft/world/entity/LivingEntity.java):
    //   :1669-1670  P = 护甲/抗性/保护后的平台数值;c1 = min(P, A0);setAbsorptionAmount(A0 - c1)
    //   :1680       f1 = ForgeHooks.onLivingDamage(...)   <- 骰战在本事件里用终值 F 覆盖式 setAmount
    //   :1684       setAbsorptionAmount(getAbsorptionAmount() - f1)  <- 又按(可能被改过的)f1 扣一次
    // 原版路径之所以不出错:平台 f1 = max(P - A0, 0),f1 > 0 时吸收在 :1670 已扣到 0,第二段被
    // setAbsorptionAmount 对负值的钳位吞掉(吸收不会变负)。骰战覆盖 f1 = F 后,第二段就会**再吃一遍
    // 吸收** => 吸收双扣、红心反而少扣。故本类显式记账:
    //   A0 = 护甲前(:1665 LivingHurtEvent,平台尚未扣吸收)的目标吸收余额
    //   F  = 骰战终值(已含 N1 护盾钳制 / N8 弱印记)
    //   absorbedShould = min(F, A0)   <- 本次**应当**被吸收吃掉的量
    //   H = F - absorbedShould        <- 应当落红心的量
    //   写回 setAbsorptionAmount(A0 - absorbedShould + H) 且 setAmount(H)
    //   => 平台 :1684 再扣 H => 终态吸收 = A0 - absorbedShould (正确);红心 = H (正确)
    //   => H == 0 时平台 :1681 整个分支跳过(不扣血也不再扣吸收),终态同样正确
    // 已知限制(原始记录;2026-10-27 批次F 已在下游出口消除,机制见 {@link #PHANTOM_ABSORPTION}):
    //    本模组 LOWEST 处理器(安全气囊归零 / 磨刀石 -N / 立牌 -N)可能在本处之后**再改金额**
    //    => 平台 :1684 的扣减量 != H => 吸收终值偏移 |H - f1最终|。
    //    1.20.1 没有 LivingDamageEvent.Post,同优先级内的监听顺序也不可依赖,故不在此补偿;
    //    偏移方向是"少消耗吸收 / 多留吸收",不会让玩家多吃红心,记入审计待后续批次。
    // 2026-10-27 批次F:settle 写回处把 H 登记进 {@link #PHANTOM_ABSORPTION};窗口内改金额的处理器
    // 统一调 {@link #compensateAbsorption}(改金额后),窗口内的嵌套 hurt 统一用
    // {@link #withPhantomPeeled} 包裹 ⇒ 「嵌套伤害被幻影吞掉」与「改金额后黄心白涨」两条都消除。

    /** N8:虚弱印记受击侧倍率(审计 §2 不变量③:受击方乘算必须在**吸收之前**,等价 1.21.1 的
     *  {@code LivingDamageEvent.Pre})。原先散落两处 1.10f 字面量(骰战并入 + LOW 处理器),抽成
     *  同一常量后两条路径同源,避免"并入一份、LOW 再乘一份"的漂移。 */
    private static final float WEAK_MARK_DAMAGE_MULTIPLIER = 1.10f;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurtClearPhantom(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (!target.level().isClientSide()) {
            PHANTOM_ABSORPTION.remove(target);
        }
    }

    /** 使用受击前的独立护盾余额钳制最终伤害，原版预扣吸收由本次结算覆盖。 */
    private static float settleDiceDamage(LivingEntity target, LivingDamageEvent event, float finalDamage,
                                          ForgeMeleeSettlement.Snapshot snapshot) {
        float damage = finalDamage;
        // N1:剩余护盾钳制(护盾生命由 RenShieldHealth 独立记录,此处只消费受击前快照)
        if (snapshot.shield() > 0.0F && damage > snapshot.shield()) {
            if (snapshot.shield() <= 2) damageHit(event.getSource(), target).goals().shieldBreak = true;
            damage = snapshot.shield();
        }
        // N2:A0 = 平台扣吸收**前**的吸收余额
        float absorptionBefore = snapshot.absorption();
        if (absorptionBefore <= 0.0F) {
            // A0 == 0:本击没有吸收可吃 => **完全跳过**吸收补偿,只写终值。
            // 不能在这里顺手 setAbsorptionAmount(damage):本事件同优先级以及更低优先级的处理器会读
            //    getAbsorptionAmount()(审计 §2 不变量④要求它们读到"扣除本次吸收后的量"),中途把吸收
            //    改成 damage 会直接污染这些判据。A0 == 0 时本就不需要补偿(写回值与平台扣减量天然一致)。
            event.setAmount(damage);
            return damage;
        }
        float absorbedShould = Math.min(damage, absorptionBefore);
        ForgeMeleeSettlement.recordMeleeAbsorption(target, event.getSource(), absorbedShould);
        float toHealth = damage - absorbedShould;
        // 写回 A0 - absorbedShould + H:平台 L1684 会再扣一次 H => 终态吸收 = A0 - absorbedShould
        float expectedAfter = Math.max(0.0F, absorptionBefore - absorbedShould);
        // F1(2026-10-27 近战审计,forge 专属):**玩家受害者**路径上平台不会再扣一次吸收。
        //   非玩家走 LivingEntity#actuallyHurt(:1669-1670 扣吸收 → :1680 派发 → :1683 扣血 → :1684 再扣吸收);
        //   玩家走 Player#actuallyHurt(:940-965 覆写、不调 super)::946-947 扣吸收 → :948 派发 → :954 扣血,
        //   **没有** :1684 那一步。故写回「A0 - absorbedShould + H」会把幻影 H 永久留在黄心上
        //   (A0=8、F=20 ⇒ 终态 12;且 compensateAbsorption 对玩家恰好是恒等式,永远清不掉),
        //   并连带抬高鼠鼠护盾钳制上限、让 ChipDamageHandler 的「护盾>0 就直接 return」旁路筹码减伤。
        //   ⇒ 玩家路径直接写真实终态、不登记幻影。
        if (target instanceof Player) {
            target.setAbsorptionAmount(expectedAfter);
            PHANTOM_ABSORPTION.remove(target);
            event.setAmount(toHealth);
            return toHealth;
        }
        target.setAbsorptionAmount(absorptionBefore - absorbedShould + toHealth);
        // 2026-10-27 批次F:把这份「幻影 H」显式登记(见 {@link #PHANTOM_ABSORPTION})。
        // H == 0 时平台 :1681 整段跳过、不会有后续扣减 ⇒ 不登记(顺带清掉可能残留的旧登记)。
        registerPhantom(target, toHealth, expectedAfter);
        event.setAmount(toHealth);
        return toHealth;
    }

    // ============================================================================================
    // 2026-10-27 批次F:幻影吸收余额 H 的显式管理(P2-A / P2-B)
    // --------------------------------------------------------------------------------------------
    // settle 写回的「A0 - absorbedShould + H」中,H 是一个**幻影余额**:它只活在「settle 之后 ⇒ 平台
    // :1684 之前」这段窗口里,靠平台再扣一次 H 才落回真实余额。原实现把这个约定**隐式散落在时间轴上**,
    // 于是窗口内任何再次触碰吸收 / 金额的代码都会破坏它:
    //   P2-A:窗口内对**同一目标**补发的嵌套 hurt(额外加伤 / 大当家溅射 / 狂暴反噬)在平台 :1669-1670
    //        按 c1 = min(P, 含 H 的余额) 结算 ⇒ 这段伤害被幻影整段吞掉。
    //   P2-B:窗口内改动**金额**的 LOWEST 处理器(筹码减伤 / 立牌 +5 / 弱印记)让平台 :1684 的扣减量
    //        != H;气囊归零时 :1681 整段跳过 ⇒ 吸收停在 A0-absorbedShould+H(例 A0=4、F=20 白涨 12 点黄心)。
    // 故把 H 登记成显式数据(弱键 + gameTime),对外提供三个操作:
    //   phantomOf(target)                     读登记(跨 tick 自动失效)
    //   withPhantomPeeled(target, action)     临时剥掉 H ⇒ 嵌套 hurt 在**真实余额**上结算 ⇒ 结束后挂回 H
    //   compensateAbsorption(target, amount)  剥掉 H ⇒ 写成 真实余额 + amount ⇒ 交平台 :1684 扣 amount
    private static final Map<LivingEntity, PhantomBalance> PHANTOM_ABSORPTION =
            Collections.synchronizedMap(new WeakHashMap<>());

    /** 单条幻影登记:{@code amount} = settle 写回后**仍待平台 :1684 扣掉**的量。 */
    private static final class PhantomBalance {
        final float amount;
        final long gameTime;
        /** 这一击**应该**留下的真实吸收余额(= A0 - absorbedShould);供 tick 末对账收回上偏(A5)。 */
        final float expectedAfter;

        PhantomBalance(float amount, long gameTime, float expectedAfter) {
            this.amount = amount;
            this.gameTime = gameTime;
            this.expectedAfter = expectedAfter;
        }
    }

    /** 登记本次写回留下的幻影;{@code amount <= 0} 时改为一律清除(H == 0 ⇒ 平台 :1681 整段跳过,无需幻影)。 */
    private static void registerPhantom(LivingEntity target, float amount, float expectedAfter) {
        if (amount <= 0.0F) {
            PHANTOM_ABSORPTION.remove(target);
            return;
        }
        PHANTOM_ABSORPTION.put(target, new PhantomBalance(amount, target.level().getGameTime(), expectedAfter));
    }

    /** 当前目标身上登记的幻影余额(未登记 / 跨 tick ⇒ 0)。
     *  <p>跨 tick 失效的理由:平台 :1684 只会在**同一 tick** 的那次 {@code hurt()} 里扣掉幻影;任何活过
     *  一个 tick 的登记都说明平台没走 :1684(金额被改回 0 的路径已由 {@link #compensateAbsorption} 清除),
     *  再拿它去剥余额只会把真实余额剥坏。 */
    public static float phantomOf(LivingEntity target) {
        if (target == null || target.level().isClientSide()) return 0.0F;
        PhantomBalance recorded = PHANTOM_ABSORPTION.get(target);
        if (recorded == null) return 0.0F;
        if (recorded.gameTime != target.level().getGameTime()) {
            PHANTOM_ABSORPTION.remove(target);
            return 0.0F;
        }
        return recorded.amount;
    }

    /** 在**真实余额**(剥掉幻影 H)上执行一段会再次派发伤害事件的代码,结束后把 H 挂回去。
     *  <p>嵌套 hurt 的整条平台流程(:1669-1670 扣吸收 → :1680 派发事件 → :1684 再扣)都在 {@code action}
     *  内同步跑完,故「挂回 H」= 让**外层**平台 :1684 扣掉它,终态仍是 settle 承诺的 A0 - absorbedShould。
     *  <p>剥掉期间**同时摘掉登记**:嵌套伤害自己的收尾处理器(补偿点)不能拿外层的 H 去剥余额。 */
    public static void withPhantomPeeled(LivingEntity target, Runnable action) {
        PhantomBalance recorded = PHANTOM_ABSORPTION.get(target);
        float phantom = recorded == null || recorded.gameTime != target.level().getGameTime()
                ? 0.0F : recorded.amount;
        if (phantom <= 0.0F) {
            action.run();
            return;
        }
        float expectedAfter = recorded.expectedAfter;
        PHANTOM_ABSORPTION.remove(target);
        target.setAbsorptionAmount(Math.max(0.0F, target.getAbsorptionAmount() - phantom));
        try {
            action.run();
        } finally {
            target.setAbsorptionAmount(target.getAbsorptionAmount() + phantom);
            PHANTOM_ABSORPTION.put(target, new PhantomBalance(phantom, target.level().getGameTime(), expectedAfter));
        }
    }

    /** 把「settle 之后又被改过金额」的这次伤害重新对齐:剥掉幻影 ⇒ 写成 真实余额 + {@code finalAmount}
     *  ⇒ 平台 :1684 扣 {@code finalAmount} ⇒ 落回真实余额。
     *
     *  <p>登记的处理(本批关键):写入后把登记**刷新成 {@code finalAmount}** 而不是一律清除 ——
     *  LOWEST 阶段可能有多个处理器依次改金额(弱印记 @LOW ⇒ 立牌 +5 ⇒ 筹码减伤 @LOWEST,先后不可依赖),
     *  后一个处理器必须能看到「平台接下来会扣多少」才能继续对齐。{@code finalAmount <= 0} 时平台 :1681
     *  整段跳过、不会再有扣减,登记随之清除。
     *  <p>没有登记 ⇒ 直接返回(这一击不是骰战写终值的,或已被别人结清),绝不改吸收余额。 */
    public static void compensateAbsorption(LivingEntity target, float finalAmount) {
        if (target == null || target.level().isClientSide()) return;
        PhantomBalance recorded = PHANTOM_ABSORPTION.get(target);
        if (recorded == null) return;
        if (recorded.gameTime != target.level().getGameTime()) {
            PHANTOM_ABSORPTION.remove(target);
            return;
        }
        float phantom = recorded.amount;
        if (phantom <= 0.0F) return;
        float real = Math.max(0.0F, target.getAbsorptionAmount() - phantom);
        target.setAbsorptionAmount(real + finalAmount);
        // expectedAfter 不随「后来有人改了金额」变化 —— 它描述的是这一击的真实终态。
        registerPhantom(target, finalAmount, recorded.expectedAfter);
    }

    /**
     * A5(2026-10-27 近战审计):tick 末对账幻影吸收。
     *
     * <p>settle 写回的 H 靠平台 :1684 再扣一次才落回真实余额;但**事件被取消**(第三方/本模组未覆盖的
     * 取消点)或**金额被第三方改成与 H 不一致**时,平台那次扣减不发生或量不对 ⇒ 黄心永久偏高。
     * 本仓自家改动点已由 {@link #compensateAbsorption} 覆盖,这里补的是"没人通知我们"的那类。
     *
     * <p>只纠**上偏**:当前余额高于 {@code expectedAfter} 时才收回,绝不动已经合法扣掉的量。
     */
    @SubscribeEvent
    public static void onServerTickReconcilePhantoms(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (PHANTOM_ABSORPTION.isEmpty()) return;
        synchronized (PHANTOM_ABSORPTION) {
            var it = PHANTOM_ABSORPTION.entrySet().iterator();
            while (it.hasNext()) {
                var entry = it.next();
                LivingEntity target = entry.getKey();
                PhantomBalance recorded = entry.getValue();
                if (target == null || target.isRemoved() || target.level().isClientSide()) {
                    it.remove();
                    continue;
                }
                long now = target.level().getGameTime();
                if (recorded.gameTime != now) {
                    it.remove();
                    continue;
                }
                float actual = target.getAbsorptionAmount();
                // N6(2026-10-27 复核):只纠「幻影量原封未动」那一档 —— 若同 tick 内有别的来源
                //  (第三方 / 我们自己的吸收类治疗)合法加了吸收,actual 会高于 expectedAfter+amount,
                //  此时一刀切收回会白白吃掉合法增益。
                float phantomUntouched = recorded.expectedAfter + recorded.amount;
                if (actual > recorded.expectedAfter + 0.01F
                        && Math.abs(actual - phantomUntouched) <= 0.01F) {
                    target.setAbsorptionAmount(recorded.expectedAfter);
                    it.remove();
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingDamagePre(LivingDamageEvent event) {
        DamageSource source = event.getSource();
        Entity directEntity = source.getDirectEntity();

        LivingEntity target = event.getEntity();
        var hit = damageHit(source, target);
        LivingEntity meleeAttacker = hit.meleeAttacker();
        ForgeMeleeSettlement.Snapshot meleeSnapshot = meleeAttacker == null ? null
                : ForgeMeleeSettlement.snapshotFor(target, source);
        double victimFactor = ForgeMeleeSettlement.victimFactorFor(target, source);

        // 立牌受击钩子分发(史莱姆立牌等受击类被动由各立牌 onHurt/onHurtEntity 实现,不再在此硬编码)
        if (!target.level().isClientSide()) {
            SignHookDispatcher.fireHurtHooks(target, event.getSource(), event.getAmount());
            if (target instanceof Player targetPlayer) {
                // 缓冲盾牌筹码:受到**敌对目标**攻击时 +2 治愈 +3 星币(每 15 秒一次;
                // 环境伤害与自伤不再触发,判定见 DiceCombatEvents#isHostileAttack)
                com.merlinkitsune.astral_dice.item.chip.BufferShieldChipItem.onHurt(targetPlayer, event.getSource(), event.getAmount());
            }
        }

        // 反击链中的伤害不进入骰战结算(已按反击公式自算),同时结构性阻止反击递归
        if (isInCounterChain() || hit.isCounter()) return;

        // 白泽赐福 / 降神:倒计时由「被施加者实施**一次有效攻击**」启动。
        // 判据 = **任意攻击行为(近战或远程)且必须命中目标** —— 本事件到达本身即"命中"(伤害正在落地),
        // 故不再要求近战武器;只要求伤害的**来源实体**是该玩家、且目标属于骰神赐福合法目标。
        // ⚠️ 位置必须在下方 isMeleeWeaponAttack 闸门**之前**:远程(箭/投掷物)的 directEntity 是弹射物,
        //    走不进下方玩家分支,挂在那之后永远起不了表。
        // 只启动一次(内部判定 timer_started),之后重复攻击不重置;被施加者身上**不需要**有骰子。
        if (!target.level().isClientSide()
                && source.getEntity() instanceof LivingEntity timerAttacker
                && timerAttacker != target
                && (timerAttacker.hasEffect(ModEffects.ZHAO_BLESSING.get())
                    || timerAttacker.hasEffect(ModEffects.TERU_DESCENT.get()))
                && isBlessingTarget(target, timerAttacker)) {
            com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem.onBlessingTimerAttack(timerAttacker);
            com.merlinkitsune.astral_dice.item.sign.TeruSignItem.onDescentTimerAttack(timerAttacker);
        }

        // 攻击其他目标只恢复索敌，隐匿的数值增益保留至到期。
        if (!target.level().isClientSide()
                && source.getEntity() instanceof LivingEntity concealBreaker
                && concealBreaker != target) {
            com.merlinkitsune.astral_dice.effect.ConcealmentEffect.breakOnAttack(concealBreaker);
        }
        // AOE(顺劈/溅射/法伤波及)波及的目标**只**拦骰战结算,不再抵销「攻击行为」本身
        // AOE 命中也计入 ⇒ 上面的赐福/降神倒计时启动与隐匿解除
        // 已提到本闸门**之前**执行;此处仅保证被波及目标不二次吃到完整骰战。
        if (isInternalAoe()) return;

        if (!(directEntity instanceof Player player)) {
            if (meleeSnapshot != null) {
                resolveMobMeleeAttack(hit, target, event, source, victimFactor, meleeSnapshot);
            }
            return;
        }
        if (target == player) return;

        // 手电筒-爆闪筹码:攻击「该玩家未攻击过的目标（玩家×目标判重）」⇒ +1 星光
        //(去重载体 = **该玩家自己的**玩家级附件 flashlight_burst_targets,记录满 256 后不再发放;目标须为敌对)。
        // 位置:在「骰神赐福 / 近战武器」闸门**之前** ⇒ 不要求触发赐福、不要求主手持近战武器;
        // 但上方 `directEntity instanceof Player` 闸门已保证"这一击的直接来源就是该玩家本人"
        //(箭矢等弹射物的 directEntity 是弹射物 ⇒ 不计)。
        com.merlinkitsune.astral_dice.item.chip.FlashlightBurstChipItem.onAttack(player, target);

        if (meleeSnapshot == null) return;

        if (!hit.isDiceBattle()) {
            resolvePlainPlayerMeleeAttack(player, target, event, source,
                    victimFactor, meleeSnapshot, hit);
            return;
        }

        ItemStack diceStack = hit.attackerDie();
        boolean hasAttackDie = !diceStack.isEmpty();
        var attackerCurios = CuriosCompat.getCuriosInventory(player);

        // 本次攻击是否触发了骰神赐福(与赐福触发逻辑一致:仅在未拥有赐福时触发;同一挥击命中多目标也仅触发一次)
        boolean triggeredBlessing = false;
        // 大当家立牌被动"战斗爽·溅射":满层赐福触发时置位,本次攻击伤害定稿后立即引爆一次
        boolean fenSplashArmed = false;
        // Forge 的 Expired 可能不可取消。计时器守卫补回效果前，不能覆盖尚未结算的赐福。
        if (hasAttackDie && !player.level().isClientSide() && !player.hasEffect(ModEffects.DICE_BLESSING.get())
                && isBlessingTarget(target, player) && BlessingEnd.canStart(player, blessingTicksLeft(player))) {
            // 六参构造:visible=false 禁用粒子,showIcon=true 让赐福图标(含剩余时间)在 HUD 效果栏正常显示。
            // ⚠️ 五参构造 (…, ambient, visible) 内部等价于 showIcon=visible ⇒ 传 false 会把 HUD 图标一并隐藏
            // (物品栏效果面板不读 showIcon,故只在物品栏可见)——与本模组其它状态效果(充能/赋能/精密技巧/治愈)
            // 一律用 (…, false, false, true) 的口径保持一致,不得改回五参。
            player.addEffect(new MobEffectInstance(ModEffects.DICE_BLESSING.get(),
                    AstralGameplayConstants.DICE_BLESSING_DURATION_TICKS, 0, false, false, true));
            triggeredBlessing = true;
            // 新赐福周期:重置“防御牌已消耗”标记,确保本次赐福期间最多消耗一次防御牌耐久
            ModAttachments.setDefenseCardConsumedThisBlessing(player, false);
            // 新赐福周期:重置诅咒之剑“本次赐福已触发”标记
            ModAttachments.setCursedSwordBlessingTriggered(player, false);
            // 新赐福周期:重置财运签“本次赐福已触发”标记(与诅咒之剑同批同处复位,每赐福周期一次)
            ModAttachments.setFortuneStickBlessingClaimed(player, false);
            // 玩家对玩家:若被攻击方也佩戴骰子,则同时触发其骰神赐福(双方都拥有骰子时)
            if (target instanceof Player targetPlayer) {
                var targetCurios = CuriosCompat.getCuriosInventory(targetPlayer);
                if (targetCurios.isPresent()) {
                    var targetDiceResult = targetCurios.get().findFirstCurio(DiceCurioItem::isDiceItem);
                    if (targetDiceResult.isPresent() && !targetPlayer.hasEffect(ModEffects.DICE_BLESSING.get())
                            && BlessingEnd.canStart(targetPlayer, blessingTicksLeft(targetPlayer))) {
                        // 同主分支:六参构造保持 HUD 图标可见(粒子仍由 visible=false 关闭)
                        targetPlayer.addEffect(new MobEffectInstance(ModEffects.DICE_BLESSING.get(),
                                AstralGameplayConstants.DICE_BLESSING_DURATION_TICKS, 0, false, false, true));
                        ModAttachments.setDefenseCardConsumedThisBlessing(targetPlayer, false);
                        ModAttachments.setCursedSwordBlessingTriggered(targetPlayer, false);
                        ModAttachments.setFortuneStickBlessingClaimed(targetPlayer, false);
                    }
                }
            }
            // 标靶筹码:触发骰神赐福后,对距离最近的**其他**目标施加一层标记(无固定范围常量)。
            // 标记只施加给本次攻击目标以外的目标。
            if (attackerCurios.isPresent()) {
                var targetChipResult = attackerCurios.get().findFirstCurio(s -> s.is(ModItems.TARGET_CHIP.get()));
                if (targetChipResult.isPresent()) {
                    LivingEntity nearest = null;
                    double nearestDistSqr = Double.MAX_VALUE;
                    net.minecraft.server.level.ServerLevel serverLevel =
                            (net.minecraft.server.level.ServerLevel) player.level();
                    for (net.minecraft.world.entity.Entity entity : serverLevel.getEntities().getAll()) {
                        if (entity instanceof LivingEntity living
                                // 上下文重载:攻击者"视谁为敌"(全局规则,含曾主动攻击过攻击者的非同队玩家)
                                // ⚠️ 排除本次攻击的目标与玩家自身
                                && living != target && living != player
                                && PartyRelations.isHostileTo(player, living) && living.isAlive()) {
                            double distSqr = living.distanceToSqr(player);
                            if (distSqr < nearestDistSqr) {
                                nearestDistSqr = distSqr;
                                nearest = living;
                            }
                        }
                    }
                    if (nearest != null) {
                        MarkManager.apply(nearest, 1200);
                    }
                }
            }
            // 星币锤筹码:每次进入骰神赐福时,若持有星币超过 20 枚,则消耗 6 星币并按持有总数 30% 提升攻击力
            if (attackerCurios.isPresent()) {
                var hammerResult = attackerCurios.get().findFirstCurio(s -> s.is(ModItems.STAR_COIN_HAMMER.get()));
                if (hammerResult.isPresent()) {
                    com.merlinkitsune.astral_dice.item.chip.StarCoinHammerChipItem.onBlessingStart(player);
                }
            }
            // 永动机筹码:触发骰神赐福时,充能 +6
            PerpetualMotionChipItem.onBlessingStart(player);
            // 高级外设筹码:触发骰神赐福时,移除 1 层充能
            AdvancedPeripheralsChipItem.onBlessingStart(player);
            // 会员推荐信筹码:触发骰神赐福时,获得一张随机卡牌
            com.merlinkitsune.astral_dice.item.chip.MemberRecommendationChipItem.onBlessingStart(player);
            // 石中剑-精良:赐福触发 → 队伍圣剑守护 1:00
            com.merlinkitsune.astral_dice.item.chip.HolySwordGuardChipItem.onBlessingStart(player);
            // 完美的树枝:赐福触发 → 超强精力 +1 层
            com.merlinkitsune.astral_dice.item.chip.PerfectBranchChipItem.onBlessingStart(player);
            // 大当家立牌:触发骰神赐福 → 记录触发时刻;养精蓄锐满层则消耗 2 层并置位本次攻击的溅射
            fenSplashArmed = SignHookDispatcher.fireBlessingTriggered(player);
            // 蛟龙立牌(mamushi)专属战斗牌「撕咬」:触发骰神赐福时,每张**装备中**的撕咬 +1 层觉醒并锁存加成
            SignHookDispatcher.fireDiceBlessingTriggered(player);
            // 修女立牌(alana)「鼓起勇气」已并入上面的 fireBlessingTriggered(同为赐福触发钩子)。
        }

        WeaponEnhancement enhancement = attackEnhancement(player, diceStack);
        if (enhancement == null) {
            enhancement = WeaponEnhancement.EMPTY;
            if (hasAttackDie && !ModDataComponents.WEAPON_ENHANCEMENT.has(diceStack)) {
                ModDataComponents.WEAPON_ENHANCEMENT.set(diceStack, WeaponEnhancement.EMPTY);
            }
        }

        // === MISAKI SIGN (护法立牌, via curios stand slot) ===
        boolean misakiFound = false;
        // 护法立牌星级 = 玩家装备骰子的星级(立牌无独立升星;此处 enhancement 已兜底非 null)
        int misakiStar = enhancement.starLevel();
        int misakiStacks = 0;
        ItemStack misakiStack = null;
        if (attackerCurios.isPresent()) {
            var result = attackerCurios.get().findFirstCurio(s -> s.is(ModItems.MISAKI_SIGN.get()));
            if (result.isPresent()) {
                misakiFound = true;
                misakiStack = result.get().stack();
                misakiStacks = ModDataComponents.MISAKI_SIGN_STACKS.getOrDefault(misakiStack, 0);
            }
        }
        // 护法立牌(misaki):爆发状态(主动技能命中后获得)
        boolean misakiBurst = misakiFound && player.hasEffect(ModEffects.MISAKI_BURST.get());

        // 护法立牌(misaki)被动:触发骰神赐福时累积层数(最大 3 层)
        if (triggeredBlessing && misakiFound && !player.level().isClientSide()) {
            int newStacks = Math.min(misakiStacks + 1, 3);
            ModDataComponents.MISAKI_SIGN_STACKS.set(misakiStack, newStacks);
            misakiStacks = newStacks;
        }

        int baseDice = battleAttackRoll(hit, target, ItemStack.EMPTY);
        hit.commitRollEffects();

        // 风水师立牌(zhao)被动「福祸相倚」:骰点定稿后判定 —— 结果为 1 ⇒ 获得 1 张符卡-祸;
        // 为 6 ⇒ 获得 1 张符卡-福(卡牌在发放那一刻绑定获得者)。
        // ⚠️ 挂点必须在本处(骰点**已被全部修正方改写之后**):上班族立牌的"骰点为 1 则下次必为 6"
        // 会把 baseDice 直接改写成 6,挂在它之前会读到被覆盖掉的旧值。
        // ⚠️ 「一次结算一次判定」:同一挥击命中多目标会多次进入本事件 ⇒ 由
        // ZhaoSignItem#tryClaimDiceJudgment 的实例标记防止同一次挥击重复发牌。
        if (hasAttackDie && !player.level().isClientSide()
                && com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem.tryClaimDiceJudgment(player)) {
            SignHookDispatcher.fireDiceJudgmentRoll(player, hit.paidSix() ? 4 : baseDice);
        }

        // 人偶师立牌(hanna)「幻想千金」:战斗骰点 = 6 ⇒ 佩戴者获得 1 星币。
        // 「每 1:00 仅触发 1 次」由立牌自己的 hanna_fantasy_cooldown_end 附件保证 ——
        // 同一挥击命中多个目标会多次进入本处,第二次起被冷却挡下。
        if (hasAttackDie && !player.level().isClientSide()) {
            SignHookDispatcher.fireDiceRollResult(player, hit.paidSix() ? 4 : baseDice);
        }

        // 占星师立牌被动:骰神赐福期间骰点=6 时立即获得 6 星币
        if (!player.level().isClientSide() && baseDice == 6 && !hit.paidSix() && attackerCurios.isPresent()) {
            var haiqingResult = attackerCurios.get().findFirstCurio(s -> s.is(ModItems.HAIQING_SIGN.get()));
            if (haiqingResult.isPresent()) {
                ItemStack coinStack = new ItemStack(ModItems.STAR_COIN.get(), 6);
                com.merlinkitsune.astral_dice.resource.ResourceConversion.giveItem(player, coinStack);
            }
        }

        // 八面骰筹码:触发骰神赐福后,使用通用掷骰方法掷 1d10 并提示玩家,累计点数;
        // 每满 8 点 +1 星光(上限 STARLIGHT_CAP),本次骰点恰为 8 时立即获得 8 个星币
        if (triggeredBlessing && attackerCurios.isPresent()) {
            var eightResult = attackerCurios.get().findFirstCurio(s -> s.is(ModItems.EIGHT_SIDED_DICE.get()));
            if (eightResult.isPresent()) {
                int roll = rollDice(10);
                notifyRoll(player, roll);
                if (roll == 8) {
                    ItemStack coinStack = new ItemStack(ModItems.STAR_COIN.get(), 8);
                    com.merlinkitsune.astral_dice.resource.ResourceConversion.giveItem(player, coinStack);
                }
                int starlight = StarLightManager.get(player);
                int previousPoints = ModAttachments.getEightSidedAccum(player);
                com.merlinkitsune.astral_dice.party.TokenWallet.starlight(player,
                        com.merlinkitsune.astral_dice.party.TokenLedger.crossedEights(previousPoints, roll));
                int accum = previousPoints + roll;
                while (accum >= 8 && starlight < StarLightManager.getCap()) {
                    accum -= 8;
                    starlight++;
                }
                // 星光已满时**保留**累计点数(不清零),待星光回落后继续换算
                ModAttachments.setEightSidedAccum(player, accum);
                StarLightManager.set(player, Math.min(starlight, StarLightManager.getCap()));
            }
        }

        // === ATTACK POWER (基础值 + 修饰器注册表) ===
        com.merlinkitsune.astral_dice.combat.DiceCombatContext ctx =
                new com.merlinkitsune.astral_dice.combat.DiceCombatContext(
                        player, target, event, baseDice, diceStack, enhancement,
                        triggeredBlessing, misakiBurst, misakiStar, misakiStacks);

        CombatStatContext statContext = new CombatStatContext(player, target, source, false);
        var attackAttribute = DiceCombatModifiers.diceAttackAttribute(player, player.getAttribute(Attributes.ATTACK_DAMAGE), hit.weapon());
        float attackCooldown = hit.attackCharge() >= 0 ? hit.attackCharge() : diceBattleAttackStrengthScale(player);
        double baseAttack = playerMeleeBaseAttack(ctx, statContext, attackAttribute, attackCooldown);
        double criticalAttack = baseAttack * DamageRuleRegistry.playerCriticalMultiplier(source, target, attackCooldown);
        double enchantmentBonus = enchantDamageBonus(hit.weapon().stack(), target) * attackCooldown;
        double apothicBonus = MeleeCombatRules.apothicCriticalBonus(criticalAttack, hit.apothicCriticalMultiplier());
        ctx.appealBoost = hit.paidSix();
        boolean hasShadowStrike = ctx.hasShadowStrike;
        double pointMultiplier = hasAttackDie ? dicePointMultiplier(player) : 1.0;
        double attackBeforeCards = criticalAttack + enchantmentBonus + apothicBonus + ctx.baseDice * pointMultiplier;
        attackBeforeCards += com.merlinkitsune.astral_dice.item.sign.GeminiSkill.prepare(player, hit, ctx.baseDice);
        double attackPower = finishDiceAttack(ctx, statContext, attackBeforeCards, pointMultiplier);
        boolean defenderUsesEquipment = hit.defenderUsesEquipment();
        ItemStack defenderDie = findEquippedDefenseDie(target, defenderUsesEquipment);
        int defenseRoll = battleDefenseRoll(hit, target, defenderDie);
        hit.commitRollEffects();
        double defensePower = diceDefensePower(ctx, statContext, defenseRoll, defenderDie.copy(),
                combatEnhancement(defenderDie));
        double finalDmg = MeleeCombatRules.diceBattleDamage(attackPower, defensePower,
                DiceCombatModifiers.defendedChipDamage(ctx));

        // === 受击方「抗性提升 + 保护附魔」乘算因子 ===
        // 原版这两条通道在 LivingDamageEvent **之前**已算完,而骰战在此处覆盖式写入自算终值 ⇒
        // 整段减免被丢弃。此处按库 VanillaMitigation 补乘回来,使两条通道在骰战下与原版等价。
        // ⚠️ 「护甲」不在此列:它已折算进防御力(CombatFormula),再乘一次就是重复计算。
        finalDmg *= com.merlinkitsune.starengine.combat.VanillaMitigation.magicAbsorbFactor(
                resistanceAmplifierOf(target), protectionPointsOf(target, source));

        if (finalDmg > 0 && MarkManager.getLevel(target) > 0) {
            finalDmg += 1;
        }

        // 在吸收前计入虚弱印记倍率。
        finalDmg = applyMeleeWeakMark(finalDmg, target, player);

        // 接管外部伤害影响:按原始设计应用最终伤害数值(各因子相乘)。
        // 附属内容可通过 registerDiceCombatFactor 注册自定义因子,影响骰战最终伤害。
        finalDmg *= hit.firstCurseMultiplier();
        for (DiceCombatFactor factor : EXTERNAL_DAMAGE_FACTORS) {
            finalDmg = factor.modify(player, target, finalDmg);
        }

        // 本次原版伤害的受击侧倍率随近战伤害重算一起使用。
        finalDmg += DiceCombatModifiers.markedTargetDamageBonus(target, source)
                + DiceCombatModifiers.concealmentMarkDamageBonus(target, source);
        finalDmg *= victimFactor;

        // 怪力乱神立牌「攻击被吸附目标 +5」并入骰战终值。
        //   该 +5 原本挂在 LivingDamageEvent(LOWEST),与筹码减伤/安全气囊**同档**,先后取决于注册顺序:
        //   气囊把金额归零之后仍可能被 +5 破防,或 +5 先加 ⇒ 气囊白烧充能(用户裁决:保命必须优先)。
        // MELEE-06(2026-10-27 用户裁决:限定必须为骰战)⇒骰战路径在此一次并入,且这是**唯一**加点;
        //   LinglingSignEvents 已不再挂任何伤害事件（非骰战伤害不再叠加）。
        if (LinglingSignManager.isEquipped(player) && LinglingSignManager.isTrackedByAny(target, player, hit)) {
            finalDmg += LinglingSignManager.TRACKED_TARGET_BONUS_DAMAGE;
        }

        // N1 + N2:护盾钳制 + 吸收按终值只扣一次(两条写终值路径的唯一出口,见 settleDiceDamage)
        finalDmg = DamageRuleRegistry.reduce(target, source, (float) finalDmg);
        float applied = settleDiceDamage(target, event, (float) finalDmg, meleeSnapshot);

        // F7(2026-10-27 近战审计):修女被动「单次受击 >10 清空加成」的判定已挪进 settleDiceDamage
        //   (公共出口) —— 生物→玩家骰战(resolveMobMeleeAttack)也走 settle,只挂在这条路径会漏判。
        //   applied 变量保留:供下面跳字/耐久等后续逻辑使用语义清晰。
        // 跳数字不再在此直发:登记组别,由 DamageNumberAggregator 在**伤害管线终值**
        // (LivingDamageEvent#getAmount() = 实际扣血量)上取值,并与本 tick 同目标的其它
        // 攻击力类伤害累加成一个**总值**后一次性下发。
        // 骰战主伤害沿用原版 player_attack，显式登记攻击组用于合并跳字。
        DamageNumberAggregator.tag(target, source, DamageNumberAggregator.Group.ATTACK);

        int extraSettled = settleExtraAttackDamage(player, target, ctx, attackAttribute.statusBonus());
        // 蛟龙立牌(mamushi)专属战斗牌「龙之咆哮」:装备者在骰战中命中目标时施加破防(ARMOR -8 = -4 防御)
        // + 缓慢 III,均 1:00;重复命中只刷新时长不叠层(施加口径与时长常量归 MamushiSignItem)。
        if (!player.level().isClientSide()) {
            // 蛟龙立牌:原「骰子卡牌栏装备了 dragon_roar」闸门已下沉到 MamushiSignItem#handleDragonRoar
            SignHookDispatcher.fireDragonRoar(player, target);
        }
        // 电磁炮:以本次骰战最终伤害回填雷击伤害(50%)

        // 防御牌耐久:**每次受到骰战攻击**时,
        // 防御方装备的常规防御牌各扣 1 点。
        // 未装备骰子 / 无防御牌的防御方无事发生(由方法内部早退保证)。
        DefenseCards.wear(target, defenderDie);

        // 大当家立牌被动(战斗爽·溅射):本次攻击触发骰神赐福且养精蓄锐满层时,触发块已置位;
        // 这里在本次攻击伤害定稿后**立即引爆一次**(单次效果:不再等待下一次赐福,也没有持续期),
        // 并在此刻才扣除养精蓄锐代价(攻击被取消时不会白扣)。
        // 伤害 = 本次攻击伤害的 88%(**下限 5 点**),范围为**目标及其 6 格范围内**(含主目标)的敌对目标,
        // 溅射使用技能伤害源，遵循技能伤害的防御与受击冷却规则。
        // 只打敌对目标(**无友伤**)、不破坏方块,命中仍附带爆炸粒子与音效(视觉表现与伤害类型无关)。
        // 递归保护:溅射伤害不进入骰战结算(aoeDepth 统一闸门),避免二次触发赐福/互相引爆。
        if (!player.level().isClientSide() && fenSplashArmed) {
            int reserve = ModAttachments.getFenRecharge(player);
            SignHookDispatcher.fireSplashCost(player);
            boolean full = Attempt.take(player, "fen") != null
                    && reserve - ModAttachments.getFenRecharge(player) == FenSignItem.SPLASH_COST;
            settleFenSplash(player, target, finalDmg, full);
        }


        if (hasShadowStrike && !player.level().isClientSide()) {
            if (target instanceof Player) {
                hit.suppressCounter();
            } else {
                ShadowStrikeRules.onMobHit(player, target);
            }
        }

        // 攻击牌耐久在触发赐福的攻击结算后扣除，防御牌按受击结算。
        if (!player.level().isClientSide() && (triggeredBlessing || enhancement.hasPendingAttackUse())) {
            consumeAttackCardDurabilityOnce(player, diceStack, enhancement, triggeredBlessing);
        }

        CombatResolutionListeners.fire(new CombatResolutionView(player, target, finalDmg,
                applied, extraSettled, diceStack, enhancement == null ? 0 : enhancement.starLevel()));
    }

    // 主动开启赐福时照常扣除攻击牌耐久。受击开启时，新生效的攻击牌在首次用于攻击后扣除。
    private static void consumeAttackCardDurabilityOnce(LivingEntity player, ItemStack diceStack,
                                                        WeaponEnhancement rolled, boolean spendAll) {
        if (rolled.appliedStones().isEmpty()) return;
        WeaponEnhancement enhancement = attackEnhancement(player, diceStack);
        if (enhancement == null || enhancement.appliedStones().isEmpty()) return;
        boolean loadoutChanged = !rolled.equals(enhancement);
        List<AppliedStone> newStones = new ArrayList<>(enhancement.appliedStones().size());
        int attackCostFreed = 0;
        boolean dirty = false;
        for (AppliedStone stone : enhancement.appliedStones()) {
            if (stone.deferred() || CardRegistry.isDefense(stone.type()) || "charge".equals(stone.type())
                    || (!spendAll && !stone.pendingAttackUse())
                    || (loadoutChanged && !wasUsedAndStillOwesDurability(rolled, stone))) {
                newStones.add(stone);
                continue;
            }
            int newUses = stone.uses() - 1;
            if (newUses <= 0) {
                attackCostFreed += MisakiSignItem.effectiveCost(player, stone.type());
                dirty = true;
            } else {
                // ⚠️ 必须透传 temporary:临时牌(绿洲女王 nardis)扣 1 点耐久后仍须保持临时性,
                //    否则本次消耗就会把它"洗"成永久牌(到期清理便找不到它)—— 见 AppliedStone 类注释。
                newStones.add(stone.spendAttackUse());
                dirty = true;
            }
        }
        if (dirty) {
            ModDataComponents.WEAPON_ENHANCEMENT.set(diceStack, new WeaponEnhancement(
                            enhancement.usedCost() - attackCostFreed,
                            enhancement.maxCost(),
                            enhancement.usedDefenseCost(),
                            enhancement.maxDefenseCost(),
                            enhancement.starLevel(),
                            newStones
                    ));
        }
    }

    private static boolean wasUsedAndStillOwesDurability(WeaponEnhancement rolled, AppliedStone mounted) {
        for (AppliedStone used : rolled.appliedStones()) {
            if (used.deferred() || !mounted.sameMount(used)) continue;
            // 嵌套攻击可能先扣掉了新装攻击牌的首用耐久。
            return !used.pendingAttackUse() || mounted.pendingAttackUse();
        }
        return false;
    }

    private static double playerMeleeBaseAttack(DiceCombatContext ctx, CombatStatContext statContext,
                                                 DiceCombatModifiers.AttackAttribute attack, float attackCooldown) {
        CombatGoals.meleePower(statContext.attacker(), statContext.target(), statContext.source());
        double fixed = DiceCombatModifiers.builtinAttackPower(ctx, attack.astral());
        fixed += DiceCombatModifiers.investigationAttackPower(statContext.attacker(), statContext.target());
        double charged = attack.base() * (0.2 + attackCooldown * attackCooldown * 0.8);
        return applyAttackStatModifiers(ctx, statContext, fixed + charged);
    }

    static double applyAttackStatModifiers(DiceCombatContext ctx, CombatStatContext statContext,
                                                    double attackPower) {
        attackPower = CombatStatHooks.apply(statContext,
                CombatStat.ATTACK,
                CombatStatStage.BASE, attackPower);
        if (ctx != null) {
            for (var modifier : DiceCombatModifiers.attackModifiers()) {
                attackPower = modifier.apply(ctx, attackPower);
            }
        }
        attackPower = CombatStatHooks.apply(statContext,
                CombatStat.ATTACK,
                CombatStatStage.ADDITIVE, attackPower);
        attackPower = CombatStatHooks.apply(statContext, CombatStat.ATTACK, CombatStatStage.MULTIPLICATIVE, attackPower);
        return attackPower;
    }

    static double finishDiceAttack(DiceCombatContext ctx, CombatStatContext statContext,
                                           double attack, double pointMultiplier) {
        attack = CombatStatHooks.apply(statContext, CombatStat.ATTACK, CombatStatStage.FINAL, attack);
        if (ctx == null) return attack;
        // Snapshot queries skip card rolls and read Full Power from the live cards.
        boolean fullPower = ctx.hasFullPower || (ctx.displaySnapshot && ctx.enhancement.appliedStones().stream()
                .anyMatch(stone -> !stone.deferred() && stone.uses() > 0 && "full_power".equals(stone.type())));
        return MeleeCombatRules.attackWithCards(attack, ctx.attackCardSum * pointMultiplier, fullPower);
    }

    private static ItemStack findEquippedDefenseDie(LivingEntity target, boolean defenderUsesEquipment) {
        if (defenderUsesEquipment && !(target instanceof Player)) {
            DiceCurioItem.refreshChipSlotCountForEntity(target);
        }
        return defenderUsesEquipment ? findEquippedDie(target) : ItemStack.EMPTY;
    }

    private static double diceDefensePower(DiceCombatContext ctx, CombatStatContext statContext,
                                           int defenseBaseDice, ItemStack defenderDie,
                                           WeaponEnhancement defenderEnhancement) {
        LivingEntity target = ctx.target;
        ctx.targetEnhancement = defenderEnhancement;
        ctx.targetCardsMax = defenderDie.is(ModItems.GLASS_DICE.get());

        double modifierDefense = 0;
        for (var modifier : DiceCombatModifiers.defenseModifiers()) {
            modifierDefense = modifier.apply(ctx, modifierDefense);
        }
        double defensePower = CombatStatHooks.apply(statContext, CombatStat.DEFENSE, CombatStatStage.BASE,
                baseMeleeDefense(statContext.source(), target, modifierDefense));
        if (!ctx.counterattack && statContext.source() != null) {
            var hit = damageHit(statContext.source(), target);
            if (hit.isDiceBattle()) {
                if (ctx.defenseCardSum > 0 && target instanceof Player wearer) {
                    Adv.award(wearer, "n05");
                    for (AppliedStone stone : defenderEnhancement.appliedStones()) {
                        if (stone.temporary() && !stone.deferred() && CardRegistry.isDefense(stone.type())) CombatGoals.temporary(wearer, false);
                    }
                }
                if (ctx.attacker instanceof Player) {
                    var goals = hit.goals();
                    goals.bypass = ctx.padmanDefBypass && defensePower > 0;
                    if (ctx.attackCardSum > 0) {
                        for (AppliedStone stone : ctx.enhancement.appliedStones()) {
                            if (stone.deferred() || CardRegistry.isDefense(stone.type())) continue;
                            goals.attackCard = true;
                            goals.meito |= "meito".equals(stone.type());
                            goals.temporary |= stone.temporary();
                        }
                    }
                }
            }
        }
        double defenseBeforeCards = (ctx.padmanDefBypass ? 0.0 : defensePower) + defenseBaseDice;
        // 上班族破防仍保留防御骰与防御牌。
        return finishDefenseStat(statContext, defenseBeforeCards) + ctx.defenseCardSum;
    }

    private static float resolvePlainPlayerMeleeAttack(Player player, LivingEntity target,
                                                      LivingDamageEvent event, DamageSource source,
                                                      double victimFactor, ForgeMeleeSettlement.Snapshot meleeSnapshot,
                                                      DamageRuleRegistry.Hit hit) {
        CombatStatContext statContext = new CombatStatContext(player, target, source, false);
        var attackAttribute = DiceCombatModifiers.plainAttackAttribute(player, player.getAttribute(Attributes.ATTACK_DAMAGE), hit.weapon());
        float attackCooldown = hit.attackCharge() >= 0 ? hit.attackCharge() : diceBattleAttackStrengthScale(player);
        double attack = playerMeleeBaseAttack(null, statContext, attackAttribute, attackCooldown);
        if (isVanillaCriticalHit(player, target, attackCooldown)) {
            attack *= 1.5;
        }
        attack += enchantDamageBonus(hit.weapon().stack(), target) * attackCooldown;
        attack = CombatStatHooks.apply(statContext, CombatStat.ATTACK, CombatStatStage.FINAL, attack);
        double defense = CombatStatHooks.apply(statContext, CombatStat.DEFENSE, CombatStatStage.BASE,
                baseMeleeDefense(source, target, 0));
        defense = finishDefenseStat(statContext, defense);
        double damage = MeleeCombatRules.playerMeleeDamage(attack, defense, attackAttribute.weapon());
        damage *= com.merlinkitsune.starengine.combat.VanillaMitigation.magicAbsorbFactor(
                resistanceAmplifierOf(target), protectionPointsOf(target, source));
        if (damage > 0) {
            damage += DiceCombatModifiers.baseMarkDamageBonus(target, source);
        }
        damage += DiceCombatModifiers.markedTargetDamageBonus(target, source)
                + DiceCombatModifiers.concealmentMarkDamageBonus(target, source);
        damage *= victimFactor;
        damage = applyMeleeWeakMark(damage, target, player);
        damage *= hit.firstCurseMultiplier();
        float finalDmg = (float) damage;
        finalDmg = DamageRuleRegistry.reduce(target, source, finalDmg);
        settleDiceDamage(target, event, finalDmg, meleeSnapshot);
        DamageNumberAggregator.tag(target, source, DamageNumberAggregator.Group.ATTACK);
        return finalDmg;
    }

    private static double baseMeleeDefense(DamageSource source, LivingEntity target, double modifierDefense) {
        boolean bypassArmor = source.is(DamageTypeTags.BYPASSES_ARMOR);
        return DiceCombatModifiers.defensePowerBeforeRolls(target, bypassArmor, modifierDefense);
    }

    private static double finishDefenseStat(CombatStatContext ctx, double defense) {
        defense = CombatStatHooks.apply(ctx, CombatStat.DEFENSE, CombatStatStage.ADDITIVE, defense);
        defense = CombatStatHooks.apply(ctx, CombatStat.DEFENSE, CombatStatStage.MULTIPLICATIVE, defense);
        return CombatStatHooks.apply(ctx, CombatStat.DEFENSE, CombatStatStage.FINAL, defense);
    }

    private static double applyMeleeWeakMark(double damage, LivingEntity target, LivingEntity attacker) {
        if (!target.hasEffect(ModEffects.WEAK_MARK.get())) return damage;
        float multiplier = WEAK_MARK_DAMAGE_MULTIPLIER;
        if (FateGuidanceCardItem.isFateGuidanceActive(attacker)) {
            multiplier += 0.20f;
        }
        return damage * multiplier;
    }

    private static int battleAttackRoll(DamageRuleRegistry.Hit hit, LivingEntity target, ItemStack defenderDie) {
        return hit.attackRoll(() -> {
            LivingEntity attacker = hit.meleeAttacker();
            ItemStack die = hit.attackerDie();
            if (hit.attackerUsesEquipment()) {
                if (die.isEmpty()) return MeleeCombatRules.UNEQUIPPED_ROLL;
                return rollEquippedAttack(attacker, die, target, hit);
            }
            return target instanceof Player && defenderDie.isEmpty()
                    ? MeleeCombatRules.UNEQUIPPED_ROLL : rollDice(6);
        });
    }

    private static int battleDefenseRoll(DamageRuleRegistry.Hit hit, LivingEntity target, ItemStack defenderDie) {
        return hit.defenseRoll(() -> defenseRoll(hit.meleeAttacker(), target, hit.defenderUsesEquipment(),
                defenderDie, hit::deferRollEffect));
    }

    private static int forcedAttack(DamageRuleRegistry.Hit hit, boolean forced, boolean guided) {
        hit.goals().forced = forced;
        hit.goals().guided = guided;
        hit.markAttackOrigin(0);
        return 6;
    }

    private static int rollEquippedAttack(LivingEntity attacker, ItemStack die, LivingEntity target,
                                          DamageRuleRegistry.Hit hit) {
        ItemStack padman = SignEquipCheck.findActiveSign(attacker, ModItems.PADMAN_SIGN.get());
        boolean hasPadman = !padman.isEmpty();
        if (hasPadman) {
            com.merlinkitsune.astral_dice.item.sign.PadmanSignItem.ensureSession(attacker, padman);
        }
        boolean forced = hasPadman && ModDataComponents.PADMAN_FORCE_SIX.getOrDefault(padman, false);
        boolean guided = FateGuidanceCardItem.isFateGuidanceActive(attacker);
        var resolved = com.merlinkitsune.astral_dice.item.sign.Tier1SignLogic.resolvePadmanRoll(
                hasPadman, forced, guided,
                () -> attacker instanceof Player player
                        ? rollCombatDie(player, die, hit::deferRollEffect, hit, null)
                        : rollCombatDieFor(attacker, die, target, true, hit::deferRollEffect, hit));
        if (resolved.clearForceSix()) {
            hit.deferRollEffect(() -> ModDataComponents.PADMAN_FORCE_SIX.set(padman, false));
        }
        if (resolved.armForceSix()) {
            hit.deferRollEffect(() -> ModDataComponents.PADMAN_FORCE_SIX.set(padman, true));
        }
        if (resolved.forced() || resolved.guided()) {
            return forcedAttack(hit, resolved.forced(), resolved.guided());
        }
        return resolved.roll();
    }

    private static int defenseRoll(LivingEntity attacker, LivingEntity defender,
                                   boolean defenderUsesEquipment, ItemStack die, Consumer<Runnable> rollEffects) {
        if (defenderUsesEquipment && die.isEmpty()) {
            return MeleeCombatRules.UNEQUIPPED_ROLL;
        }
        int roll;
        if (defenderUsesEquipment) {
            if (defender instanceof Player user)
                return rollCombatDie(user, die, rollEffects, null, attacker);
            return rollCombatDieFor(defender, die, attacker, false, rollEffects, null);
        } else {
            roll = rollDice(6);
        }
        return com.merlinkitsune.astral_dice.item.chip.SensorChipItem.reduceTargetDice(attacker, defender, roll);
    }

    private static WeaponEnhancement combatEnhancement(ItemStack die) {
        return die.isEmpty() ? null : ModDataComponents.WEAPON_ENHANCEMENT.getOrDefault(die, null);
    }

    private static int settleExtraAttackDamage(LivingEntity attacker, LivingEntity target,
                                                DiceCombatContext ctx, double statusBonus) {
        if (target.level().isClientSide()) return 0;
        double damage = statusBonus + DiceCombatModifiers.extraDamageOf(ctx);
        if (!(damage > 0.0)) return 0;
        float amount = (float) Math.min(damage, Float.MAX_VALUE);
        int savedInvulnerable = target.invulnerableTime;
        beginAoe();
        try {
            // Forge 的外层近战会暂存吸收值，嵌套命中使用真实吸收余额。
            withPhantomPeeled(target, () -> {
                var source = ModDamageTypes.extraDamage(target.level(), attacker);
                if (DamageRuleRegistry.needsDefaultCooldownBypass(source)) target.invulnerableTime = 0;
                float beforeExtra = target.getHealth() + target.getAbsorptionAmount();
                target.hurt(source, amount);
                if (target.getHealth() + target.getAbsorptionAmount() < beforeExtra) {
                    if (ctx == null) {
                        var chase = Attempt.find(attacker, "chaseHits");
                        if (chase != null && chase.matches(target)) {
                            chase.target = null;
                            if (chase.targets.add(target.getUUID()) && chase.targets.size() >= 3)
                                Adv.pair(attacker, Adv.online(attacker, chase.source), "h46");
                        }
                    }
                }
            });
        } finally {
            target.invulnerableTime = savedInvulnerable;
            endAoe();
        }
        // 公共结算回调仍以整数记录追加值，实际命中保留小数。
        return (int) damage;
    }

    // === 生物近战攻击:独立骰战结算 ===
    // 与玩家攻击路径的差异:
    //   · 攻击方是生物 ⇒ 无玩家上下文(DiceCombatContext 要求 Player 攻击者),故不走攻击修饰器链;
    //   · 赐福:普通生物不触发;**骰战参与者**(经 DiceCombatParticipants 注册)在满足
    //     「攻击方带骰 && 未持有赐福 && isBlessingTarget」时给**自己**上赐福;
    //   · 对骰成立条件:目标带骰(照旧) ∪ 参与者攻击方带骰;参与者掷自己的骰(非玩家恒 1d6),
    //     目标带骰则目标掷防御骰。
    // 攻击力 = 生物初始攻击力(敌对 4 / 中立 3 / 被动 0 / 友好 0)
    //        + 生物自身基础攻击属性 + 生物骰点与牌点 + 命中附魔和联动加成
    // 防御力 = 玩家防御力公式 + 玩家防御骰点 + 战斗牌点数
    // 骰战的攻防差最低为 1，普通近战最低为 0。后续减伤可将伤害降至 0。
    // 不要重复叠加 event.getAmount()。
    //    1.20.1 的 LivingDamageEvent 在 actuallyHurt 内、护甲 → 抗性 → 保护三步减免**之后**派发 ⇒
    //    该值当加项用等于①护甲被计入两次、②抗性/保护经它泄漏进攻击项 —— 属结构性缺陷,非取舍。
    //    抗性和保护附魔作用于攻防差。正向外部状态增量走额外伤害段。
    private static void resolveMobMeleeAttack(DamageRuleRegistry.Hit hit, LivingEntity target, LivingDamageEvent event,
                                               DamageSource source, double victimFactor, ForgeMeleeSettlement.Snapshot meleeSnapshot) {
        LivingEntity mob = hit.meleeAttacker();
        boolean attackerUsesEquipment = hit.attackerUsesEquipment();
        ItemStack equippedDie = hit.attackerDie();
        // Incoming callbacks may spend a card in a nested attack. Read the selected die again at settlement.
        ItemStack attackerDie = equippedDie.copy();
        boolean hasAttackDie = !attackerDie.isEmpty();
        boolean opposed = hit.isDiceBattle();
        boolean defenderUsesEquipment = hit.defenderUsesEquipment();
        ItemStack equippedDefenderDie = opposed ? findEquippedDefenseDie(target, defenderUsesEquipment) : ItemStack.EMPTY;
        boolean mobFenSplash = false;
        if (opposed && hasAttackDie && !mob.level().isClientSide()
                && !mob.hasEffect(ModEffects.DICE_BLESSING.get()) && isBlessingTarget(target, mob)) {
            if (mob.addEffect(new MobEffectInstance(ModEffects.DICE_BLESSING.get(),
                    AstralGameplayConstants.DICE_BLESSING_DURATION_TICKS, 0, false, false, true))) {
                mobFenSplash = SignHookDispatcher.fireBlessingTriggered(mob);
                SignHookDispatcher.fireDiceBlessingTriggered(mob);
                attackerDie = equippedDie.copy();
            }
        }
        int mobRoll = opposed ? battleAttackRoll(hit, target, equippedDefenderDie) : 0;
        hit.commitRollEffects();
        if (opposed && hasAttackDie && !mob.level().isClientSide()) {
            if (com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem.tryClaimDiceJudgment(mob)) {
                SignHookDispatcher.fireDiceJudgmentRoll(mob, hit.paidSix() ? 4 : mobRoll);
            }
            SignHookDispatcher.fireDiceRollResult(mob, hit.paidSix() ? 4 : mobRoll);
            if (mobRoll == 6 && !hit.paidSix() && SignEquipCheck.isEquipped(mob, ModItems.HAIQING_SIGN.get())) {
                com.merlinkitsune.astral_dice.item.sign.HaiqingSignItem.giveCoins(mob, 6);
            }
        }
        WeaponEnhancement attackerEnh = null;
        DiceCombatContext attackContext = null;
        if (opposed && attackerUsesEquipment) {
            if (hasAttackDie) {
                attackerEnh = attackEnhancement(mob, equippedDie);
                DiceCurioItem.refreshChipSlotCountForEntity(mob);
            }
            WeaponEnhancement enhancement = attackerEnh != null ? attackerEnh : WeaponEnhancement.EMPTY;
            attackContext = new DiceCombatContext(mob, target, null, mobRoll, attackerDie, enhancement,
                    false, false, enhancement.starLevel(), 0);
            attackContext.appealBoost = hit.paidSix();
        }
        double fixed = DiceCombatModifiers.builtinAttackPower(attackContext,
                DiceCombatModifiers.investigationAttackPower(mob, target));

        // The pre-armor amount also supports creatures that supply damage without an attack attribute.
        AttributeInstance mobAttackAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        boolean attrless = mobAttackAttr == null;
        double attackPoints = meleeSnapshot.rawDamage();
        double attackBonus = 0.0;
        double statusBonus = 0.0;
        double criticalMultiplier = hit.apothicCriticalMultiplier();
        if (opposed && !attrless) {
            var attackAttribute = DiceCombatModifiers.diceAttackAttribute(mob, mobAttackAttr, hit.weapon());
            statusBonus = attackAttribute.statusBonus();
            attackPoints = fixed + attackAttribute.astral()
                    + com.merlinkitsune.starengine.combat.TargetBattleStats.baseAttack(mob) + attackAttribute.base();
            attackBonus = enchantDamageBonus(hit.weapon().stack(), target);
        } else if (Double.isFinite(hit.nativeFixedAttack()) && !attrless) {
            // 破隐等入站效果可改变本击固定攻击。只补差值，不能再加一次出手时的增益。
            double current = DiceCombatModifiers.plainAttackAttribute(mob, mobAttackAttr, hit.weapon()).astral();
            attackPoints += fixed + current - hit.nativeFixedAttack();
        } else if (attrless) {
            attackPoints += fixed + DiceCombatModifiers.statusAttackPower(mob);
        } else {
            // Keep damage supplied directly by the creature and replace only its native attack contribution.
            attackPoints += fixed;
            // 原生普通近战在进入 hurt 前已扣过武器，不能从入站值再扣一次。
            var attackAttribute = DiceCombatModifiers.plainAttackAttribute(mob, mobAttackAttr,
                    DiceCombatModifiers.WeaponSnapshot.EMPTY);
            if (attackAttribute.astral() != 0.0) {
                attackPoints += attackAttribute.total() - mobAttackAttr.getValue();
            }
        }
        CombatStatContext statContext = new CombatStatContext(mob, target, source, false);
        if (opposed) {
            attackPoints = applyAttackStatModifiers(attackContext, statContext, attackPoints);
            attackBonus += MeleeCombatRules.apothicCriticalBonus(attackPoints, criticalMultiplier);
        }
        double mobAttack = attackPoints + attackBonus + mobRoll;
        double defense;
        if (opposed) {
            mobAttack += com.merlinkitsune.astral_dice.item.sign.GeminiSkill.prepare(mob, hit, mobRoll);
            mobAttack = finishDiceAttack(attackContext, statContext, mobAttack, 1.0);
            var defenseContext = attackContext != null ? attackContext : new DiceCombatContext(
                    mob, target, null, mobRoll, ItemStack.EMPTY, WeaponEnhancement.EMPTY, false, false, 0, 0);
            // 嵌套命中可能在攻击钩子中消耗防御牌。骰子已经选定，牌的耐久从实际栈读取。
            int defenseRoll = battleDefenseRoll(hit, target, equippedDefenderDie);
            hit.commitRollEffects();
            defense = diceDefensePower(defenseContext, statContext, defenseRoll, equippedDefenderDie.copy(),
                    combatEnhancement(equippedDefenderDie));
        } else {
            defense = CombatStatHooks.apply(statContext, CombatStat.DEFENSE, CombatStatStage.BASE,
                    baseMeleeDefense(source, target, 0));
            defense = finishDefenseStat(statContext, defense);
        }
        float finalDmg = (float) (opposed
                ? MeleeCombatRules.diceBattleDamage(mobAttack, defense, DiceCombatModifiers.defendedChipDamage(attackContext))
                : MeleeCombatRules.damage(mobAttack, defense));
        finalDmg *= com.merlinkitsune.starengine.combat.VanillaMitigation.magicAbsorbFactor(
                resistanceAmplifierOf(target), protectionPointsOf(target, source));
        // 生物近战路径漏了「目标身上有标记 ⇒ +1」 —— 判定与玩家路径同口径
        //   (本文件玩家分支的 if (MarkManager.getLevel(target) > 0) finalDmg += 1)。
        //   位置也与玩家路径对齐:**victimFactor 之前**,故这个 +1 同样会被「同一伤害实例」的倍率放大
        //   (玩家路径的 +1 还会再过 EXTERNAL_DAMAGE_FACTORS;生物攻击者没有外部因子来源)。
        // 标记对所有伤害类型生效(对抗与非对抗近战均在 finalDmg > 0 时 +1)。
        if (finalDmg > 0 && MarkManager.getLevel(target) > 0) {
            finalDmg += 1;
        }
        finalDmg += DiceCombatModifiers.markedTargetDamageBonus(target, source)
                + DiceCombatModifiers.concealmentMarkDamageBonus(target, source);
        finalDmg *= (float) victimFactor;
        if (opposed && com.merlinkitsune.astral_dice.item.sign.LinglingSignManager.isEquipped(mob)
                && com.merlinkitsune.astral_dice.item.sign.LinglingSignManager.isTrackedByAny(target)) {
            finalDmg += com.merlinkitsune.astral_dice.item.sign.LinglingSignManager.TRACKED_TARGET_BONUS_DAMAGE;
        }
        finalDmg = (float) applyMeleeWeakMark(finalDmg, target, mob);
        finalDmg *= hit.firstCurseMultiplier();
        finalDmg = DamageRuleRegistry.reduce(target, source, finalDmg);
        float mobLanding = settleDiceDamage(target, event, finalDmg, meleeSnapshot);
        DamageNumberAggregator.tag(target, source, DamageNumberAggregator.Group.ATTACK);
        if (!opposed) {
            return;
        }
        int g6ExtraSettled = settleExtraAttackDamage(mob, target, attackContext, statusBonus);
        if (!mob.level().isClientSide()) {
            SignHookDispatcher.fireDragonRoar(mob, target);
        }
        // 防御牌耐久只在骰战中扣除。
        DefenseCards.wear(target, equippedDefenderDie);
        if (mobFenSplash && !mob.level().isClientSide()) {
            SignHookDispatcher.fireSplashCost(mob);
            settleFenSplash(mob, target, finalDmg, false);
        }
        if (!mob.level().isClientSide() && attackContext != null && attackerEnh != null && !attackerEnh.appliedStones().isEmpty()) {
            consumeAttackCardDurabilityOnce(mob, equippedDie, attackerEnh, true);
        }

        CombatResolutionListeners.fire(new CombatResolutionView(mob, target, finalDmg, mobLanding,
                g6ExtraSettled, attackerDie, attackContext == null || attackContext.enhancement == null ? 0 : attackContext.enhancement.starLevel()));
    }

    private static void settleFenSplash(LivingEntity caster, LivingEntity target, double finalDmg, boolean trackTrial) {
        int[] secondary = {0};
        beginAoe();
        try {
            // 下限取立牌常量(5 点),高于全局"按比例不足 1 时按 1 计"的兜底
            float splashDmg = (float) Math.max(
                    com.merlinkitsune.astral_dice.item.sign.FenSignItem.SPLASH_DAMAGE_MIN,
                    finalDmg * com.merlinkitsune.astral_dice.item.sign.FenSignItem.SPLASH_RATIO);
            var splashVictims = RadiusTargets.find(target.level(), LivingEntity.class, target.position(),
                    com.merlinkitsune.astral_dice.item.sign.FenSignItem.SPLASH_RANGE,
                    e -> isSplashTarget(e, caster, target));
            if (!splashVictims.isEmpty()) {
                // 技能伤害保留立牌佩戴者的击杀归属。
                var splashSource = com.merlinkitsune.astral_dice.damage.ModDamageTypes.skillDamage(
                        target.level(), caster);
                Player trialOwner = trackTrial && caster instanceof Player p ? p : null;
                for (var victim : splashVictims) {
                    // 主目标保留外层计时器，能否命中由溅射来源的无敌帧规则判定。
                    boolean isMainTarget = victim == target;
                    int savedInvulnerable = isMainTarget ? victim.invulnerableTime : 0;
                    try {
                        // 主目标此刻的吸收里含幻影 H，溅射在真实余额上结算；其余目标为 no-op。
                        withPhantomPeeled(victim, () -> {
                            DamageNumberAggregator.tag(victim, splashSource,
                                    DamageNumberAggregator.Group.SPELL);
                            float before = victim.getHealth() + victim.getAbsorptionAmount();
                            victim.hurt(splashSource, splashDmg);
                            if (trialOwner != null && !isMainTarget
                                    && victim.getHealth() + victim.getAbsorptionAmount() < before
                                    && ++secondary[0] == 2) {
                                Adv.award(trialOwner, "h41");
                            }
                        });
                    } finally {
                        if (isMainTarget) victim.invulnerableTime = savedInvulnerable;
                    }
                }
                // 爆炸视觉效果:只发粒子与音效,不改动世界(不破坏方块)
                if (target.level() instanceof ServerLevel serverLevel) {
                    double ex = target.getX();
                    double ey = target.getY(0.5);
                    double ez = target.getZ();
                    serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,
                            ex, ey, ez, 1, 0.0, 0.0, 0.0, 0.0);
                    serverLevel.playSound(null, ex, ey, ez, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                            net.minecraft.sounds.SoundSource.BLOCKS, 4.0F,
                            (1.0F + (serverLevel.random.nextFloat() - serverLevel.random.nextFloat()) * 0.2F) * 0.7F);
                }
            }
        } finally {
            endAoe();
        }
    }

    public static void settleDescentFollowUp(LivingEntity target, DamageSource source) {
        if (!target.isAlive() || isInternalAoe() || isInCounterChain()
                || !(source.getEntity() instanceof LivingEntity attacker)
                || !attacker.hasEffect(ModEffects.TERU_DESCENT.get())
                || (!DamageRuleRegistry.isMelee(source)
                    && !(source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile))) return;
        int damage = com.merlinkitsune.astral_dice.item.sign.TeruSignItem.descendChaseDamage(attacker, target);
        settleExtraAttackDamage(attacker, target, null, damage);
    }

    // ============================================================================================
    // 原版伤害修饰器接入(2026-09-26 裁决:方案 A + 分拆暴击 + 冷却 + 附魔 + 抗性/保护通道)
    // ⚠️ 1.20.1 与 NeoForge 两线**不得互抄**:本侧附魔加伤是**绝对量**(getDamageBonus)、
    //    保护点数取 int 重载(传 armorSlots),且事件为单类 LivingDamageEvent。
    // ============================================================================================

    /**
     * 武器附魔带来的**附加伤害**（原版 {@code Player#attack} 的 {@code f1} 与
     * {@code Mob#doHurtTarget} 里的同名项）。
     *
     * <p>1.20.1 的口径是**绝对量**（{@code EnchantmentHelper.getDamageBonus(ItemStack, MobType)}），
     * 不是「附魔后总值 − 属性值」的增量 —— 与 NeoForge 两线的 {@code modifyDamage} 链不同签名，
     * 但数值等价（锋利 V 均为 +3）。
     *
     * @return 附魔加伤（玩家与生物共用）；调用方需按源码 {@code f1 *= f2} 自行乘一次冷却系数
     */
    private static double enchantDamageBonus(ItemStack weapon, Entity target) {
        net.minecraft.world.entity.MobType mobType = target instanceof LivingEntity living
                ? living.getMobType()
                : net.minecraft.world.entity.MobType.UNDEFINED;
        return net.minecraft.world.item.enchantment.EnchantmentHelper
                .getDamageBonus(weapon, mobType);
    }

    /**
     * 上述临时抵消修饰器的 id(仅在单次求值内存在,取值后立即移除)。
     * 1.20.1 的属性修饰器以 UUID 标识;此处的取值按固定字符串派生,
     * 独立于任何真实筹码,避免与玩家属性上既有修饰器撞 id
     * (撞 id 会让 {@code addTransientModifier} 抛
     * {@code IllegalArgumentException: Modifier is already applied on this attribute!})。
     */
    private static final UUID COOLDOWN_PROBE_ID = UUID.nameUUIDFromBytes(
            "astral_dice:dice_battle_cooldown_probe".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    /**
     * 骰战攻击冷却系数所用的 {@code getAttackStrengthScale(0.5F)} —— **已扣除「永动机」筹码的攻击速度贡献**。
     *
     * <p><b>为什么需要它(2026-10-15 修复的副作用)</b>:永动机以 {@code ATTACK_SPEED} 的
     * {@code MULTIPLY_TOTAL = 1.0}(属性终值 ×2)实现「原版近战攻击冷却 -50%」。原版蓄力系数
     * {@code 0.2 + f2²·0.8} 只应反映**蓄力程度**,而攻速 ×2 会让**同一真实点击节奏**下的 f2 变大
     * ⇒ 骰战基础段被这条修饰器顺带抬高(不只是挥得更快)。本方法把该修饰器的贡献临时扣除,
     * 用**等价于「未装备永动机」的攻击速度**去求同一个原版公式 ⇒ 骰战系数只随真实蓄力时长变化。
     *
     * <p><b>为什么不按比例换算({@code f2 × AS'/AS})</b>:原版
     * {@code getCurrentItemAttackStrengthDelay() = 20 / 攻击速度}(1.20.1 {@code Player.java:2004-2005})、
     * {@code getAttackStrengthScale} 对 {@code (ticker + 0.5) / delay} 取 clamp(同文件 2011-2012),
     * 而 {@code attackStrengthTicker} 在 {@code Player#tick} 里**无上限自增**、只在 {@code attack()}
     * 末尾清零(同文件 275 / 1274;1.21.1 同构)⇒ 一旦 f2 被 clamp 到 1
     * (很常见:真实点击间隔 ≥ 芯片冷却时长),ticker 信息已丢失,比例换算法只能给出
     * 「等效值下限 0.5」的错误结果(等价于把永动机变成纯负收益)。故这里改为**在真实属性实例上
     * 临时叠加一个抵消修饰器**({@code MULTIPLY_TOTAL = 1/(1+a) − 1}),让原版公式自己算出
     * 精确等价值,再用 {@code finally} 立刻移除、不留残留。
     *
     * <p>未装备永动机(属性实例上没有这条修饰器)时直接返回原版取值,零副作用。
     *
     * @return 扣除永动机攻击速度贡献后的 {@code getAttackStrengthScale(0.5F)};该值同时供
     *         基础攻击、暴击门槛与附魔加伤使用
     */
    private static float diceBattleAttackStrengthScale(Player player) {
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed == null) {
            return player.getAttackStrengthScale(0.5F);
        }
        AttributeModifier chipModifier = speed.getModifier(PerpetualMotionChipItem.attackSpeedModifierId());
        if (chipModifier == null) {
            return player.getAttackStrengthScale(0.5F);
        }
        // 抵消项:把「本修饰器带来的 ×2」再乘回 1/2 ⇒ 属性终值 × (1 + counter) = 未装备永动机时的终值
        double factor = 1.0D + chipModifier.getAmount();
        if (factor <= 0.0D) {
            return player.getAttackStrengthScale(0.5F);
        }
        double counter = 1.0D / factor - 1.0D;
        if (counter == 0.0D) {
            return player.getAttackStrengthScale(0.5F);
        }
        if (speed.getModifier(COOLDOWN_PROBE_ID) != null) {
            speed.removeModifier(COOLDOWN_PROBE_ID);
        }
        speed.addTransientModifier(new AttributeModifier(COOLDOWN_PROBE_ID,
                "astral_dice:dice_battle_cooldown_probe", counter,
                AttributeModifier.Operation.MULTIPLY_TOTAL));
        try {
            return player.getAttackStrengthScale(0.5F);
        } finally {
            speed.removeModifier(COOLDOWN_PROBE_ID);
        }
    }

    /** 普通近战结算使用的原版暴击条件。 */
    private static boolean isVanillaCriticalHit(Player attacker, Entity target, float attackCooldown) {
        return attackCooldown > 0.9F
                && attacker.fallDistance > 0.0F
                && !attacker.onGround()
                && !attacker.onClimbable()
                && !attacker.isInWater()
                && !attacker.hasEffect(MobEffects.BLINDNESS)
                && !attacker.isPassenger()
                && target instanceof LivingEntity
                && !attacker.isSprinting();
    }

    /** 受击方「抗性提升」效果的 amplifier（未持有该效果时返回 {@code null}）。 */
    private static Integer resistanceAmplifierOf(LivingEntity victim) {
        MobEffectInstance effect = victim.getEffect(MobEffects.DAMAGE_RESISTANCE);
        return effect == null ? null : effect.getAmplifier();
    }

    /** 受击方护甲上的**保护附魔**点数（1.20.1 为 {@code int} 重载：传 {@code getArmorSlots()}）。 */
    private static float protectionPointsOf(LivingEntity victim, DamageSource source) {
        return net.minecraft.world.item.enchantment.EnchantmentHelper
                .getDamageProtection(victim.getArmorSlots(), source)
                + SignLevelSixEnchantments.extraFireProtection(victim, source);
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.isCanceled()) return;
        // 肉弹战车立牌「嘲讽」:带嘲讽的目标只能攻击施加嘲讽的佩戴者
        var tauntSource = ModAttachments.getPandamanTauntSource(event.getEntity());
        if (event.getEntity().hasEffect(ModEffects.PANDAMAN_TAUNT.get()) && tauntSource.isPresent()) {
            if (event.getEntity().level() instanceof ServerLevel serverLevel
                    && serverLevel.getEntity(tauntSource.get()) instanceof LivingEntity taunter
                    && PandamanSignItem.isEquipped(taunter) && taunter.isAlive() && !taunter.isRemoved()) {
                event.setNewTarget(taunter);
                return;
            }
        }
        var newTarget = event.getNewTarget();
        // 骇客立牌完全隐身:绝对禁止生物将其设为索敌目标
        if (newTarget != null && !newTarget.level().isClientSide() && NancyLuSignItem.isHidden(newTarget)) {
            event.setCanceled(true);
            return;
        }
        // 尚未攻击时，隐匿阻止生物索敌。
        if (newTarget != null && !newTarget.level().isClientSide()
                && com.merlinkitsune.astral_dice.effect.ConcealmentEffect.blocksMobTargeting(newTarget)) {
            event.setCanceled(true);
            return;
        }
        // 暗影突袭(R5): 命中敌对生物后的 3 秒内阻止其重新索敌(每个目标仅触发一次)。
        if (newTarget != null && !newTarget.level().isClientSide()
                && ShadowStrikeRules.isTargetingSuppressed(event.getEntity(), newTarget)) {
            event.setCanceled(true);
        }
    }

    private static long blessingTicksLeft(Player player) {
        var timers = ModAttachments.EFFECT_TIMER_ENDS.get(player);
        var timer = timers == null ? null : timers.get(ModEffects.DICE_BLESSING.getId().toString());
        return timer == null ? 0L : Math.max(1L, timer.endTick() - player.level().getGameTime());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDiceBlessingAdded(MobEffectEvent.Added event) {
        LivingEntity holder = event.getEntity();
        if (holder.level().isClientSide() || event.getOldEffectInstance() != null) return;
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.getEffect() != ModEffects.DICE_BLESSING.get()) return;
        if (holder instanceof Player wearer) {
            // 守卫校正的是同一轮赐福，不能重开计数。
            long remaining = blessingTicksLeft(wearer);
            if (remaining > 0 && effect.getDuration() == remaining) return;
            BlessingEnd.begin(wearer);
            com.merlinkitsune.astral_dice.research.ResearchCombat.startBlessing(wearer);
            BattleChipItem.onBlessing(wearer);
        } else if (DiceCombatParticipants.isParticipant(holder)) {
            BattleChipItem.onActorBlessing(holder);
        }
        ItemStack dice = findEquippedDie(holder);
        if (dice.isEmpty()) return;
        WeaponEnhancement enhancement = DiceLoadoutAccess.enhancement(dice);
        WeaponEnhancement activated = enhancement.activateDeferredCards();
        if (activated != enhancement) {
            DiceLoadoutAccess.setEnhancement(dice, activated);
        }
    }

    @SubscribeEvent
    public static void onDiceBlessingExpired(MobEffectEvent.Expired event) {
        LivingEntity holder = event.getEntity();
        if (holder.level().isClientSide()) return;
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.getEffect() == null
                || effect.getEffect() != ModEffects.DICE_BLESSING.get()) {
            return;
        }

        if (!(holder instanceof Player player)) {
            if (DiceCombatParticipants.isParticipant(holder)) BattleChipItem.endBlessing(holder);
            SignHookDispatcher.fireDiceBlessingEnded(holder);
            return;
        }
        long remaining = blessingTicksLeft(player);
        if (!BlessingEnd.firstSettlement(player, remaining)) {
            if (remaining > 1 && event.isCancelable()) event.setCanceled(true);
            return;
        }

        // 赐福结束:重置防御牌消耗标记
        ModAttachments.setDefenseCardConsumedThisBlessing(player, false);

        // 星币锤筹码:赐福结束清除本次攻击加成
        BattleChipItem.endBlessing(player);
        com.merlinkitsune.astral_dice.item.chip.StarCoinHammerChipItem.onBlessingEnd(player);
        // 银行卡-用不完:赐福结束后使自身及团队所有成员获得 3 星币(死亡清场等已死亡时不发放)
        com.merlinkitsune.astral_dice.item.chip.BankCardUnlimitedChipItem.onBlessingEnd(player);
        // 大碗炖肉筹码:赐福结束后,16 格范围内所有友方目标 +1 治愈并恢复 2 点生命值
        com.merlinkitsune.astral_dice.item.chip.BigBowlStewChipItem.onBlessingEnd(player);
        // 石中剑-传说:赐福结束 → 自身状态层数 × 2 的魔法伤害(24 格内敌对目标,最低 4)
        com.merlinkitsune.astral_dice.item.chip.SwordInStoneLegendaryChipItem.onBlessingEnd(player);
        // 骇客立牌:赐福结束刷新被动(攻击/防御,覆盖旧类型);
        // 蛟龙立牌(mamushi):赐福结束清除撕咬加成锁存(立牌 tick 另有"无赐福且锁存为真 ⇒ 清"的兜底)。
        // 两者统一走立牌钩子分发(按玩家当前装备的立牌 instanceof 派发,新增立牌无需改本文件)。
        SignHookDispatcher.fireDiceBlessingEnded(player);
        // 精密技巧和推理时间各自按效果的计时器衰减，见 onPassiveStackExpired。
        // 风水师立牌(zhao)的「白泽赐福」两分支收尾**不在这里**,也**不**订阅本 Expired 事件:
        // 判定入口 = 玩家级 tick 的下降沿(ZhaoSignItem#tickBlessing,由 PlayerTickEvents 每 tick 驱动;
        // 规格 §4.4 冻结口径)。理由:Expired 在"效果被外力移除 / 死亡 / 重连清场"时不触发会漏掉结束,
        // 且与下降沿同时订阅会重复消费 skip 计数。本处理器对骰神赐福自身的语义保持原样。

        BlessingEnd.queueCharges(player, findEquippedDie(player));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void grantChargeCards(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide()) {
            BlessingEnd.grantPending(event.player);
        }
    }

    /**
     * 待办的「精密技巧 / 推理时间」自然到期减层,下一 tick 服务端 tick 末尾统一执行。
     *
     * <p>⚠️ <b>为什么必须在下一 tick 执行</b>:{@code MobEffectEvent.Expired} 在
     * {@code LivingEntity#tickEffects} 的 {@code iterator.remove()} <b>之前</b>发出 —— 此刻处理器若
     * 新增/移除任何效果,就会结构性修改正在被 for-each 遍历的 {@code activeEffects}
     * ⇒ {@code iterator.remove()} 抛 {@link java.util.ConcurrentModificationException},
     * 而原版把它 {@code catch (ConcurrentModificationException) {}} <b>静默吞掉</b>
     * ⇒ <b>该效果本拍不被移除</b>,且其 duration 已为 0 ⇒ 下一拍 {@code tick()} 直接返回 false
     * ⇒ {@code Expired} <b>再发一次</b> ⇒ 减层被逐拍重放,直到「不再改 map」为止。
     *
     * <p>两条减层的补写实现都必然「先 removeEffect 再 addEffect」(原版 {@code MobEffectInstance#update}
     * 只接受更高的 amplifier)⇒ 必然命中上述陷阱。范式同 {@code MarkManager#PENDING_DECAY}。
     */
    private record PassiveDecay(LivingEntity player, boolean sherry, int expiredAmplifier) {
    }

    private static final List<PassiveDecay> PASSIVE_DECAY_PENDING = new ArrayList<>();

    /** 同刻获得新层数时，先合入已经到期的效果剩下的层数。 */
    public static int takePendingWeaknessRevealStacks(LivingEntity player) {
        for (var it = PASSIVE_DECAY_PENDING.iterator(); it.hasNext();) {
            PassiveDecay decay = it.next();
            if (decay.player() == player && !decay.sherry()) {
                it.remove();
                return decay.expiredAmplifier();
            }
        }
        return 0;
    }

    public static void cancelWeaknessRevealDecay(LivingEntity player) {
        PASSIVE_DECAY_PENDING.removeIf(decay -> decay.player() == player && !decay.sherry());
    }

    /**
     * 「精密技巧」/「推理时间」效果<b>自然到期</b>时登记减层。
     *
     * 自然到期后减少 1 层，剩余层数按各效果的配置时长重新计时。
     */
    @SubscribeEvent
    public static void onPassiveStackExpired(MobEffectEvent.Expired event) {
        LivingEntity player = event.getEntity();
        if (player.level().isClientSide()) return;
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.getEffect() == null) return;
        net.minecraft.world.effect.MobEffect type = effect.getEffect();
        boolean sherry;
        if (type == ModEffects.SHERRY_REASONING.get()) {
            sherry = true;
        } else if (type == ModEffects.WEAKNESS_REVEAL.get()) {
            sherry = false;
        } else {
            return;
        }
        PASSIVE_DECAY_PENDING.add(new PassiveDecay(player, sherry, effect.getAmplifier()));
    }

    /** 下一 tick 补写「精密技巧 / 推理时间」减 1 层(见 {@link #onPassiveStackExpired} 注释)。 */
    @SubscribeEvent
    public static void onPassiveStackDecay(TickEvent.ServerTickEvent event) {
        if (PASSIVE_DECAY_PENDING.isEmpty()) return;
        List<PassiveDecay> pending = new ArrayList<>(PASSIVE_DECAY_PENDING);
        PASSIVE_DECAY_PENDING.clear();
        for (PassiveDecay decay : pending) {
            LivingEntity player = decay.player();
            if (player == null || player.isRemoved() || !player.isAlive()) continue;
            if (player.level().isClientSide()) continue;
            if (decay.sherry()) {
                // 「推理时间」层数真值在附件:到期前层数 = amplifier + 1 ⇒ 新层数 = amplifier
                com.merlinkitsune.astral_dice.item.sign.SherrySignItem
                        .setLayers(player, decay.expiredAmplifier());
            } else {
                // 「精密技巧」层数真值 = 效果实例本身:还有剩余层数时按更低层数重施加
                WeaknessRevealEffect.applyDecayed(player, decay.expiredAmplifier());
            }
        }
    }

    // 标记效果自然结束时:每分钟减少 1 层标记(层数>1 时重新施加并重置计时,否则标记消失)

    // 风水师立牌(zhao)「白泽赐福」的溢出治疗转攻击力**不在这里**:它由
    // ZhaoSignItem#onLivingHeal 自己挂在 Forge 的 LivingHealEvent 上(与 1.21.1 侧同一形状:
    // 处理逻辑与状态归立牌类所有,骰战类只保留"骰点定稿后发放符卡"这一处挂点)。

    /** 防止狂暴反噬派发的伤害事件再次触发自身。 */
    private static final ThreadLocal<Boolean> BERSERK_BACKLASH_APPLYING =
            ThreadLocal.withInitial(() -> Boolean.FALSE);

    // 狂暴每层在受击时单独追加 1 点不可削减伤害。
    // ⚠️ 该段登记 bypasses_armor/enchantments/resistance ⇒ 护甲/保护/抗性全跳过;
    //    并被 ChipDamageHandler 识别为「不可削减」⇒ 磨刀石 -2 与怪力侦探立牌 -N 也跳过;
    //    **保命**机制仍对这一段独立结算(安全气囊/不死图腾/末影骰子)。
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBerserkDamageTaken(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        // N7:内部波及(AOE 顺劈/溅射/法伤波及)**不触发**狂暴反噬。
        // 理由:它们都是「本次受击的派生物」而非新的受击事实 —— AOE 扫 N 个目标就会反向开 N 段反噬
        //       (审计 §2 不变量⑤:惩罚伤害只随真实受击发生,且必须走 hurt())。
        // 下面的 BERSERK_BACKLASH_APPLYING 重入闸门必须保留:反噬自己 hurt() 出来的
        //    unreducibleDamage **不在**上面的窗口里(故意如此,否则反噬会把自己吞掉),
        //    自递归只能靠 ThreadLocal 拦。
        if (isInternalAoe()) {
            return;
        }
        if (BERSERK_BACKLASH_APPLYING.get()) return;
        var berserk = target.getEffect(ModEffects.BERSERK.get());
        if (berserk == null) return;
        int extra = BerserkEffect.EXTRA_DAMAGE_TAKEN_PER_LEVEL
                * AstralGameplayConstants.stackedEffectLevel(berserk.getAmplifier());
        if (extra <= 0) return;
        BERSERK_BACKLASH_APPLYING.set(Boolean.TRUE);
        try {
            // 2026-10-27 批次F(P2-A 的同源第三点):本处理器 @LOW,排在 settle(NORMAL)**之后**、平台
            // :1684 **之前**,且 hurt 的正是同一个目标 ⇒ 不剥幻影 H 的话,这段反噬会被平台
            // :1669-1670 整段吞掉(与额外加伤 / 大当家溅射完全同一机制)。
            withPhantomPeeled(target, () -> target.hurt(com.merlinkitsune.astral_dice.damage.ModDamageTypes
                    .unreducibleDamage(target.level(), event.getSource().getEntity()), extra));
        } finally {
            BERSERK_BACKLASH_APPLYING.set(Boolean.FALSE);
        }
    }

    // 虚弱印记:目标受到任意伤害 +10%;攻击者拥有"命运的指引"效果时对带虚弱印记的目标额外 +20%
    /**
     * 骰战外部伤害影响因子:作用于骰神赐福最终伤害的乘算修饰器。
     * 附属内容/联动(如"命运的指引")可通过 {@link #registerDiceCombatFactor} 注册,
     * 按注册顺序依次作用于最终伤害;因子负责自行判断生效条件,不生效时原样返回。
     */
    @FunctionalInterface
    public interface DiceCombatFactor {
        double modify(Player attacker, LivingEntity target, double damage);
    }

    private static final List<DiceCombatFactor> EXTERNAL_DAMAGE_FACTORS = new ArrayList<>();

    // 注册骰战外部伤害影响因子(供附属内容/联动扩展)
    public static void registerDiceCombatFactor(DiceCombatFactor factor) {
        EXTERNAL_DAMAGE_FACTORS.add(factor);
    }

    static double externalDamageFactorSnapshot(Player attacker, LivingEntity target) {
        if (attacker == null || EXTERNAL_DAMAGE_FACTORS.isEmpty()) return 1.0D;
        double sample = 100.0D;
        double value = sample;
        for (DiceCombatFactor factor : EXTERNAL_DAMAGE_FACTORS) {
            value = factor.modify(attacker, target, value);
        }
        return !Double.isFinite(value) || value <= sample ? 1.0D : value / sample;
    }

    // 伤害放大须先于 ChipDamageHandler(安全气囊,LOWEST)执行,故用 LOW
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onWeakMarkDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (!target.hasEffect(ModEffects.WEAK_MARK.get())) return;
        if (isMeleeSettlementDamage(event.getSource(), target)) return;
        float multiplier = WEAK_MARK_DAMAGE_MULTIPLIER;
        if (event.getSource().getEntity() instanceof LivingEntity attacker2
                && FateGuidanceCardItem.isFateGuidanceActive(attacker2)) {
            multiplier += 0.20f;
        }
        event.setAmount(event.getAmount() * multiplier);
        // 2026-10-27 批次F(P2-B):本处理器 @LOW,若这一击由骰战 settle 写终值(吸收里含幻影 H),
        // 改了金额就必须同步重对齐吸收,否则平台 :1684 的扣减量 != H。无登记时是 no-op。
        compensateAbsorption(target, event.getAmount());
    }

    private static final TagKey<EntityType<?>> DICE_COMBATANT_TYPES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("astral_dice", "dice_combatants"));

    /** Called only from the native Mob melee invocation, before vanilla cooldown and incoming events. */
    public static float plainMobWeaponDamage(LivingEntity attacker, LivingEntity target, DamageSource source, float amount) {
        if (amount < 0 || !isEquipmentCombatant(attacker)
                || !(source instanceof DamageRuleRegistry.NativeMobSource nativeSource)) return amount;
        var hit = resolveMeleeHit(source, target);
        if (hit.meleeAttacker() != attacker) return amount;
        nativeSource.astralDice$prepareMobHit(target, hit);
        if (hit.isDiceBattle()) return amount;
        var instance = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
        if (instance == null) return amount;
        // Carry fixed bonuses through vanilla's zero-damage gate without replaying them after armor.
        var adjusted = DiceCombatModifiers.plainAttackAttribute(attacker, instance, hit.weapon());
        hit.recordNativeFixedAttack(adjusted.astral());
        double original = hit.weapon().stack().isEmpty() ? instance.getValue() : hit.weapon().originalAttack();
        return MeleeCombatRules.mobWeaponDamage(amount, original, adjusted.total());
    }

    // Real hits only. Read-only category queries must not probe attack speed or consume goals.
    public static DamageRuleRegistry.Hit beginHit(DamageSource source, LivingEntity target) {
        var hit = source instanceof DamageRuleRegistry.NativeMobSource nativeSource
                ? nativeSource.astralDice$mobHit(target, true) : null;
        if (hit == null) hit = resolveMeleeHit(source, target);
        if (hit.meleeAttacker() instanceof Player player) {
            hit.recordCharge(diceBattleAttackStrengthScale(player));
        }
        return CombatGoals.beginHit(hit);
    }

    public static DamageRuleRegistry.Hit classifyHit(DamageSource source, LivingEntity target) {
        var hit = source instanceof DamageRuleRegistry.NativeMobSource nativeSource
                ? nativeSource.astralDice$mobHit(target, false) : null;
        return hit != null ? hit : resolveMeleeHit(source, target);
    }

    private static DamageRuleRegistry.Hit resolveMeleeHit(DamageSource source, LivingEntity target) {
        return DamageRuleRegistry.resolveHit(source, target, DiceCombatEvents::isEquipmentCombatant,
                attacker -> isMeleeWeapon(attacker.getMainHandItem()), DiceCombatEvents::findEquippedDie);
    }

    private static DamageRuleRegistry.Hit damageHit(DamageSource source, LivingEntity target) {
        var hit = DamageRuleRegistry.currentHit(source, target);
        return hit == null ? classifyHit(source, target) : hit;
    }

    public static boolean isMeleeSettlementDamage(DamageSource source, LivingEntity target) {
        return damageHit(source, target).meleeAttacker() != null;
    }

    public static boolean isTaggedDiceCombatant(LivingEntity entity) {
        return entity != null && entity.getType().is(DICE_COMBATANT_TYPES);
    }

    public static boolean isEquipmentCombatant(LivingEntity entity) {
        return entity instanceof Player || isTaggedDiceCombatant(entity)
                || DiceCombatParticipants.isParticipant(entity);
    }

    private static ItemStack findCombatDie(LivingEntity entity) {
        return CurioSlotUtil.findFirstCurioMatching(entity, DiceCurioItem::isDiceItem);
    }

    static int dodgeCounterCards(ItemStack die) {
        WeaponEnhancement enhancement = combatEnhancement(die);
        if (enhancement == null) return 0;
        int count = 0;
        for (AppliedStone card : enhancement.appliedStones()) {
            if (CardRegistry.DODGE_COUNTER_TYPE.equals(card.type()) && card.uses() > 0) count++;
        }
        return count;
    }

    static ItemStack findEquippedDie(LivingEntity holder) {
        if (CompanionEquipment.merged(holder)) return CompanionEquipment.INSTANCE.loadout(holder).dice();
        return CuriosCompat.getCuriosInventory(holder)
                .flatMap(inventory -> inventory.findFirstCurio(DiceCurioItem::isDiceItem))
                .map(result -> result.stack())
                .orElse(ItemStack.EMPTY);
    }

    private static WeaponEnhancement attackEnhancement(LivingEntity attacker, ItemStack die) {
        WeaponEnhancement enhancement = combatEnhancement(die);
        if (enhancement == null || enhancement.appliedStones().isEmpty()
                || CurioSlotUtil.hasAnyCurioMatching(attacker, stack -> stack == die)) {
            return enhancement;
        }
        // The hit retains its chosen die and star level. Cards require the stack that supplied them to remain equipped.
        return new WeaponEnhancement(0, enhancement.maxCost(), 0, enhancement.maxDefenseCost(),
                enhancement.starLevel(), List.of());
    }

    public static boolean isDiceBattleSettledDamage(DamageSource source, LivingEntity target) {
        return damageHit(source, target).isDiceBattle();
    }

    // 玩家是否持有骰子(curio 骰子槽)
    public static boolean attackerHasDiceCurio(Player player) {
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(DiceCurioItem::isDiceItem).isPresent();
    }

    private static int rollDice(int max) {
        return ThreadLocalRandom.current().nextInt(1, max + 1);
    }

    /**
     * 玩家战斗骰(d1-6)统一掷骰入口(骰子槽位仅一个):
     * 佩戴诡异骰子 → 低点数(1-3)偏置;佩戴绯红骰子 → 高点数(4-6)偏置(掷出 1 时自伤 6 点);
     * 未佩戴特殊骰子 → 均匀分布。
     */
    private static int rawPlayerDie(ItemStack die) {
        if (die.is(ModItems.WEIRD_DICE.get())) return com.merlinkitsune.astral_dice.event.WeirdDiceHandler.rollWeightedD6();
        if (die.is(ModItems.CRIMSON_DICE.get())) return com.merlinkitsune.astral_dice.event.CrimsonDiceHandler.rollWeightedHighFaceD6();
        return rollDice(6);
    }

    private static int rollCombatDie(Player roller, ItemStack die, Consumer<Runnable> rollEffects,
                                     DamageRuleRegistry.Hit attack, LivingEntity incoming) {
        int raw = rawPlayerDie(die);
        boolean soup = BattleChipItem.equipped(roller, ModItems.PSYCHEDELIC_SEAFOOD_SOUP_CHIP);
        // 海鲜汤按原骰点锁定，跳过复议的重掷、个人计时和 Token 结算。
        int result = soup ? BattleChipItem.soupFace(raw)
                : com.merlinkitsune.astral_dice.item.sign.Permissions.appeal(roller, raw,
                () -> rawPlayerDie(die), r -> {
                    int adjusted = applyWeaknessRevealFloor(roller, r);
                    return com.merlinkitsune.astral_dice.item.chip.SensorChipItem.reduceTargetDice(incoming, roller, adjusted);
                }, attack);
        if (attack != null) {
            var goals = attack.goals();
            boolean untouched = attack.attackOrigin(-1) < 0;
            goals.soup = soup && untouched;
            goals.naturalOne = !soup && untouched && raw == 1 && result == 1;
            goals.floor = !soup && untouched && raw < 6 && result == 6
                    && WeaknessRevealEffect.getStacks(roller) >= 5 && MosesSignItem.isEquipped(roller);
        }
        if (raw == 1 && die.is(ModItems.CRIMSON_DICE.get()) && result == 1)
            rollEffects.accept(() -> com.merlinkitsune.astral_dice.event.CrimsonDiceHandler.applySelfDamageIfOne(roller, result));
        return result;
    }

    private static int applyWeaknessRevealFloor(LivingEntity player, int roll) {
        int stacks = WeaknessRevealEffect.getStacks(player);
        return stacks > 0 && MosesSignItem.isEquipped(player) ? Math.max(roll, WeaknessRevealEffect.minimumRoll(stacks)) : roll;
    }

    /**
     * 非玩家战斗骰统一入口：玩家沿用既有偏置链（诡异 / 绯红 / 枪匠立牌）；
     * 非玩家先掷均匀 1d6，再把结果交给 {@link DiceCombatAbilities} 的骰子能力决定是否改写
     * （内置诡异 / 绯红能力 + 第三方注册能力）。能力只能改骰点，不改结算。
     */
    private static int rollCombatDieFor(LivingEntity roller, ItemStack dieStack, LivingEntity opponent,
                                        boolean attackerSide, Consumer<Runnable> rollEffects,
                                        DamageRuleRegistry.Hit attack) {
        List<Runnable> deferred = new ArrayList<>(1);
        int raw = DiceCombatAbilities.applyRoll(
                new DiceCombatAbilities.RollContext(roller, dieStack, opponent, attackerSide, 6, rollDice(6), deferred::add));
        boolean soup = BattleChipItem.equipped(roller, ModItems.PSYCHEDELIC_SEAFOOD_SOUP_CHIP);
        int result;
        if (soup) {
            result = BattleChipItem.soupFace(raw);
        } else {
            result = com.merlinkitsune.astral_dice.item.sign.Permissions.appeal(roller, raw, () -> {
                deferred.clear();
                return DiceCombatAbilities.applyRoll(
                        new DiceCombatAbilities.RollContext(roller, dieStack, opponent, attackerSide, 6, rollDice(6), deferred::add));
            }, r -> {
                int floored = applyWeaknessRevealFloor(roller, r);
                return attackerSide ? floored
                        : com.merlinkitsune.astral_dice.item.chip.SensorChipItem.reduceTargetDice(opponent, roller, floored);
            }, attack);
        }
        if (result == 1 || raw != 1 || !dieStack.is(ModItems.CRIMSON_DICE.get())) {
            for (Runnable effect : deferred) rollEffects.accept(effect);
        }
        return result;
    }

    public static boolean isFirearmItem(ItemStack stack) {
        return DiceCombatWeapons.isFirearmItem(stack);
    }

    public static boolean isMeleeWeaponAttack(Player player) {
        return isMeleeWeaponAttack((LivingEntity) player);
    }

    public static boolean isMeleeWeaponAttack(LivingEntity holder) {
        return holder != null && isMeleeWeapon(holder.getMainHandItem());
    }

    // 只给已获准的武器分档。部分模组仅提供动作，未写入剑斧标签。
    static boolean hasSwordOrAxeAction(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.SwordItem
                || stack.canPerformAction(ToolActions.SWORD_SWEEP)
                || stack.canPerformAction(ToolActions.AXE_DIG);
    }

    private static boolean isMeleeWeapon(ItemStack held) {
        return DiceCombatWeapons.isMeleeWeapon(held, held != null && held.getItem() instanceof DiggerItem, stack -> {
            boolean tool = stack.is(ModTags.Items.DICE_COMBAT_TOOLS) || stack.getItem() instanceof DiggerItem;
            return tool && (stack.canPerformAction(ToolActions.SWORD_SWEEP)
                    || (stack.canPerformAction(ToolActions.AXE_DIG)
                            && stack.canPerformAction(ToolActions.PICKAXE_DIG)));
        });
    }

    /**
     * 「本次伤害是否来自**该玩家本人的近战武器攻击（骰战）**」——
     * 筹码侧「仅玩家自身攻击可触发」类判定的**唯一入口**（
     * 电磁炮不得由任意攻击、荆棘 / 反伤、宠物攻击触发）。
     *
     * <p>三条缺一不可：
     * <ol>
     *   <li>伤害的 <b>归属者</b>（{@code getEntity()}）与 <b>直接制造者</b>（{@code getDirectEntity()}）
     *       都必须是该玩家本人 ⇒ 排除宠物攻击（狼与车万女仆的攻击都走 {@code mob_attack}、
     *       来源是宠物实体本身）、弹射物（箭 / 三叉戟，直接制造者是弹射物实体）、
     *       以及一切没有来源实体的环境伤害；</li>
     *   <li>伤害类型必须是 <b>玩家攻击类型</b> ⇒ 排除「以玩家为归属、但并非玩家挥击」的伤害：
     *       荆棘附魔反伤（{@code minecraft:thorns} —— 其归属者正是被攻击的玩家本人，
     *       这正是旧判据漏掉的那条路径）、其它反伤机制，以及法术 / 技能 / 爆炸等各自独立的伤害类型；</li>
     *   <li>主手必须持有 <b>近战武器</b>（复用 {@link #isMeleeWeaponAttack(Player)}，与骰战结算同门槛）
     *       ⇒ 与「骰战」口径一致：能结算骰战的攻击才触发电磁炮。</li>
     * </ol>
     *
     * <p>⚠️ 本判据<b>故意不覆盖</b>「玩家以玩家身份伪造的其他攻击」（例如某模组用
     * {@code damageSources().playerAttack(owner)} 替宠物出刀）—— 那类伤害在伤害源层面与本尊攻击
     * 完全同形、无法区分；项目内既有的「技能类伤害」正是为避开该形态才另立
     * {@code astral_dice:skill_damage}（见 {@code SherryThrowManager} 注释）。
     */
    public static boolean isPlayerMeleeAttack(Player player, DamageSource source) {
        if (player == null || source == null) return false;
        // ① 归属者与直接制造者都必须是玩家本人
        if (source.getEntity() != player || source.getDirectEntity() != player) return false;
        // ② 伤害类型必须是「玩家攻击」类型
        if (!isPlayerAttackType(source)) return false;
        // ③ 与骰战结算同门槛:主手必须持有近战武器
        return isMeleeWeaponAttack(player);
    }

    /**
     * 本次伤害的类型是否为原版「玩家攻击」类型。
     * <p>⚠️ 平台差异：1.20.1 <b>没有</b> {@code DamageTypeTags.IS_PLAYER_ATTACK} 常量，且原版数据包
     * 本版也没有 {@code is_player_attack} 这个 tag 文件（已核 {@code client-extra} 的 24 个
     * {@code damage_type} tag 里没有它）⇒ 自建 TagKey 会恒空、判据永不成立；
     * 只能按具体类型判定。本版重锤 / 长枪尚不存在、玩家近战只有 {@code player_attack}，两者等价。
     */
    private static boolean isPlayerAttackType(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK);
    }

    /** No incidental hits on neutral bystanders. A valid direct hit may include the original target. */
    static boolean isSplashTarget(LivingEntity target, LivingEntity caster, LivingEntity direct) {
        if (caster instanceof Player player) return isSplashTarget(target, player, direct);
        if (!com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(caster, target)) return false;
        return PartyRelations.principalId(target) == null ? isBlessingTarget(target, caster)
                : target == direct || PartyRelations.isHostileTo(caster, target);
    }

    static boolean isSplashTarget(LivingEntity target, Player caster, LivingEntity direct) {
        if (!target.isAlive() || target.isSpectator() || target == caster) return false;
        java.util.UUID ownerId = PartyRelations.principalId(target);
        if (ownerId == null) return isBlessingTarget(target, caster);
        return TeamTargets.mayHarmPrincipal(caster, target, ownerId)
                && (target == direct || PartyRelations.isHostileTo(caster, target));
    }

    /** 注册生物与拥有者共用星之骰戏队伍关系。 */
    public static boolean isBlessingTarget(LivingEntity target, LivingEntity attacker) {
        if (PartyRelations.principalId(target) != null) {
            return !PartyRelations.isSameTeam(attacker, target);
        }
        if (HostileTargets.isHostile(target)) return true;
        if (target instanceof Mob targetMob) {
            // Boss 允许触发;其余生物仅在被激怒/正在攻击攻击者时允许
            if (com.merlinkitsune.starengine.item.BossEntityUtil.isBossEntity(target)) return true;
            return targetMob.getTarget() == attacker || targetMob.isAggressive();
        }
        // 被动/友好生物不允许触发骰神赐福(中立生物已在上面由 HostileTargets 计入)
        return false;
    }

    /**
     * 「本次伤害是否来自**敌对目标的攻击**」——玩家侧受击类效果的**唯一闸门**。
     *
     * <p>三条缺一不可:
     * <ol>
     *   <li>必须存在**实际攻击者**({@code source.getEntity()})⇒ 排除环境伤害(摔落 / 仙人掌 / 着火 /
     *       溺水 / 饥饿 / 虚空…)与无来源实体的厄运自伤;</li>
     *   <li>攻击者不得是自己 ⇒ 排除自伤;</li>
     *   <li>攻击者须对该玩家构成敌对目标 —— 走库的唯一入口
     *       {@link HostileTargets#isHostile(net.minecraft.world.entity.Entity, net.minecraft.world.entity.Entity)}
     *       的**两参重载**(敌对生物 ∪ 中立生物(宠物除外) ∪ 被激怒的可驯服动物 ∪ 消费方声明的实体
     *       ∪处于临时或固定敌对关系的玩家及其注册随从)。</li>
     * </ol>
     *
     * <p>在此之上再排除**本模组自身产出的惩罚类伤害类型**——
     * {@code ModDamageTypes.UNREDUCIBLE_DAMAGE}(狂暴反噬 / 事件牌惩罚)与 {@code ModDamageTypes.CARD_COST}
     * (「王之力」的使用代价)。这些伤害带着攻击者归属只为跳字与统计,**并不代表「被敌对目标打了」**:
     * 若不排除,同一次受击会因紧随其后的反噬**再触发一遍**受击被动(立牌 onHurt / BufferShield / Papara 回血)。
     *
     * <p>消费者:{@link SignHookDispatcher#fireHurtHooks}(立牌受击被动)、
     * {@code item/chip/BufferShieldChipItem#onHurt}、{@code item/sign/PaparaSignItem#settleBiteHeal}。
     * <p>不额外判 {@code amount > 0} —— 与本模组受击钩子的既有约定一致(该数值仅用于「是否受击」判定;
     * 闪避取消路径传入的是未减免的原始值)。
     */
    public static boolean isHostileAttack(Player player, DamageSource source) {
        return isHostileAttack((LivingEntity) player, source);
    }

    public static boolean isHostileAttack(LivingEntity victim, DamageSource source) {
        if (victim == null || source == null) return false;
        // 本模组**自身的惩罚类伤害**不算「敌对目标的攻击」。
        //   反噬(onBerserkDamageTaken)与事件牌惩罚(EventEffects#hurtAsEventCardPenalty)都走
        //   unreducible_damage、且攻击者归属 = 原攻击者;卡代价(card_cost)的攻击者恒为使用者本人
        //   (本已被下面 attacker == victim 拦掉,这里纳入只为让「惩罚类伤害」在闸门上**成文**)。
        //   不排除的后果:原击已触发过一次受击被动,反噬落在同一次受击流程里会**再触发一遍**;
        //   牌惩罚在 PvP 里也会被误算成「被人打了」。
        if (source.is(com.merlinkitsune.astral_dice.damage.ModDamageTypes.UNREDUCIBLE_DAMAGE)
                || source.is(com.merlinkitsune.astral_dice.damage.ModDamageTypes.CARD_COST)
                // 独立加伤(鹰眼瞄具或外部修饰)是**同一次攻击的第二段**伤害
                //   (嵌套 hurt,entity=攻击者、directEntity=null)。不排除会让受击被动一次攻击触发两次
                //   (立牌 onHurt / 缓冲盾牌回血 / 吸血鬼汲血)。
                || source.is(com.merlinkitsune.astral_dice.damage.ModDamageTypes.EXTRA_DAMAGE)) {
            return false;
        }
        if (!(source.getEntity() instanceof LivingEntity attacker)) return false;
        if (attacker == victim) return false;
        return PartyRelations.isHostileTo(victim, attacker);
    }

    // 试验假人(dummmmmmy)识别:实体注册 id 命名空间为 dummmmmmy,或类名包含 dummy(兼容不同版本/命名)。
    // 由本类 static 块注入给库的 combat/HostileTargets(ExtraHostileProbe)⇒ 该假人在**所有**
    // 「需要敌对目标」的判定里都算敌对(骰神赐福、法伤修饰符链、导弹/轨道类技能的波及选目标,以及
    // 目标选择器的可选中判定),不再是「骰神赐福」一处特例。参数取 Entity 是为满足 seam 签名
    // (库的判定入参是 Entity,不是 LivingEntity);null 返回 false。
    public static boolean isTrainingDummy(Entity target) {
        if (target == null) return false;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
        if ("dummmmmmy".equals(id.getNamespace())) return true;
        String name = target.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        return name.contains("dummy");
    }

    // 通用掷骰提示:自定义 actionbar(5s+1s淡出)显示骰点结果
    private static void notifyRoll(Player player, int roll) {
        if (player.level().isClientSide()) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        Component msg = Component.translatable("msg.astral_dice.dice_roll", roll).withStyle(ChatFormatting.YELLOW);
        ActionBars.send(serverPlayer, msg);
    }

    // === 闪避统一取消入口(必须在伤害判定最前置处"取消") ===
    // 为什么必须"取消"而不是"把伤害改成 0":
    //  - 派发点:Forge 的 LivingAttackEvent 由 ForgeHooks.onLivingAttack 在 LivingEntity.hurt
    //    的**第一条语句**派发(forge 47.4.10 LivingEntity.java:1089;玩家实体走 Player.hurt
    //    首行的 ForgeHooks.onPlayerAttack,Player.java:842),
    //    setCanceled(true) 后 hurt 直接 return false。
    //  - 只有在这一层取消,攻击方 Mob#doHurtTarget 才拿到 false(1.20.1 Mob.java:1455-1471),
    //    从而不再执行"命中后附加效果"。原版尸壳 Husk#doHurtTarget 为:
    //      boolean flag = super.doHurtTarget(entity);
    //      if (flag && this.getMainHandItem().isEmpty() && entity instanceof LivingEntity)
    //          ((LivingEntity)entity).addEffect(new MobEffectInstance(MobEffects.HUNGER, 140 * (int)f), this);
    //    (1.20.1 Husk.java:48-56)flag 为 false 时饥饿不会被施加。
    //  - 同时不产生受伤反馈:hurt 在赋值 invulnerableTime / hurtDuration / hurtTime、
    //    broadcastDamageEvent、markHurt、knockback、indicateDamage(ClientboundHurtAnimationPacket)、
    //    playHurtSound 之前就已经返回。
    // 旧实现只在伤害阶段 setAmount(0)(LivingDamageEvent 在 actuallyHurt 内派发,
    // LivingEntity.java:1680):此时 hurt 早已走完全部流程并返回 true,
    // 所以命中附加效果与红屏/晃动/受伤音效照旧发生。
    public static void applyDodgeCancel(LivingAttackEvent event) {
        if (event.isCanceled()) return;
        event.setCanceled(true);
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        float amount = event.getAmount();
        var hit = DamageRuleRegistry.currentHit(source, target);
        if (hit != null && hit.isDiceBattle() && hit.defenderUsesEquipment()
                && !isInCounterChain()) {
            ItemStack die = findEquippedDie(target);
            if (dodgeCounterCards(die) > 0 && earlyDodgeCanRewardCard(target, source, amount)) {
                DefenseCards.redeem(target, die);
            }
        }
        onDodgedAttack(target, source, amount);
    }

    private static boolean earlyDodgeCanRewardCard(LivingEntity target, DamageSource source, float amount) {
        if (!(amount > 0.0F)) return false;
        if (target.invulnerableTime <= 10 || source.is(DamageTypeTags.BYPASSES_COOLDOWN)) return true;

        // Witch Float cancels the incoming hit. Read the vanilla cooldown without applying shield effects.
        if (target.isDamageSourceBlocked(source)) return false;
        return target instanceof DamageRuleRegistry.HitLookup lookup && lookup.astralDice$exceedsLastHurt(amount);
    }

    /** 反击也有进攻骰。只派发闪避收益，不递归触发另一次反击。 */
    static void dodgeLockedCounter(LivingEntity defender, LivingEntity attacker, DamageSource source) {
        DefenseCards.redeem(defender, findEquippedDie(defender));
        com.merlinkitsune.astral_dice.item.chip.SensorChipItem.onDodgeSuccess(defender, source);
        BattleChipItem.onDodge(defender);
        SignHookDispatcher.fireDodgeCounter(defender, attacker);
    }

    private static void onDodgedAttack(LivingEntity target, DamageSource source, float amount) {
        // 保留旧实现(伤害阶段)下的受击联动:旧代码只把伤害改成 0,hurt 仍走完全流程,
        // LivingDamageEvent 照常派发,因此 SignHookDispatcher.fireHurtHooks 与
        // BufferShieldChipItem.onHurt 在"被闪避的那一击"上依然会触发。上移到最前置处后,
        // 取消会跳过整段伤害处理,故在此显式补发一次(取消后伤害阶段不再派发 → 不会重复触发)。
        // 注:此处传入的是减伤前原始值;两个钩子实现都不读取该数值(仅用于"是否受击"判定)。
        if (target.level().isClientSide()) return;
        SignHookDispatcher.fireHurtHooks(target, source, amount);
        if (!(target instanceof Player) && DiceCombatParticipants.isParticipant(target) && !isInCounterChain()) {
            com.merlinkitsune.astral_dice.item.chip.SensorChipItem.onDodgeSuccess(target, source);
            BattleChipItem.onDodge(target);
            if (source.getEntity() instanceof LivingEntity attacker) SignHookDispatcher.fireDodgeCounter(target, attacker);
        }
        if (target instanceof Player player) {
            com.merlinkitsune.astral_dice.item.chip.BufferShieldChipItem.onHurt(player, source, amount);
            // 感测装置筹码:闪避成功 ⇒ 攻击者获得 1 层标记。本方法是**全部闪避来源**的统一取消入口
            // (枪匠破绽 / 肾上腺素闪避 / 魔女漂浮闪避)⇒ 挂在此处即全覆盖;
            // 守卫 isInCounterChain:反击链中的伤害不参与(与破绽闪避 / 普通反击同一递归截断)。
            if (!isInCounterChain()) {
                com.merlinkitsune.astral_dice.item.chip.SensorChipItem.onDodgeSuccess(player, source);
                BattleChipItem.onDodge(player);
                if (source.getEntity() instanceof LivingEntity attacker) {
                    SignHookDispatcher.fireDodgeCounter(player, attacker);
                }
            }
        }
    }


    // 1.20.1 平台差异前置判定:LivingAttackEvent 在 hurt 的**第一条语句**派发,早于
    // isInvulnerableTo / 创造模式无敌 / isDeadOrDying 判定(1.21.1 的 LivingIncomingDamageEvent
    // 派发在 LivingEntity.java:1152-1153,位于这些判定之后),两者所处阶段不同。
    // 为保持双版本对等、并与本模组旧实现(伤害阶段)一致,1.20.1 侧在此补回同等前置判定,
    // 避免创造/无敌/濒死状态下仍然触发闪避与反击。
    public static boolean isImmuneToDamage(LivingEntity target, DamageSource source) {
        if (target.isInvulnerableTo(source)) return true;
        if (target instanceof Player player && player.getAbilities().invulnerable
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        return target.isDeadOrDying();
    }

    /** Settle evasion before vanilla applies hurt feedback, shields or damage. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDiceBattleEvasion(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (event.isCanceled() || (target.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN))) return;
        tryDiceBattleEvasion(target, source, event.getAmount(), () -> event.setCanceled(true));
    }

    /** Cooldown-window hits call this only after vanilla admits the adjusted damage. */
    public static void tryDiceBattleEvasion(LivingEntity target, DamageSource source, float amount, Runnable cancelDamage) {
        if (target.level().isClientSide() || amount <= 0.0F) return;
        if (NewSignEvents.hasDamageImmunity(target)) return;
        if (isImmuneToDamage(target, source)
                || (source.is(DamageTypeTags.IS_FIRE) && target.hasEffect(MobEffects.FIRE_RESISTANCE))) return;
        var hit = damageHit(source, target);
        if (!hit.isDiceBattle() || !hit.beginEvasionCheck()) return;

        LivingEntity attacker = hit.meleeAttacker();
        if (MosesSignItem.locksRoll(target, attacker)) hit.lockAttackRoll();
        if (MosesSignItem.locksRoll(attacker, target)) hit.lockDefenseRoll();

        boolean attackLocked = hit.isAttackRollLocked();
        ItemStack defenderDie = hit.defenderUsesEquipment() ? findEquippedDie(target) : ItemStack.EMPTY;
        int dodgeCards = dodgeCounterCards(defenderDie);
        double chance = attackLocked ? 0.0 : ApothicAttributesCompat.dodgeChance(target, dodgeCards);
        if (!attackLocked && chance <= 0.0) return;
        int attackRoll = battleAttackRoll(hit, target, defenderDie);
        int defenseRoll = attackLocked ? 0 : battleDefenseRoll(hit, target, defenderDie);
        if (!MeleeCombatRules.dodges(attackRoll, defenseRoll, chance, () -> target.getRandom().nextDouble() * 100.0)) return;

        // 闪避反击刚兑换的层数从下一次受击起才能使用。
        GeminiSkill.interruptSoup(attacker);
        boolean counterReady = attackLocked && (target instanceof Player || DiceCombatParticipants.isParticipant(target))
                && CounterStateManager.ready(target);
        cancelDamage.run();
        if (dodgeCards > 0) DefenseCards.redeem(target, defenderDie);
        onDodgedAttack(target, source, amount);
        hit.commitRollEffects();
        if (target instanceof Player && attacker != null && ShadowStrikeRules.hasActiveCard(hit.attackerDie())) {
            hit.suppressCounter();
            counterReady = false;
        }
        if (counterReady) Counterattack.onBrokenDodge(target, attacker);
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onCounterHit(LivingDamageEvent event) {
        LivingEntity player = event.getEntity();
        if (player.level().isClientSide() || isInCounterChain()
                || !(player instanceof Player) && (!DiceCombatParticipants.isParticipant(player)
                || !CurioSlotUtil.hasDiceEquipped(player))) return;
        DamageSource source = event.getSource();
        Counterattack.onHurt(player, source, damageHit(source, player));
    }

    static double counterDefensePower(LivingEntity player, LivingEntity target, DiceCombatContext ctx, CombatStatContext stats) {
        boolean equipment = isEquipmentCombatant(target);
        ItemStack die = findEquippedDefenseDie(target, equipment).copy();
        int roll = MosesSignItem.locksRoll(player, target) ? 0
                : defenseRoll(player, target, equipment, die, Runnable::run);
        return diceDefensePower(ctx, stats, roll,
                die, combatEnhancement(die));
    }

    static void dealCounterDamage(ServerLevel level, LivingEntity player, LivingEntity target, DamageSource source, float damage) {
        target.hurt(source, damage);
        if (player instanceof ServerPlayer sp) {
            ActionBars.notice(sp, "msg.astral_dice.ren_counter_fired");
        }
    }

    /** 仅本模组已算过对骰的反击段跳过原版护甲减伤。 */
    public static boolean hasSettledCounterDefense(DamageSource source) {
        return isInCounterChain() && source.is(ModDamageTypes.COUNTER_DAMAGE);
    }

    /** Apothic Attributes 的当前反击基值，排除双方骰点、随机战斗牌与目标防御。 */
    static double counterDamageBeforeRolls(Player player) {
        return Counterattack.beforeRolls(player);
    }

    static double counterBase(LivingEntity actor) {
        if (actor instanceof Player player) return DiceCombatModifiers.playerBaseAttackDamage(player);
        var attack = DiceCombatModifiers.diceAttackAttribute(actor, actor.getAttribute(Attributes.ATTACK_DAMAGE));
        return com.merlinkitsune.starengine.combat.TargetBattleStats.baseAttack(actor) + attack.base() + attack.astral();
    }

    static DiceCombatContext counterContext(LivingEntity player, LivingEntity target, boolean display) {
        int raw = display ? 0 : rollDice(6);
        int roll = display ? 0 : BattleChipItem.counterFace(player, raw,
                applyWeaknessRevealFloor(player, raw));
        ItemStack die = findCombatDie(player);
        WeaponEnhancement enhancement = combatEnhancement(die);
        if (enhancement == null) enhancement = WeaponEnhancement.EMPTY;

        ItemStack misaki = SignEquipCheck.findActiveSign(player, ModItems.MISAKI_SIGN.get());
        int misakiStacks = misaki.isEmpty() ? 0 : ModDataComponents.MISAKI_SIGN_STACKS.getOrDefault(misaki, 0);
        boolean misakiBurst = !misaki.isEmpty() && player.hasEffect(ModEffects.MISAKI_BURST.get());
        DiceCombatContext ctx = new DiceCombatContext(player, target, null, roll, die, enhancement, false,
                misakiBurst, enhancement.starLevel(), misakiStacks);
        ctx.counterattack = true;
        ctx.displaySnapshot = display;
        return ctx;
    }


}
