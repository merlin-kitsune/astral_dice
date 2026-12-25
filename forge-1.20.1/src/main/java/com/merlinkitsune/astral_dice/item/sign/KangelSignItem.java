package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;

import com.merlinkitsune.astral_dice.advancement.SocialGoals;
import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.KangelFanEffect;
import com.merlinkitsune.astral_dice.effect.KangelFanIndicatorEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.server.level.ServerPlayer;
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
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import com.merlinkitsune.astral_dice.network.ChatNotices;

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

    private static final Set<LivingEntity> ACTIVE_COMPANION_KANGEL =
            Collections.newSetFromMap(new WeakHashMap<>());

    public static void trackCompanion(LivingEntity holder) {
        if (holder != null && !(holder instanceof Player) && !holder.level().isClientSide()) {
            ACTIVE_COMPANION_KANGEL.add(holder);
        }
    }

    public static void untrackCompanion(LivingEntity holder) {
        if (holder != null) {
            ACTIVE_COMPANION_KANGEL.remove(holder);
        }
    }

    public KangelSignItem(Properties properties) {
        super(properties);
    }

    //  粉丝计数(真值 = 附件;效果只是镜像)

    /** 当前粉丝数(0..{@link #MAX_FANS}) */
    public static int getFanCount(Player holder) {
        return getFanCount((LivingEntity) holder);
    }

    public static int getFanCount(LivingEntity holder) {
        if (holder == null) return 0;
        return ModAttachments.getKangelFanCount(holder);
    }

    /** 直接写入粉丝数(夹逼到 0..MAX;同时刷新 HUD 指示器) */
    public static void setFanCount(Player holder, int value) {
        setFanCount((LivingEntity) holder, value);
    }

    public static void setFanCount(LivingEntity holder, int value) {
        if (holder == null || holder.level().isClientSide()) return;
        int clamped = Math.max(0, Math.min(MAX_FANS, value));
        ModAttachments.setKangelFanCount(holder, clamped);
        KangelFanIndicatorEffect.mirrorCount(holder, clamped);
    }

    /** 粉丝数增减(夹逼;同时刷新 HUD 指示器) */
    public static void addFans(Player holder, int amount) {
        addFans((LivingEntity) holder, amount);
    }

    public static void addFans(LivingEntity holder, int amount) {
        if (holder == null || amount == 0) return;
        setFanCount(holder, getFanCount(holder) + amount);
    }

    /** 清空「已登记目标」记录(卸下立牌时,与粉丝数同寿命) */
    public static void clearFanTargets(Player player) {
        clearFanTargets((LivingEntity) player);
    }

    public static void clearFanTargets(LivingEntity holder) {
        if (holder == null) return;
        ModAttachments.setKangelFanTargets(holder, "");
    }

    private static List<String> readFanTargets(LivingEntity holder) {
        String raw = ModAttachments.getKangelFanTargets(holder);
        if (raw == null || raw.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split(",")));
    }

    /**
     * 登记「该目标已提供过 1 个粉丝」;返回 {@code true} = **本次是新目标**(调用方据此 +1),
     * {@code false} = 该目标已登记过(不再发放)。记录超 {@link #MAX_TRACKED_TARGETS} 时按最旧淘汰。
     */
    private static boolean markFanTarget(LivingEntity holder, LivingEntity target) {
        String uuid = target.getUUID().toString();
        List<String> granted = readFanTargets(holder);
        if (granted.contains(uuid)) return false;
        granted.add(uuid);
        while (granted.size() > MAX_TRACKED_TARGETS) {
            granted.remove(0);
        }
        ModAttachments.setKangelFanTargets(holder, String.join(",", granted));
        return true;
    }

    /** 玩家是否佩戴超天酱立牌(功能闸门:需已佩戴骰子) */
    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.KANGEL_SIGN.get());
    }

    /** 供联动使用的超天酱立牌生效判定。 */
    public static boolean wearsSignFor(Player player) {
        return wearsSignFor((LivingEntity) player);
    }

    public static boolean wearsSignFor(LivingEntity holder) {
        return !findActiveSign(holder).isEmpty();
    }

    private static ItemStack findActiveSign(LivingEntity holder) {
        return SignEquipCheck.findActiveSign(holder, ModItems.KANGEL_SIGN.get());
    }

    /**
     * 触发者队内是否存在**超天酱立牌佩戴者**(含已注册友方随从)。
     *
     * <p>立牌槽唯一 ⇒ 地雷女佩戴者不可能同时戴着超天酱立牌,故无需自判。
     */
    public static boolean hasTeamKangelWearer(Player player) {
        return hasTeamKangelWearer((LivingEntity) player);
    }

    public static boolean hasTeamKangelWearer(LivingEntity holder) {
        if (holder == null) return false;
        for (Player ally : TeamTargets.collectTeamPlayers(holder)) {
            if (ally != null && ally != holder && wearsSignFor(ally)) return true;
        }
        for (LivingEntity companion : List.copyOf(ACTIVE_COMPANION_KANGEL)) {
            if (companion == null || companion.isRemoved() || !companion.isAlive() || companion.level().isClientSide()) {
                ACTIVE_COMPANION_KANGEL.remove(companion);
                continue;
            }
            if (companion == holder) continue;
            if (wearsSignFor(companion) && TeamTargets.isFriendly(holder, companion)) return true;
        }
        return false;
    }

    /**
     * 本宿主队内是否存在**地雷女立牌佩戴者**(超天酱侧自维护「一心同体」防御的判据)。
     */
    private static boolean hasTeamAmeWearer(LivingEntity holder) {
        return hasTeamAmeWearer(holder, null);
    }

    private static boolean hasTeamAmeWearer(LivingEntity holder, LivingEntity excludedAme) {
        if (holder == null) return false;
        for (LivingEntity ameWearer : AmeSignItem.collectAmeWearersLiving(holder)) {
            if (ameWearer != holder && ameWearer != excludedAme) return true;
        }
        return false;
    }

    /**
     * 一次施加应计入的**全部**超天酱佩戴者(含本人、在线队友与已注册友方随从)。
     */
    private static List<LivingEntity> wearersFor(LivingEntity triggerer) {
        List<LivingEntity> wearers = new ArrayList<>();
        if (triggerer == null) return wearers;
        if (wearsSignFor(triggerer)) wearers.add(triggerer);
        for (Player ally : TeamTargets.collectTeamPlayers(triggerer)) {
            if (ally != null && ally != triggerer && wearsSignFor(ally)) wearers.add(ally);
        }
        for (LivingEntity companion : List.copyOf(ACTIVE_COMPANION_KANGEL)) {
            if (companion == null || companion.isRemoved() || !companion.isAlive() || companion.level().isClientSide()) {
                ACTIVE_COMPANION_KANGEL.remove(companion);
                continue;
            }
            if (companion == triggerer) continue;
            if (wearsSignFor(companion) && TeamTargets.isFriendly(triggerer, companion)) {
                wearers.add(companion);
            }
        }
        return wearers;
    }

    /**
     * 「小天使请安」+「一心同体」的**唯一施加入口**:给 {@code victim} 挂上「粉丝」标记,
     * 并使触发者队内每个超天酱佩戴者各 +1 粉丝(各自去重、各自不超 {@link #MAX_FANS})。
     */
    public static void applyFanTo(Player applier, LivingEntity victim, boolean markEffect) {
        applyFanTo((LivingEntity) applier, victim, markEffect, null);
    }

    public static void applyFanTo(LivingEntity applier, LivingEntity victim, boolean markEffect) {
        applyFanTo(applier, victim, markEffect, null);
    }

    static void applyFanTo(Player applier, LivingEntity victim, boolean markEffect, DamageRuleRegistry.Hit hit) {
        applyFanTo((LivingEntity) applier, victim, markEffect, hit);
    }

    static void applyFanTo(LivingEntity applier, LivingEntity victim, boolean markEffect, DamageRuleRegistry.Hit hit) {
        if (applier == null || victim == null) return;
        if (applier.level().isClientSide()) return;
        // 目标标记走 kangel_fan(= 「是否粉丝」的唯一真值);佩戴者的计数指示器是另一个 id,不在此处施加
        if (markEffect) KangelFanEffect.applyMark(victim);
        for (LivingEntity wearer : wearersFor(applier)) {
            if (getFanCount(wearer) >= MAX_FANS) continue;
            if (markFanTarget(wearer, victim)) {
                addFans(wearer, 1);
                if (wearer instanceof Player wearerPlayer && hit != null
                        && hit.meleeAttacker() == applier && getFanCount(wearerPlayer) == 9) {
                    hit.goals().ninth(wearerPlayer);
                }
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
        // ③ 粉丝数 ≥ 9 ⇒ 友方玩家各得 3 星币(在线队友，按钱包主体去重)
        int granted = 0;
        if (fans >= FAN_ALLY_GRANT) {
            List<Player> allies = alliesFor(player);
            List<UUID> candidateWallets = new ArrayList<>(allies.size());
            for (Player ally : allies) {
                if (ally != null) candidateWallets.add(ally.getUUID());
            }
            Set<UUID> eligibleWallets = new HashSet<>(
                    Tier1SignLogic.selectUniqueAllyWallets(player.getUUID(), candidateWallets));
            for (Player ally : allies) {
                if (ally == null || !eligibleWallets.remove(ally.getUUID())) continue;
                giveCoins(ally, ALLY_COINS);
                ChatNotices.sendToOther(player, ally, "msg.astral_dice.kangel_ally_received", player.getDisplayName(), ALLY_COINS);
                var ninth = Attempt.find(player, "ninth");
                if (ninth != null && ally.getUUID().equals(ninth.source)) Adv.pair(player, ally, "h13");
                granted++;
            }
        }
        if (!fullHeal && granted <= 0) {
            ChatNotices.send(player, "msg.astral_dice.kangel_active", coins);
        } else if (fullHeal && granted <= 0) {
            ChatNotices.send(player, "msg.astral_dice.kangel_active_heal", coins);
        } else if (!fullHeal) {
            ChatNotices.send(player, "msg.astral_dice.kangel_active_ally", coins, granted);
        } else {
            ChatNotices.send(player, "msg.astral_dice.kangel_active_full", coins, granted);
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
        if (wearsSignFor(attacker) && isDirectOrProjectileHit(attacker, source)) {
            applyOwnFan(attacker, victim);
        }
        if (wearsSignFor(victim)) {
            applyOwnFan(victim, attacker);
            if (com.merlinkitsune.astral_dice.combat.DiceCombatEvents.isHostileAttack(victim, source)) {
                for (LivingEntity ameWearer : AmeSignItem.collectAmeWearersLiving(victim)) {
                    int previousLove = AmeSignItem.getLove(ameWearer);
                    AmeSignItem.addLoveWithGate(ameWearer);
                    if (victim instanceof Player victimPlayer && ameWearer instanceof Player amePlayer) {
                        SocialGoals.injured(victimPlayer, amePlayer, attacker, previousLove);
                    }
                }
            }
        }
    }

    private static boolean isDirectOrProjectileHit(LivingEntity attacker, DamageSource source) {
        if (source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile) return true;
        if (attacker instanceof Player) {
            return source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK);
        }
        return source.getDirectEntity() == attacker && DamageRuleRegistry.isMelee(source);
    }

    private static void applyOwnFan(LivingEntity wearer, LivingEntity target) {
        KangelFanEffect.applyMark(target);
        if (getFanCount(wearer) < MAX_FANS && markFanTarget(wearer, target)) {
            addFans(wearer, 1);
        }
    }


    /** 伤害减免判据:目标带有「粉丝」,且受伤方是超天酱佩戴者本人 / 「一心同体」的地雷女佩戴者 */
    public static int fanDamageReduction(Player victim, DamageSource source) {
        return fanDamageReduction((LivingEntity) victim, source);
    }

    public static int fanDamageReduction(LivingEntity victim, DamageSource source) {
        if (victim == null || source == null || victim.level().isClientSide()
                || !(source.getEntity() instanceof LivingEntity attacker) || !KangelFanEffect.has(attacker)) return 0;
        ItemStack worn = findActiveSign(victim);
        if (!worn.isEmpty()) return SignSkillUpgrade.KANGEL_FAN_REDUCTION.value(worn, 1);
        if (!AmeSignItem.wearsSign(victim)) return 0;

        int reduction = 0;
        for (Player teammate : TeamTargets.collectTeamPlayers(victim)) {
            if (teammate == null || teammate == victim) continue;
            ItemStack teammateSign = findActiveSign(teammate);
            if (!teammateSign.isEmpty()) {
                reduction = Math.max(reduction, SignSkillUpgrade.KANGEL_FAN_REDUCTION.value(teammateSign, 1));
            }
        }
        for (LivingEntity companion : List.copyOf(ACTIVE_COMPANION_KANGEL)) {
            if (companion == null || companion.isRemoved() || !companion.isAlive() || companion.level().isClientSide()) {
                ACTIVE_COMPANION_KANGEL.remove(companion);
                continue;
            }
            if (companion == victim || !TeamTargets.isFriendly(victim, companion)) continue;
            ItemStack companionSign = findActiveSign(companion);
            if (!companionSign.isEmpty()) {
                reduction = Math.max(reduction, SignSkillUpgrade.KANGEL_FAN_REDUCTION.value(companionSign, 1));
            }
        }
        return reduction;
    }

    public static boolean fanMitigationActive(Player victimPlayer, DamageSource source) {
        return fanMitigationActive((LivingEntity) victimPlayer, source);
    }

    public static boolean fanMitigationActive(LivingEntity victim, DamageSource source) {
        return fanDamageReduction(victim, source) > 0;
    }

    /**
     * 该宿主是否受「小天使请安」减伤保护(超天酱本人 / 一心同体地雷女)。
     */
    public static boolean wearsFanPassive(Player victimPlayer) {
        return wearsFanPassive((LivingEntity) victimPlayer);
    }

    public static boolean wearsFanPassive(LivingEntity victim) {
        if (victim == null) return false;
        if (wearsSignFor(victim)) return true;
        return AmeSignItem.wearsSign(victim) && hasTeamKangelWearer(victim);
    }

    //  装备 / 每 tick 维护

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()
                || slotContext.cosmetic() || !"stand".equals(slotContext.identifier())) return;
        if (!(holder instanceof Player) && wearsSignFor(holder)) {
            trackCompanion(holder);
        }
        refreshTeamDefense(holder);
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        if (!(holder instanceof Player) && wearsSignFor(holder)) {
            trackCompanion(holder);
        }
        // 指示器每 tick 校正(死亡重生后效果实例被清空,而粉丝数附件仍在)
        int fans = getFanCount(holder);
        if (KangelFanIndicatorEffect.getCount(holder) != fans) {
            KangelFanIndicatorEffect.mirrorCount(holder, fans);
        }
        // 「一心同体」防御的自维护(节流 20t):队内存在地雷女佩戴者 ⇒ 自挂 6 点基础防御,否则幂等移除
        if (holder.level().getGameTime() % LINK_REFRESH_INTERVAL_TICKS != 0) return;
        refreshLinkedDefense(holder);
    }

    static void refreshTeamDefense(Player changed) {
        refreshTeamDefense((LivingEntity) changed, null);
    }

    static void refreshTeamDefense(LivingEntity changed) {
        refreshTeamDefense(changed, null);
    }

    static void refreshTeamDefenseExcludingAme(LivingEntity removedAme) {
        refreshTeamDefense(removedAme, removedAme);
    }

    private static void refreshTeamDefense(LivingEntity changed, LivingEntity excludedAme) {
        if (changed == null || changed.level().isClientSide()) return;
        if (changed != excludedAme) {
            refreshLinkedDefense(changed, excludedAme);
        }
        for (Player teammate : TeamTargets.collectTeamPlayers(changed)) {
            if (teammate != null && teammate != changed
                    && SignEquipCheck.hasSign(teammate, ModItems.KANGEL_SIGN.get())) {
                refreshLinkedDefense(teammate, excludedAme);
            }
        }
        for (LivingEntity companion : List.copyOf(ACTIVE_COMPANION_KANGEL)) {
            if (companion == null || companion.isRemoved() || !companion.isAlive() || companion.level().isClientSide()) {
                ACTIVE_COMPANION_KANGEL.remove(companion);
                continue;
            }
            if (companion != changed && TeamTargets.isFriendly(changed, companion)) {
                refreshLinkedDefense(companion, excludedAme);
            }
        }
    }

    private static void refreshLinkedDefense(LivingEntity holder) {
        refreshLinkedDefense(holder, null);
    }

    private static void refreshLinkedDefense(LivingEntity holder, LivingEntity excludedAme) {
        boolean link = wearsSignFor(holder) && hasTeamAmeWearer(holder, excludedAme);
        DiceCombatModifiers.setDefenseArmorBonus(holder, KANGEL_LINK_DEFENSE_KEY,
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
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        if (holder == null) return;
        untrackCompanion(holder);
        if (!holder.isDeadOrDying()) {
            ModAttachments.setKangelFanCount(holder, 0);
            clearFanTargets(holder);
        }
        KangelFanIndicatorEffect.clear(holder);
        DiceCombatModifiers.setDefenseArmorBonus(holder, KANGEL_LINK_DEFENSE_KEY, 0);
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        if (owner == null || owner.level().isClientSide() || !wearsSignFor(owner)) return false;
        int fans = getFanCount(owner);
        int coins = Math.min(1 + fans, MAX_FANS);
        ServerPlayer walletOwner = com.merlinkitsune.astral_dice.apiimpl.ActorAuthority.owner(owner);
        UUID casterWallet = PartyRelations.principalId(owner);
        if (casterWallet == null && walletOwner != null) {
            casterWallet = walletOwner.getUUID();
        }
        if (walletOwner != null) {
            com.merlinkitsune.astral_dice.resource.ResourceConversion.giveStarCoins(walletOwner, coins);
        }
        if (fans >= FAN_FULL_HEAL) {
            owner.setHealth(owner.getMaxHealth());
        }
        if (fans >= FAN_ALLY_GRANT) {
            List<Player> allies = TeamTargets.collectTeamPlayers(owner);
            List<UUID> candidateWallets = new ArrayList<>(allies.size());
            for (Player ally : allies) {
                if (ally != null) {
                    UUID principal = PartyRelations.principalId(ally);
                    candidateWallets.add(principal != null ? principal : ally.getUUID());
                }
            }
            Set<UUID> eligibleWallets = new HashSet<>(
                    Tier1SignLogic.selectUniqueAllyWallets(casterWallet, candidateWallets));
            for (Player ally : allies) {
                if (ally == null) continue;
                UUID principal = PartyRelations.principalId(ally);
                UUID walletKey = principal != null ? principal : ally.getUUID();
                if (!eligibleWallets.remove(walletKey)) continue;
                giveCoins(ally, ALLY_COINS);
                ChatNotices.sendToOther(owner, ally, "msg.astral_dice.kangel_ally_received", owner.getDisplayName(), ALLY_COINS);
            }
        }
        return SignEntitySkills.ok("kangel", owner, 0);
    }
}
