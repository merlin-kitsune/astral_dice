package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.advancement.TrialGoals;
import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import top.theillusivec4.curios.api.SlotContext;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.HannaDollCompleteEffect;
import com.merlinkitsune.astral_dice.effect.HannaDollCraftEffect;
import com.merlinkitsune.astral_dice.effect.HannaFloatEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.TransferRewards;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.List;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/**
 * 人偶师立牌(hanna,奇特)。
 *
 * <h3>被动「幻想千金」</h3>
 * <ul>
 *   <li><b>战斗骰点 = 6</b> ⇒ 佩戴者获得 {@value #COIN_ON_SIX} 星币;</li>
 *   <li><b>路过友方玩家</b>（三维距离不超过 {@value #PASS_RADIUS} 格）时，对方获得
 *       {@value #COIN_ON_PASS} 星币,佩戴者获得 1 层「人偶制作」;
 *       <b>若佩戴者处于「魔女漂浮」</b> ⇒ 该玩家改为获得 {@value #COIN_ON_PASS_FLOAT} 星币;</li>
 *   <li>「人偶制作」达 {@value #MAX_CRAFT} 层 ⇒ **归零**并转为「人偶完成」;
 *       此后路过友方玩家使该玩家**额外**获得 迅捷 II (1:00) 与 {@value #COIN_ON_COMPLETE} 星币;</li>
 *   <li>掷 6 和路过友方分别每 {@value #PASSIVE_INTERVAL_TICKS} tick(= 1:00)仅触发 1 次。</li>
 * </ul>
 *
 * <h3>被动「挚友祝福」</h3>
 * 路过**装备「怪力侦探」立牌**的玩家 ⇒ 使该玩家获得 力量 II (1:00) + 抗性提升 (1:00) + 1 层「推理时间」;
 * 本被动每 {@value #PASSIVE_INTERVAL_TICKS} tick(= 1:00)仅触发 1 次(**与「幻想千金」各自独立计时**)。
 *
 * <h3>主动「漂浮魔法」</h3>
 * 使自身获得「魔女漂浮」({@value #FLOAT_DURATION_SECONDS} 秒)。效果期间四条语义分别落在:
 * 移动速度 +20%({@link HannaFloatEffect} 的属性修饰器)、掉落伤害 -100%(本类取消 {@code DamageTypes.FALL})、
 * 任何近战攻击被闪避(走 {@link DiceCombatEvents#applyDodgeCancel} 的**最前置取消**,照枪匠破绽闪避同款入口)、
 * 无法使用末影珍珠(取消 {@code RightClickItem})。
 *
 * <p><b>层数真值在附件 {@code ModAttachments#HANNA_DOLL_CRAFT_LAYERS}</b>,效果实例只是 HUD 镜像
 * (图标 = 立牌同图 + 层数,照「狐光」「推理时间」同款写法)。**不跨死亡保留** —— 技能原文未声明
 * 死亡保留,故按未声明即不保留的既定口径处理(与「精密技巧」等未声明保留的附件一致)。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class HannaSignItem extends BaseSignItem implements SignHooks.DiceRollResult {

    public static final String SIGN_ID = AstralDiceMod.MODID + ":hanna_sign";
    /** 「挚友祝福」的判定目标立牌 = 怪力侦探(sherry),按注册 id 字符串匹配 */
    public static final String SHERRY_SIGN_ID = AstralDiceMod.MODID + ":sherry_sign";

    /** 「人偶制作」层数上限(= 满层转换阈值) */
    public static final int MAX_CRAFT = 7;
    /** 「路过友方玩家」的判定半径(格) —— 用户 2026-09-21 裁决 */
    public static final double PASS_RADIUS = 3.0D;
    /** 掷 6、路过友方、挚友祝福各自的触发间隔 = 1:00 */
    public static final int PASSIVE_INTERVAL_TICKS = 1200;
    /** 「人偶完成」附加给友方的迅捷 II 时长 = 1:00 */
    public static final int COMPLETE_BUFF_TICKS = 1200;
    /** 「挚友祝福」给目标的力量 / 抗性提升时长 = 1:00 */
    public static final int BLESSING_BUFF_TICKS = 1200;
    /** 主动「魔女漂浮」时长(秒) —— 只用于 javadoc 引用 */
    public static final int FLOAT_DURATION_SECONDS = HannaFloatEffect.DURATION_TICKS / 20;

    /** 骰点 = 6 时给佩戴者的星币数 */
    public static final int COIN_ON_SIX = 1;
    /** 路过友方玩家时给该玩家的星币数 */
    public static final int COIN_ON_PASS = 1;
    /** 自身处于「魔女漂浮」时,路过友方玩家给该玩家的星币数(替代 {@link #COIN_ON_PASS}) */
    public static final int COIN_ON_PASS_FLOAT = 3;
    /** 已「人偶完成」时,路过友方玩家**额外**给该玩家的星币数 */
    public static final int COIN_ON_COMPLETE = 3;

    public HannaSignItem(Properties properties) {
        super(properties);
    }

    //  「人偶制作」层数 / 「人偶完成」状态(真值 = 附件;效果只是镜像)

    /** 当前「人偶制作」层数(0..{@link #MAX_CRAFT}) */
    public static int getCraftLayers(Player holder) {
        return getCraftLayers((LivingEntity) holder);
    }

    public static int getCraftLayers(LivingEntity holder) {
        if (holder == null) return 0;
        return ModAttachments.getHannaDollCraftLayers(holder);
    }

    /**
     * 直接写入「人偶制作」层数。达到 {@link #MAX_CRAFT} 时按用户裁决**归零并转为「人偶完成」**
     * (层数真值写 0、镜像效果移除,同时挂上「人偶完成」状态)。
     */
    public static void setCraftLayers(Player holder, int value) {
        setCraftLayers((LivingEntity) holder, value);
    }

    public static void setCraftLayers(LivingEntity holder, int value) {
        if (holder == null || holder.level().isClientSide()) return;
        if (value >= MAX_CRAFT) {
            ModAttachments.setHannaDollCraftLayers(holder, 0);
            HannaDollCraftEffect.mirror(holder, 0);
            setComplete(holder, true);
            return;
        }
        // 「人偶完成」是锁存态:完成即表示「人偶制作」计数器**已失效** ⇒ 不再接受层数写入
        // (否则计数器会在归零后重新爬满 7 层、反复触发满层转换,「人偶制作」图标也会再次出现)。
        if (isComplete(holder)) return;
        int clamped = Math.max(0, Math.min(MAX_CRAFT - 1, value));
        ModAttachments.setHannaDollCraftLayers(holder, clamped);
        HannaDollCraftEffect.mirror(holder, clamped);
    }

    /**
     * 层数增减(自动处理满层转换)。
     *
     * <p>已进入「人偶完成」时**空操作** —— 该状态是锁存态,计数器已失效(闸门在 {@link #setCraftLayers})。
     */
    public static void addCraftLayers(Player holder, int amount) {
        addCraftLayers((LivingEntity) holder, amount);
    }

    public static void addCraftLayers(LivingEntity holder, int amount) {
        if (holder == null || amount == 0) return;
        setCraftLayers(holder, getCraftLayers(holder) + amount);
    }

    /** 是否已进入「人偶完成」状态 */
    public static boolean isComplete(Player holder) {
        return isComplete((LivingEntity) holder);
    }

    public static boolean isComplete(LivingEntity holder) {
        return holder != null && ModAttachments.getHannaDollComplete(holder);
    }

    /** 写入「人偶完成」状态(同时增删其显示效果) */
    public static void setComplete(Player holder, boolean value) {
        setComplete((LivingEntity) holder, value);
    }

    public static void setComplete(LivingEntity holder, boolean value) {
        if (holder == null || holder.level().isClientSide()) return;
        ModAttachments.setHannaDollComplete(holder, value);
        if (value) {
            if (!holder.hasEffect(ModEffects.HANNA_DOLL_COMPLETE)) {
                holder.addEffect(new MobEffectInstance(ModEffects.HANNA_DOLL_COMPLETE,
                        HannaDollCompleteEffect.DURATION_TICKS, 0, false, false, true));
            }
        } else {
            ModEffectRemoval.remove(holder, ModEffects.HANNA_DOLL_COMPLETE);
        }
    }

    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.HANNA_SIGN.get());
    }

    @Override
    protected void onCurioTick(top.theillusivec4.curios.api.SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        if (holder instanceof Player player && EmaSignItem.beginTeammateEquip(player)) {
            addCraftLayers(player, EmaSignItem.HANNA_INITIAL_LAYERS);
            TrialGoals.equip(player);
        }
        // 层数镜像每 tick 校正(死亡重生后附件与效果都丢了 ⇒ 这里只保证"佩戴中"的显示正确)
        int layers = getCraftLayers(holder);
        if (HannaDollCraftEffect.getStacks(holder) != layers) {
            HannaDollCraftEffect.mirror(holder, layers);
        }
        if (!isComplete(holder) && HannaDollCompleteEffect.has(holder)) {
            ModEffectRemoval.remove(holder, ModEffects.HANNA_DOLL_COMPLETE);
        }
        if (!(holder instanceof Player)) {
            tickPassing(holder);
        }
    }

    /** 卸下立牌:清「人偶制作」层数、「人偶完成」状态与两者的显示效果 */
    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        EmaSignItem.endTeammateEquip(player);
        super.clearSignData(player, stack);
        ModAttachments.setHannaDollCraftLayers(player, 0);
        ModAttachments.setHannaDollComplete(player, false);
        HannaDollCraftEffect.clear(player);
        ModEffectRemoval.remove(player, ModEffects.HANNA_DOLL_COMPLETE);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        ModAttachments.setHannaDollCraftLayers(holder, 0);
        ModAttachments.setHannaDollComplete(holder, false);
        HannaDollCraftEffect.clear(holder);
        ModEffectRemoval.remove(holder, ModEffects.HANNA_DOLL_COMPLETE);
        ModEffectRemoval.remove(holder, ModEffects.HANNA_FLOAT);
    }

    //  主动「漂浮魔法」

    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        return lockForEffect(player, now, player.getEffect(ModEffects.HANNA_FLOAT));
    }

    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(ModEffects.HANNA_FLOAT);
    }

    @Override
    protected int actorLockTicks(LivingEntity actor) {
        var effect = actor.getEffect(ModEffects.HANNA_FLOAT);
        return effect == null ? 0 : Math.max(0, effect.getDuration());
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        // 有限时长效果经 EffectTimerGuard 记账 ⇒ HUD 计时器严格 20 t/s(照 ExpressDeliveryCardItem 同款)
        PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.HANNA_FLOAT,
                SignSkillUpgrade.HANNA_FLOAT_TICKS.value(stack, HannaFloatEffect.DURATION_TICKS), 0, false, true, true));
        Attempt.begin(player, "floating");
        sendSignActionBar(player, "msg.astral_dice.hanna_float");
        return InteractionResult.SUCCESS;
    }

    //  被动「幻想千金」:骰点 = 6

    /**
     * 骰点结果处理(由 {@code combat/DiceCombatEvents} 在攻击方骰点定稿后调用,与风水师立牌同挂点):
     * 骰点 = 6 ⇒ 佩戴者获得 {@value #COIN_ON_SIX} 星币。
     *
     * <p>「每 1:00 仅触发 1 次」由 {@code hanna_fantasy_cooldown_end} 附件保证 ——
     * 同一次挥击命中多个目标会多次进入调用点,第二次起被冷却挡下(天然满足"一次结算一次判定")。
     */
    public static void onDiceRollResult(Player player, int dice) {
        onDiceRollResult((LivingEntity) player, dice);
    }

    public static void onDiceRollResult(LivingEntity holder, int dice) {
        if (holder == null || holder.level().isClientSide()) return;
        if (dice != 6) return;
        if (!isEquipped(holder)) return;
        if (!tryUseRollCooldown(holder)) return;
        giveCoins(holder, COIN_ON_SIX);
        if (holder instanceof Player player) {
            ChatNotices.send(player, "msg.astral_dice.hanna_dice_coin", COIN_ON_SIX);
        }
    }

    //  被动「幻想千金」+「挚友祝福」:路过判定

    /**
     * 路过判定(由 {@code event/PlayerTickEvents} 的玩家 tick 每 tick 驱动)。
     *
     * <p>路过友方和挚友祝福分别计时，两项都在冷却时跳过扫描。
     * 冷却已到时按三维距离扫描 {@value #PASS_RADIUS} 格内的玩家，触发后记录冷却。
     *
     * <p><b>「每 1:00 仅触发 1 次」的实现口径</b>:一次触发最多结算**一名**玩家(取距离最近者),
     * 随后该被动进入 1:00 冷却 —— 避免 3 格内站着一队人时被一次性多发。
     */
    public static boolean blessed(Player player) {
        return player.hasEffect(MobEffects.STRENGTH) && player.hasEffect(MobEffects.RESISTANCE);
    }
    public static void tickPassing(Player wearer) {
        tickPassing((LivingEntity) wearer);
    }

    public static void tickPassing(LivingEntity wearer) {
        if (wearer == null || wearer.level().isClientSide()) return;
        if (!isEquipped(wearer)) return;
        long now = wearer.level().getGameTime();
        boolean blessingReady = now >= ModAttachments.getHannaBlessingCooldownEnd(wearer);
        boolean passReady = now >= ModAttachments.getHannaPassCooldownEnd(wearer);
        if (!blessingReady && !passReady) return;
        List<Player> nearby = RadiusTargets.find(wearer.level(), Player.class, wearer.position(), PASS_RADIUS,
                p -> p != wearer && p.isAlive());

        // ① 挚友祝福:路过装备「怪力侦探」立牌的玩家或注册随从
        Player blessed = null;
        if (blessingReady) {
            List<LivingEntity> sherryCandidates = RadiusTargets.find(wearer.level(), LivingEntity.class,
                    wearer.position(), PASS_RADIUS,
                    e -> e != wearer && e.isAlive()
                            && com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(e)
                            && SherrySignItem.isEquipped(e));
            LivingEntity sherryWearer = null;
            double bestDist = Double.MAX_VALUE;
            for (LivingEntity candidate : sherryCandidates) {
                double dist = candidate.distanceToSqr(wearer);
                if (dist < bestDist) {
                    bestDist = dist;
                    sherryWearer = candidate;
                }
            }
            if (sherryWearer != null) {
                PlayerEffectProtection.apply(sherryWearer, new MobEffectInstance(MobEffects.STRENGTH,
                        BLESSING_BUFF_TICKS, 1, false, true));
                PlayerEffectProtection.apply(sherryWearer, new MobEffectInstance(MobEffects.RESISTANCE,
                        BLESSING_BUFF_TICKS, 0, false, true));
                int previous = SherrySignItem.getLayers(sherryWearer);
                SherrySignItem.addLayers(sherryWearer, 1);
                if (sherryWearer instanceof Player sherryPlayer && blessed(sherryPlayer)) {
                    blessed = sherryPlayer;
                    if (wearer instanceof Player playerWearer) {
                        TrialGoals.blessed(sherryPlayer, playerWearer, previous, BLESSING_BUFF_TICKS);
                    }
                }
                ModAttachments.setHannaBlessingCooldownEnd(wearer, now + PASSIVE_INTERVAL_TICKS);
                if (wearer instanceof Player playerWearer) {
                    ChatNotices.send(playerWearer, "msg.astral_dice.hanna_blessing");
                }
            }
        }

        // ② 幻想千金:路过友方玩家
        if (passReady) {
            Player friend = nearest(nearby, wearer, p -> isFriendly(wearer, p));
            if (friend != null) {
                boolean floating = HannaFloatEffect.has(wearer);
                int transferred = floating ? COIN_ON_PASS_FLOAT : COIN_ON_PASS;
                giveCoins(friend, transferred);
                if (wearer instanceof Player playerWearer) {
                    TrialGoals.pass(playerWearer, friend, blessed, floating);
                }
                addCraftLayers(wearer, 1);
                if (isComplete(wearer)) {
                    // 已完成:额外 迅捷 II (1:00) + 3 星币
                    PlayerEffectProtection.apply(friend, new MobEffectInstance(MobEffects.SPEED,
                            COMPLETE_BUFF_TICKS, 1, false, true));
                    giveCoins(friend, COIN_ON_COMPLETE);
                    transferred += COIN_ON_COMPLETE;
                    if (wearer instanceof Player playerWearer) {
                        TrialGoals.doll(playerWearer, friend, floating);
                    }
                }
                boolean completePass = transferred > (floating ? COIN_ON_PASS_FLOAT : COIN_ON_PASS);
                ChatNotices.sendToOther(wearer, friend,
                        completePass ? "msg.astral_dice.hanna_pass_complete_received" : "msg.astral_dice.hanna_pass_received",
                        wearer.getDisplayName(), transferred);
                ModAttachments.setHannaPassCooldownEnd(wearer, now + PASSIVE_INTERVAL_TICKS);
                if (wearer instanceof Player playerWearer) {
                    // 一次路过算一次转账，包括人偶完成额外发放的星币。
                    TransferRewards.onTransfer(playerWearer, friend, transferred);
                    sendSignActionBar(playerWearer, "msg.astral_dice.hanna_pass");
                }
            }
        }
    }

    /** 冷却是否可用(不可用 = 本被动仍在 1:00 间隔内) */
    private static boolean tryUseRollCooldown(LivingEntity holder) {
        long now = holder.level().getGameTime();
        if (now < ModAttachments.getHannaFantasyCooldownEnd(holder)) return false;
        ModAttachments.setHannaFantasyCooldownEnd(holder, now + PASSIVE_INTERVAL_TICKS);
        return true;
    }


    /** 在候选里按「距离最近」取第一个满足条件的玩家(平局按 UUID 保证稳定,与门限同口径) */
    private static Player nearest(List<Player> candidates, LivingEntity self, java.util.function.Predicate<Player> filter) {
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        for (Player p : candidates) {
            if (!filter.test(p)) continue;
            double d = self.distanceToSqr(p);
            if (d < bestDist || (d == bestDist && best != null
                    && p.getUUID().compareTo(best.getUUID()) < 0)) {
                best = p;
                bestDist = d;
            }
        }
        return best;
    }

    /** 服务器只对本人和同队玩家结算友方效果。 */
    private static boolean isFriendly(LivingEntity self, Player other) {
        return !other.isSpectator() && PartyRelations.isSameTeam(self, other);
    }

    /** 该实体是否在饰品槽里装着指定注册 id 的立牌(按 id 字符串匹配,与 sherry 同款) */
    private static boolean wearsSign(LivingEntity holder, String itemId) {
        if (SHERRY_SIGN_ID.equals(itemId)) {
            return SignEquipCheck.isEquipped(holder, ModItems.SHERRY_SIGN.get());
        }
        return !com.merlinkitsune.astral_dice.platform.AstralDicePlatforms.get().findActiveSign(holder, s -> {
            var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem());
            return key != null && itemId.equals(key.toString());
        }).isEmpty();
    }

    /** 走既有发币漏斗(玩家优先入钱包，非玩家交由类玩家处理并支持回退落地) */
    private static void giveCoins(LivingEntity receiver, int count) {
        if (receiver == null || count <= 0) return;
        ItemStack coins = new ItemStack(ModItems.STAR_COIN.get(), count);
        if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.giveItem(receiver, coins)
                && !coins.isEmpty()
                && receiver.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            receiver.spawnAtLocation(serverLevel, coins);
        }
    }

    //  主动「魔女漂浮」的四条语义:掉落免疫 + 近战闪避 + 禁用末影珍珠
    //  (移动速度 +20% 在 HannaFloatEffect 的属性修饰器里)

    /**
     * 魔女漂浮期间:① 掉落伤害 -100%(直接取消);② 任何近战攻击被闪避。
     *
     * <p>闪避必须走 {@link DiceCombatEvents#applyDodgeCancel}({@code LivingIncomingDamageEvent}
     * 的**最前置取消**)而不是把伤害改成 0 —— 只有前者能让攻击方 {@code Mob#doHurtTarget} 拿到
     * {@code hurt() == false},从而不施加命中附加效果、也不产生红屏/震动/受伤音效
     * (与枪匠破绽闪避同一入口)。反击链中的伤害不参与闪避判定,避免 A↔B 互相闪避造成无限递归。
     *
     * <p>近战判据 = 伤害源的**直接实体是生物本人**({@code getDirectEntity()}),因此弹射物、
     * 法术、AOE 与环境伤害都不算「近战攻击」,照常命中。
     */
    static boolean canUseFloat(LivingEntity entity) {
        if (entity == null) return false;
        boolean isPlayer = entity instanceof Player;
        boolean supportsSigns = isPlayer
                || com.merlinkitsune.astral_dice.target.PlayerLikeTargets.supports(entity,
                        com.merlinkitsune.astral_dice.target.PlayerLikeTargets.Capability.SIGNS);
        boolean hasHannaSign = isPlayer || isEquipped(entity);
        return Tier1SignLogic.canUseHannaFloat(
                HannaFloatEffect.has(entity),
                CurioSlotUtil.hasDiceEquipped(entity),
                isPlayer,
                supportsSigns,
                hasHannaSign);
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onHannaFloatIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (!canUseFloat(entity)) return;
        DamageSource source = event.getSource();
        if (source.is(DamageTypes.FALL)) {
            event.setCanceled(true);
            return;
        }
        if (DiceCombatEvents.isInCounterChain()) return;
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || attacker == entity) return;
        // 本闪避**有意不限定敌对** —— 文案即「任何对你的近战攻击都会被闪避」,
        // 队友 / 宠物 / 中立生物的近战同样会被闪避,此为**特性**,勿按「受击类闸门」顺手收紧。
        DiceCombatEvents.applyDodgeCancel(event);
        if (entity instanceof Player player) {
            Attempt.current(player, "floating").targets.add(attacker.getUUID());
            sendSignActionBar(player, "msg.astral_dice.hanna_dodge");
        }
    }

    /**
     * 魔女漂浮期间无法使用末影珍珠进行转移 —— 在**使用当刻**取消(取消后珍珠不消耗、不射出)。
     */
    @SubscribeEvent
    public static void onHannaFloatRightClick(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!HannaFloatEffect.has(player)) return;
        if (!event.getItemStack().is(Items.ENDER_PEARL)) return;
        event.setCanceled(true);
        sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.hanna_no_pearl");
    }

    @Override
    public void handleDiceRollResult(Player player, int dice) {
        onDiceRollResult(player, dice);
    }

    @Override
    public void handleDiceRollResult(LivingEntity actor, int dice) {
        onDiceRollResult(actor, dice);
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        if (owner == null || owner.level().isClientSide()) return false;
        ItemStack stack = SignEquipCheck.findActiveSign(owner, this);
        if (stack.isEmpty()) return false;
        int duration = SignSkillUpgrade.HANNA_FLOAT_TICKS.value(stack, HannaFloatEffect.DURATION_TICKS);
        if (!PlayerEffectProtection.apply(owner, new MobEffectInstance(ModEffects.HANNA_FLOAT,
                duration, 0, false, true, true))) {
            return false;
        }
        return SignEntitySkills.ok("hanna", owner, duration);
    }
}
