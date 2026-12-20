package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;

import com.merlinkitsune.astral_dice.advancement.SocialGoals;
import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.KangelFanEffect;
import com.merlinkitsune.astral_dice.effect.KangelFanIndicatorEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.merlinkitsune.starengine.item.CuriosCompat;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.SlotContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 超天酱立牌(kangel,奇特)。
 *
 * <h3>主动「网络天使」</h3>
 * 立即获得 {@code min(1 + 粉丝数, 10)} 星币;粉丝数 ≥ {@value #FAN_FULL_HEAL} ⇒ 生命值立即恢复全满;
 * 粉丝数 ≥ {@value #FAN_ALLY_GRANT} ⇒ 友方玩家各得 {@value #ALLY_COINS} 星币
 * (在线队友，不含自己 ——
 * 自己的那份已由第一段发放)。瞬时技能,不进入锁定态;冷却走全局默认链。
 *
 * <h3>被动「小天使请安」</h3>
 * 佩戴者(及一心同体的地雷女队友)**近战直接命中**目标、或**受到敌对攻击** ⇒ 该目标被施加
 * 「粉丝」({@link KangelFanEffect})标记;该标记的目标攻击佩戴者时造成的伤害 −1
 * ({@code event/ChipDamageHandler} 的固定点数减法段,允许扣到 0,不可减免伤害类型除外)。
 *
 * <p><b>两个效果 id(2026-10-17 拆分)</b>:目标标记 = {@code kangel_fan}(**战斗判据的唯一真值**);
 * 佩戴者的计数指示器 = {@code kangel_fan_indicator}(**只做 HUD 展示**,等级 = 粉丝数,
 * 见 {@link KangelFanIndicatorEffect})。二者绝不混用 —— 混用时超天酱互殴会把攻击方的指示器
 * 当成「她是粉丝」误判 −1,且被标记者的计数镜像会清掉别人给她的标记。
 *
 * <p><b>计数</b>:粉丝数 = 玩家级附件 {@code ModAttachments#KANGEL_FAN_COUNT},上限
 * {@value #MAX_FANS};**每个目标对每个超天酱佩戴者只计 1 次**(已登记目标 UUID 集
 * {@code KANGEL_FAN_TARGETS},超 {@value #MAX_TRACKED_TARGETS} 按最旧淘汰);
 * **跨死亡保留**({@code copyOnDeath});**卸下立牌清零**({@code clearSignData})。
 * 任何一次施加(**含一心同体由地雷女触发的**)使触发者队内**每个**超天酱佩戴者各 +1
 * (各自判自己的目标集去重、各自不超 10)。
 *
 * <h3>备注「一心同体」</h3>
 * 同队内存在**地雷女立牌佩戴者**时,上面的两条施加入口对该地雷女玩家同样成立;
 * 她受到敌对伤害时,队内每个超天酱佩戴者同样各 +1 粉丝。此外本立牌按「队内是否存在地雷女佩戴者」
 * **自维护**自身的「一心同体」{@value #KANGEL_LINK_DEFENSE} 点基础防御(修饰器 key 固定为
 * {@code ame_link};由 {@code onCurioTick} 节流 20t 幂等重挂、卸下立牌时撤销)。
 *
 * <p><b>平台差异(1.20.1 Forge 移植版,与 1.21.1 逐字等价)</b>:
 * <ul>
 *   <li>{@code @Mod.EventBusSubscriber}(非 {@code @EventBusSubscriber});「伤害前」钩子按 AGENTS
 *       「伤害事件映射」口径 1.21.1 {@code LivingDamageEvent.Pre} ↔ 本线 {@code LivingDamageEvent}
 *       (护甲/附魔减免**之后**),事件体同为 {@code getEntity()} + {@code getSource()} +
 *       {@code getDirectEntity()},只读实体与伤害源、不看伤害数值 ⇒ 对本判定无影响;</li>
 *   <li>Curios 经 {@link CuriosCompat#getCuriosInventory} 统一为 {@code Optional}
 *       (1.20.1 Curios 官方 API 返回 {@code LazyOptional});</li>
 *   <li>效果注册项为 {@code RegistryObject} ⇒ 一律 {@code ModEffects.<ID>.get()}(
 *       {@code KANGEL_FAN} 与 {@code KANGEL_FAN_INDICATOR} 两个 id 都一样);</li>
 *   <li>附件为 {@code AttachedDataKey};{@code copyOnDeath()} 的等价物见
 *       {@code component/AstralData#onPlayerClone} 死亡白名单 + {@code DeathPreservedBonuses} 槽位。</li>
 * </ul>
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public class KangelSignItem extends BaseSignItem {

    /** 立牌注册 id(锁定态/调试用) */
    public static final String SIGN_ID = AstralDiceMod.MODID + ":kangel_sign";

    /** 粉丝数上限(裁决 #7;2026-10-16 追加) */
    public static final int MAX_FANS = 10;
    /** 「每个目标只提供 1 个粉丝」的已登记目标上限(超出按最旧淘汰,照 sherry 推理时间记录口径) */
    public static final int MAX_TRACKED_TARGETS = 256;
    /** 生命值恢复全满所需的粉丝数门槛 */
    public static final int FAN_FULL_HEAL = 3;
    /** 给友方玩家发放星币所需的粉丝数门槛 */
    public static final int FAN_ALLY_GRANT = 9;
    /** 该项给每个友方玩家发放的星币数 */
    public static final int ALLY_COINS = 3;

    /** 「一心同体」给超天酱玩家提供的基础防御力(裁决 #3;修饰器由本立牌自维护自撤销) */
    public static final int KANGEL_LINK_DEFENSE = AmeSignItem.BASE_DEFENSE;
    /** 「一心同体」防御力修饰器的 key(施加在超天酱玩家身上) */
    public static final String KANGEL_LINK_DEFENSE_KEY = "ame_link";
    /** 「一心同体」防御修饰器重挂/撤销的节流间隔(tick;瞬态修饰器不跨死亡/重登 ⇒ 幂等重挂) */
    public static final int LINK_REFRESH_INTERVAL_TICKS = 20;

    public KangelSignItem(Properties properties) {
        super(properties);
    }

    //  粉丝计数(真值 = 附件;效果只是镜像)

    /** 当前粉丝数(0..{@link #MAX_FANS}) */
    public static int getFanCount(Player holder) {
        if (holder == null) return 0;
        return ModAttachments.getKangelFanCount(holder);
    }

    /** 直接写入粉丝数(夹逼到 0..MAX;同时刷新 HUD 指示器) */
    public static void setFanCount(Player holder, int value) {
        if (holder == null || holder.level().isClientSide()) return;
        int clamped = Math.max(0, Math.min(MAX_FANS, value));
        ModAttachments.setKangelFanCount(holder, clamped);
        KangelFanIndicatorEffect.mirrorCount(holder, clamped);
    }

    /** 粉丝数增减(夹逼;同时刷新 HUD 指示器) */
    public static void addFans(Player holder, int amount) {
        if (holder == null || amount == 0) return;
        setFanCount(holder, getFanCount(holder) + amount);
    }

    /** 清空「已登记目标」记录(卸下立牌时,与粉丝数同寿命) */
    public static void clearFanTargets(Player player) {
        if (player == null) return;
        ModAttachments.setKangelFanTargets(player, "");
    }

    private static List<String> readFanTargets(Player player) {
        String raw = ModAttachments.getKangelFanTargets(player);
        if (raw == null || raw.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split(",")));
    }

    /**
     * 登记「该目标已提供过 1 个粉丝」;返回 {@code true} = **本次是新目标**(调用方据此 +1),
     * {@code false} = 该目标已登记过(不再发放)。记录超 {@link #MAX_TRACKED_TARGETS} 时按最旧淘汰。
     */
    private static boolean markFanTarget(Player player, LivingEntity target) {
        String uuid = target.getUUID().toString();
        List<String> granted = readFanTargets(player);
        if (granted.contains(uuid)) return false;
        granted.add(uuid);
        while (granted.size() > MAX_TRACKED_TARGETS) {
            granted.remove(0);
        }
        ModAttachments.setKangelFanTargets(player, String.join(",", granted));
        return true;
    }

    /** 玩家是否佩戴超天酱立牌(功能闸门:需已佩戴骰子) */
    public static boolean isEquipped(Player player) {
        return SignEquipCheck.isEquipped(player, ModItems.KANGEL_SIGN.get());
    }

    /** 供联动使用的超天酱立牌生效判定。 */
    public static boolean wearsSignFor(Player player) {
        return !findActiveSign(player).isEmpty();
    }

    private static ItemStack findActiveSign(Player player) {
        return SignEquipCheck.findActiveSign(player, ModItems.KANGEL_SIGN.get());
    }

    /**
     * 触发者队内是否存在**超天酱立牌佩戴者**(「一心同体」前提:须先有队伍;无队伍一律 false)。
     *
     * <p>立牌槽唯一 ⇒ 地雷女佩戴者不可能同时戴着超天酱立牌,故无需自判。
     */
    public static boolean hasTeamKangelWearer(Player player) {
        if (player == null) return false;
        if (!PartyRelations.hasTeam(player)) return false;
        for (Player ally : PartyRelations.collectTeamPlayers(player)) {
            if (wearsSignFor(ally)) return true;
        }
        return false;
    }

    /**
     * 本玩家队内是否存在**地雷女立牌佩戴者**(超天酱侧自维护「一心同体」防御的判据;
     * 同样须先有队伍,同样无需自判 —— 立牌槽唯一)。
     */
    private static boolean hasTeamAmeWearer(Player player) {
        if (player == null) return false;
        if (!PartyRelations.hasTeam(player)) return false;
        for (Player ally : PartyRelations.collectTeamPlayers(player)) {
            if (AmeSignItem.wearsSign(ally)) return true;
        }
        return false;
    }

    /**
     * 一次施加应计入的**全部**超天酱佩戴者:
     * <ul>
     *   <li>触发者是超天酱佩戴者 ⇒ 加上她自己;</li>
     *   <li>触发者**有队伍** ⇒ 再加上队内**全部**超天酱佩戴者 —— 照冻结规格 §3.2:
     *       「**任何一次施加**(含一心同体由地雷女触发的)使触发者队内每个超天酱佩戴者各 +1」
     *       (旧 javadoc 曾写成「队内须有地雷女佩戴者」的前提,与代码不符,2026-10-16 修正)。</li>
     * </ul>
     * 无队伍 ⇒ 只有她自己的那一份(照 sherry 挚友守护的 hasTeam 口径)。
     */
    private static List<Player> wearersFor(Player triggerer) {
        List<Player> wearers = new ArrayList<>();
        if (wearsSignFor(triggerer)) wearers.add(triggerer);
        if (!PartyRelations.hasTeam(triggerer)) return wearers;
        for (Player ally : PartyRelations.collectTeamPlayers(triggerer)) {
            if (ally == triggerer) continue;
            if (wearsSignFor(ally)) wearers.add(ally);
        }
        return wearers;
    }

    /**
     * 「小天使请安」+「一心同体」的**唯一施加入口**:给 {@code victim} 挂上「粉丝」标记,
     * 并使触发者队内每个超天酱佩戴者各 +1 粉丝(各自去重、各自不超 {@link #MAX_FANS})。
     *
     * <p>**一心同体**:地雷女佩戴者侧的施加(她近战命中 / 她被敌对攻击,规格 §3.3)同样走此入口 ——
     * 由 {@code AmeSignItem} 在确认「队内存在超天酱佩戴者」({@link #hasTeamKangelWearer})后调用。
     *
     * @param applier         本次触发的来源玩家(是否超天酱佩戴者决定「她自己那一份」)
     * @param victim          被施加「粉丝」的目标(**必须是触发者的敌对目标**)
     * @param markEffect      是否给目标挂「粉丝」标记(近战命中/受击两条入口都为 true;
     *                        计数在达到上限后不再增长,但标记照挂)
     */
    public static void applyFanTo(Player applier, LivingEntity victim, boolean markEffect) {
        applyFanTo(applier, victim, markEffect, null);
    }

    static void applyFanTo(Player applier, LivingEntity victim, boolean markEffect, DamageRuleRegistry.Hit hit) {
        if (applier == null || victim == null) return;
        if (applier.level().isClientSide()) return;
        // 目标标记走 kangel_fan(= 「是否粉丝」的唯一真值);佩戴者的计数指示器是另一个 id,不在此处施加
        if (markEffect) KangelFanEffect.applyMark(victim);
        for (Player wearer : wearersFor(applier)) {
            if (getFanCount(wearer) >= MAX_FANS) continue;
            if (markFanTarget(wearer, victim)) {
                addFans(wearer, 1);
                if (hit != null && hit.meleeAttacker() == applier && getFanCount(wearer) == 9)
                    hit.goals().ninth(wearer);
            }
        }
    }

    //  主动「网络天使」

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        int fans = getFanCount(player);
        // ① 自身:min(1 + 粉丝数, 10) 星币
        int coins = Math.min(1 + fans, MAX_FANS);
        giveCoins(player, coins);
        // ② 粉丝数 ≥ 3 ⇒ 生命值立即恢复全满
        boolean fullHeal = fans >= FAN_FULL_HEAL;
        if (fullHeal) {
            boolean qualified = fans >= 10 && player.getHealth() <= player.getMaxHealth() * 0.5F;
            player.setHealth(player.getMaxHealth());
            if (qualified && player.getHealth() >= player.getMaxHealth()) Adv.award(player, "h24");
        }
        // ③ 粉丝数 ≥ 9 ⇒ 友方玩家各得 3 星币(在线队友)
        int granted = 0;
        if (fans >= FAN_ALLY_GRANT) {
            for (Player ally : alliesFor(player)) {
                giveCoins(ally, ALLY_COINS);
                var ninth = Attempt.find(player, "ninth");
                if (ninth != null && ally.getUUID().equals(ninth.source)) Adv.pair(player, ally, "h13");
                granted++;
            }
        }
        if (!fullHeal && granted <= 0) {
            sendSignActionBar(player, "msg.astral_dice.kangel_active", coins);
        } else if (fullHeal && granted <= 0) {
            sendSignActionBar(player, "msg.astral_dice.kangel_active_heal", coins);
        } else if (!fullHeal) {
            sendSignActionBar(player, "msg.astral_dice.kangel_active_ally", coins, granted);
        } else {
            sendSignActionBar(player, "msg.astral_dice.kangel_active_full", coins, granted);
        }
        return InteractionResultHolder.success(stack);
    }

    private static List<Player> alliesFor(Player player) {
        return PartyRelations.collectTeamPlayers(player);
    }

    /** 走既有发币漏斗(优先入钱包,照 hanna/sherry 同款) */
    private static void giveCoins(Player player, int count) {
        if (player == null || count <= 0) return;
        ItemStack coins = new ItemStack(ModItems.STAR_COIN.get(), count);
        com.merlinkitsune.astral_dice.resource.ResourceConversion.giveItem(player, coins);
    }

    //  被动「小天使请安」/ 备注「一心同体」

    public static void onHealthDamage(LivingEntity victim, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == victim) return;
        if (attacker instanceof Player player && wearsSignFor(player)
                && (source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                    || source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile)) {
            applyOwnFan(player, victim);
        }
        if (victim instanceof Player player && wearsSignFor(player)) {
            applyOwnFan(player, attacker);
            if (com.merlinkitsune.astral_dice.combat.DiceCombatEvents.isHostileAttack(player, source)) {
                for (Player ameWearer : AmeSignItem.collectAmeWearers(player)) {
                    int previousLove = AmeSignItem.getLove(ameWearer);
                    AmeSignItem.addLoveWithGate(ameWearer);
                    SocialGoals.injured(player, ameWearer, attacker, previousLove);
                }
            }
        }
    }

    private static void applyOwnFan(Player wearer, LivingEntity target) {
        KangelFanEffect.applyMark(target);
        if (getFanCount(wearer) < MAX_FANS && markFanTarget(wearer, target)) {
            addFans(wearer, 1);
        }
    }


    /** 伤害减免判据:目标带有「粉丝」,且受伤方是超天酱佩戴者本人 / 「一心同体」的地雷女佩戴者 */
    public static int fanDamageReduction(Player victim, DamageSource source) {
        if (victim == null || source == null || victim.level().isClientSide()
                || !(source.getEntity() instanceof LivingEntity attacker) || !KangelFanEffect.has(attacker)) return 0;
        ItemStack worn = findActiveSign(victim);
        if (!worn.isEmpty()) return SignSkillUpgrade.KANGEL_FAN_REDUCTION.value(worn, 1);
        if (!AmeSignItem.wearsSign(victim) || !PartyRelations.hasTeam(victim)) return 0;

        int reduction = 0;
        for (Player teammate : PartyRelations.collectTeamPlayers(victim)) {
            ItemStack teammateSign = findActiveSign(teammate);
            if (!teammateSign.isEmpty()) {
                reduction = Math.max(reduction, SignSkillUpgrade.KANGEL_FAN_REDUCTION.value(teammateSign, 1));
            }
        }
        return reduction;
    }

    public static boolean fanMitigationActive(Player victimPlayer, DamageSource source) {
        return fanDamageReduction(victimPlayer, source) > 0;
    }

    /**
     * 该玩家是否受「小天使请安」减伤保护 —— **恰好**规格 §3.2/§3.3 的两个主体:
     * <ul>
     *   <li>超天酱立牌佩戴者本人(任意带「粉丝」的目标打她都 −1);</li>
     *   <li>「一心同体」下的**地雷女立牌佩戴者**,且其队内确实存在超天酱佩戴者。</li>
     * </ul>
     * 其他普通队友**不**享有本被动(2026-10-16 收窄:此前「自己戴 ame」或「同队有任一佩戴者」
     * 都放行,导致没有超天酱的队伍里地雷女也吃减伤,超出规格口径)。
     */
    public static boolean wearsFanPassive(Player victimPlayer) {
        if (victimPlayer == null) return false;
        if (wearsSignFor(victimPlayer)) return true;   // 超天酱佩戴者本人(任意粉丝目标打她都 -1)
        // 一心同体:地雷女佩戴者受其队内超天酱佩戴者的「小天使请安」保护
        return AmeSignItem.wearsSign(victimPlayer) && hasTeamKangelWearer(victimPlayer);
    }

    //  每 tick 维护

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        // 指示器每 tick 校正(死亡重生后效果实例被清空,而粉丝数附件(带 copyOnDeath)仍在)
        int fans = getFanCount(player);
        if (KangelFanIndicatorEffect.getCount(player) != fans) {
            KangelFanIndicatorEffect.mirrorCount(player, fans);
        }
        // 「一心同体」防御的自维护(节流 20t):队内存在地雷女佩戴者 ⇒ 自挂 6 点基础防御,否则幂等移除
        // (瞬态属性修饰器不跨死亡/重登 ⇒ 按队伍真值重挂,自带重生/登录/换队伍自愈)
        if (player.level().getGameTime() % LINK_REFRESH_INTERVAL_TICKS != 0) return;
        refreshLinkedDefense(player);
    }

    static void refreshTeamDefense(Player changed) {
        refreshLinkedDefense(changed);
        if (!SignEquipCheck.hasSign(changed, ModItems.AME_SIGN.get()) || !PartyRelations.hasTeam(changed)) return;
        for (Player teammate : PartyRelations.collectTeamPlayers(changed)) {
            if (teammate != changed && SignEquipCheck.hasSign(teammate, ModItems.KANGEL_SIGN.get())) {
                refreshLinkedDefense(teammate);
            }
        }
    }

    private static void refreshLinkedDefense(Player player) {
        boolean link = wearsSignFor(player) && hasTeamAmeWearer(player);
        DiceCombatModifiers.setDefenseArmorBonus(player, KANGEL_LINK_DEFENSE_KEY,
                link ? KANGEL_LINK_DEFENSE : 0);
    }


    /** 卸下立牌:粉丝数、已登记目标与显示指示器一起清空 */
    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        Attempt.take(player, "ninth");
        ModAttachments.setKangelFanCount(player, 0);
        clearFanTargets(player);
        // 只移除**指示器** —— 玩家身上的「粉丝」目标标记是别人给的,不随她自己卸牌消失
        KangelFanIndicatorEffect.clear(player);
        // 「一心同体」防御随佩戴结束一并撤销(key 归属本立牌;0 = 移除,幂等)
        DiceCombatModifiers.setDefenseArmorBonus(player, KANGEL_LINK_DEFENSE_KEY, 0);
    
}
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("kangel", owner, "needs_player_team");
    }
}
