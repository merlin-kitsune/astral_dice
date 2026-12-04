package com.merlinkitsune.astral_dice.item.sign;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.compat.curios.CuriosApi;
import com.merlinkitsune.starengine.api.combat.HostileTargets;

import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.starengine.event.ModEffectRemoval;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.merlinkitsune.astral_dice.compat.curios.CuriosApi;
import com.merlinkitsune.astral_dice.compat.curios.SlotContext;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.platform.event.entity.living.LivingAttackEvent;
import com.merlinkitsune.astral_dice.platform.event.entity.living.LivingDamageEvent;
import com.merlinkitsune.astral_dice.platform.event.entity.player.AttackEntityEvent;
import com.merlinkitsune.astral_dice.platform.event.entity.ProjectileImpactEvent;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import com.merlinkitsune.astral_dice.platform.event.SubscribeEvent;
import com.merlinkitsune.astral_dice.platform.event.EventPriority;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.platform.util.Effects;

/**
 * 骇客立牌(命名:nancy_lu)。
 *
 * <p>被动"网络防火墙":
 * - 免疫末影珍珠传送时的伤害;
 * - 骰神赐福结束后,若周围 3 格内没有敌对生物:攻击力 +3 并获得一张随机战斗牌;
 *   否则防御力 +3。被动类型每次刷新覆盖旧类型,不能叠加。
 *
 * <p>主动"远程侵入":
 * - 立即进入完全隐身状态(最多持续 30 秒);
 * - 隐身期间攻击敌对目标或玩家时解除隐身;
 * - 破隐奖励固定 +6 攻击力,持续 2:00(不消耗任何卡牌);
 * - 按下主动本身、隐身自然到期都不给加成。
 */
public class NancyLuSignItem extends BaseSignItem {
    public static final int PASSIVE_NONE = 0;
    public static final int PASSIVE_ATTACK = 1;
    public static final int PASSIVE_DEFENSE = 2;
    public static final int PASSIVE_BONUS = 3;
    // 对齐 forge-1.20.1/src/main/java/com/merlinkitsune/astral_dice/item/sign/NancyLuSignItem.java:54
    public static final double PASSIVE_RANGE = 3.0;
    public static final int ACTIVE_DURATION_TICKS = 2400;
    public static final int HIDDEN_DURATION_TICKS = 600;
    // 对齐 neoforge-1.21.1/src/main/java/com/merlinkitsune/astral_dice/item/sign/NancyLuSignItem.java:54
    private static final String SIGN_ID = "astral_dice:nancy_lu_sign";

    public static final int ACTIVE_ATTACK_BONUS = 6;
    public static final int ENDER_PEARL_IMMUNE_TICKS = 20;

    public NancyLuSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        long now = player.level().getGameTime();

        // 主动攻击力加成到期
        if (now >= ModAttachments.getNancyLuActiveBonusUntil(player)) {
            ModAttachments.setNancyLuActiveBonus(player, 0);
            ModAttachments.setNancyLuActiveBonusUntil(player, 0);
            ModEffectRemoval.remove(player, Effects.holder(ModEffects.NANCY_LU_HACK.get()));
        }
        // 防御力折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值;被动类型为防御时护甲 +6)
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, "nancy_lu_def_armor", getDefenseBonus(player));
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        clearActiveInvisibility(player);
        ModAttachments.setNancyLuPassiveType(player, PASSIVE_NONE);
        ModAttachments.setNancyLuActiveBonus(player, 0);
        ModAttachments.setNancyLuActiveBonusUntil(player, 0);
        ModAttachments.setNancyLuEnderPearlImmuneUntil(player, 0);
        ModEffectRemoval.remove(player, Effects.holder(ModEffects.NANCY_LU_HACK.get()));
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(player, "nancy_lu_def_armor", 0);
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        long now = level.getGameTime();

        PlayerEffectProtection.apply(player, new MobEffectInstance(Effects.holder(ModEffects.NANCY_LU_STEALTH.get()),
                HIDDEN_DURATION_TICKS, 0, false, false, true));
        ModAttachments.setNancyLuHiddenUntil(player, now + HIDDEN_DURATION_TICKS);
        // 清除附近已经锁定该玩家的生物目标,确保“绝对无法被生物索敌”
        clearNearbyMobTargets(player);

        return InteractionResultHolder.success(stack);
    }

    // 以本次施法写入的时刻作为锁定硬上界。
    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        long hiddenUntil = ModAttachments.getNancyLuHiddenUntil(player);
        if (hiddenUntil <= now) return false;
        beginActiveLock(player, SIGN_ID, hiddenUntil);
        return true;
    }

    @Override
    protected boolean isGateEffectActive(Player player) {
        return isEquipped(player) && hasActiveInvisibility(player);
    }

    // 隐身状态下攻击敌对目标/玩家时调用:先解除隐身,再固定给 +6 攻击力(不消耗战斗牌)
    public static void onAttackWhileHidden(Player player) {
        if (player == null || player.level().isClientSide()) return;
        long now = player.level().getGameTime();
        if (!isHiddenLockActive(player)) return;

        clearActiveInvisibility(player);

        // 破隐奖励固定 +6 / 2:00:只有"攻击敌对目标并破除隐身"这一条路径给加成,
        // 按下主动本身与隐身自然到期都不给,也不消耗任何卡牌。
        ModAttachments.setNancyLuActiveBonus(player, ACTIVE_ATTACK_BONUS);
        ModAttachments.setNancyLuActiveBonusUntil(player, now + ACTIVE_DURATION_TICKS);
        PlayerEffectProtection.apply(player, new MobEffectInstance(Effects.holder(ModEffects.NANCY_LU_HACK.get()) ,
                ACTIVE_DURATION_TICKS, 0, false, true, true));
    }

    // 主动技能 ActionBar:完全隐身提示(注册到主动技能响应事件)
    @SubscribeEvent
    public static void onSignActiveTriggered(com.merlinkitsune.starengine.event.SignActiveTriggeredEvent event) {
        if (event.getSignStack().is(ModItems.NANCY_LU_SIGN.get())) {
            sendSignActionBar(event.getPlayer(), "msg.astral_dice.nancy_lu_active", HIDDEN_DURATION_TICKS / 20);
            event.setHandled();
        }
    }

    // === 被动 ===

    public static boolean isEquipped(Player player) {
        // 总闸门(骰子装备和卸除调整):未佩戴骰子 ⇒ 本件功能一律不生效(数值保留)
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.NANCY_LU_SIGN.get())).isPresent();
    }

    // 服务端索敌使用玩家级锁定的截止刻。
    public static boolean isHidden(Player player) {
        return player != null && !player.level().isClientSide() && isHiddenLockActive(player);
    }

    private static boolean isHiddenLockActive(Player player) {
        return SIGN_ID.equals(getSignActiveLockSignId(player)) && isSignActiveLocked(player);
    }

    /** 旧档仍有效的骇客锁定用剩余在线时长恢复，原版隐身继续独立计时。 */
    public static void restoreSavedInvisibility(Player player) {
        if (!SIGN_ID.equals(getSignActiveLockSignId(player)) || !isEquipped(player)) {
            clearActiveInvisibility(player);
            return;
        }
        if (ModAttachments.getNancyLuHiddenUntil(player) <= 0 || player.hasEffect(Effects.holder(ModEffects.NANCY_LU_STEALTH.get()))) return;
        MobEffectInstance legacy = player.getEffect(Effects.holder(MobEffects.INVISIBILITY));
        if (legacy == null) return;

        long lastSeen = ModAttachments.getSignActiveLockLastSeen(player);
        long savedAt = lastSeen > 0 ? lastSeen : player.level().getGameTime();
        long lockRemaining = Math.max(0L, ModAttachments.getSignActiveLockEnd(player) - savedAt);
        int legacyRemaining = legacy.isInfiniteDuration() ? HIDDEN_DURATION_TICKS : legacy.getDuration();
        int duration = (int) Math.min(Math.min(legacyRemaining, HIDDEN_DURATION_TICKS), lockRemaining);
        if (duration > 0) {
            PlayerEffectProtection.apply(player, new MobEffectInstance(Effects.holder(ModEffects.NANCY_LU_STEALTH.get()), duration,
                    0, false, false, true));
            // 旧主动隐藏粒子，且效果时长与保存的锁只差至多一刻。其它原版实例继续独立保留。
            if (!legacy.isInfiniteDuration() && legacy.getAmplifier() == 0 && !legacy.isAmbient()
                    && !legacy.isVisible() && legacy.showIcon()
                    && Math.abs(lockRemaining - legacy.getDuration()) <= 1) {
                PlayerEffectProtection.removeNow(player, Effects.holder(MobEffects.INVISIBILITY));
            }
        }
    }

    public static void clearActiveInvisibility(Player player) {
        if (ModAttachments.getNancyLuHiddenUntil(player) > 0) {
            ModAttachments.setNancyLuHiddenUntil(player, 0);
        }
        if (player.hasEffect(Effects.holder(ModEffects.NANCY_LU_STEALTH.get()))) {
            PlayerEffectProtection.removeNow(player, Effects.holder(ModEffects.NANCY_LU_STEALTH.get()));
        }
    }

    // 客户端使用已同步的隐身效果和标记，不读取服务端截止刻。
    public static boolean isHiddenClient(Player player) {
        return player != null && hasActiveInvisibility(player);
    }

    private static boolean hasActiveInvisibility(Player player) {
        return ModAttachments.getNancyLuHiddenUntil(player) > 0 && player.hasEffect(Effects.holder(ModEffects.NANCY_LU_STEALTH.get()));
    }

    /** 原版隐身旗标只依赖实际生效的效果，由技能锁负责清除。 */
    public static boolean hasCloakEffect(Player player) {
        return player.hasEffect(Effects.holder(ModEffects.NANCY_LU_STEALTH.get()));
    }

    public static int getAttackBonus(Player player) {
        return isEquipped(player) && ModAttachments.getNancyLuPassiveType(player) == PASSIVE_ATTACK
                ? PASSIVE_BONUS : 0;
    }

    public static int getDefenseBonus(Player player) {
        return isEquipped(player) && ModAttachments.getNancyLuPassiveType(player) == PASSIVE_DEFENSE
                ? PASSIVE_BONUS : 0;
    }

    public static int getActiveAttackBonus(Player player) {
        if (!isEquipped(player)) return 0;
        if (player.hasEffect(Effects.holder(ModEffects.NANCY_LU_HACK.get()))) {
            return ModAttachments.getNancyLuActiveBonus(player);
        }
        return 0;
    }

    // 骰神赐福结束时调用:刷新被动类型(覆盖旧类型,不能叠加)
    public static void onDiceBlessingEnded(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        boolean hostileNearby = !player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(PASSIVE_RANGE),
                e -> PartyRelations.isHostileTo(player, e) && e.isAlive()).isEmpty();
        if (hostileNearby) {
            ModAttachments.setNancyLuPassiveType(player, PASSIVE_DEFENSE);
        } else {
            ModAttachments.setNancyLuPassiveType(player, PASSIVE_ATTACK);
            RandomCardHandler.giveCardTo(player, RandomCardHandler.CardCategory.BATTLE);
        }
    }

    // === 主动辅助 ===

    // 清除附近已把该玩家设为目标生物的仇恨
    private static void clearNearbyMobTargets(Player player) {
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(64.0), mob -> mob.getTarget() == player)) {
            mob.setTarget(null);
        }
    }

    // 骇客立牌:完全隐身状态下攻击敌对目标 → 解除隐身并获得固定攻击力加成
    @SubscribeEvent
    public static void onNancyLuAttackWhileHidden(
            com.merlinkitsune.astral_dice.platform.event.entity.player.AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!NancyLuSignItem.isEquipped(player)) return;
        net.minecraft.world.entity.Entity target = event.getTarget();
        // 敌对判定统一走带上下文的两参重载(全局规则):只有"非同队且曾主动攻击过本玩家的玩家"才算敌对,
        // 不再"任意玩家都算"(旧写法 `|| target instanceof Player` 会把队友与无关玩家也当作可攻击目标)
        if (!PartyRelations.isHostileTo(player, target)) return;
        NancyLuSignItem.onAttackWhileHidden(player);
    }


    // 骇客立牌:任何攻击行为(含远程/投掷物/魔法)命中敌对目标时,同样解除隐身并获得固定攻击力加成
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onNancyLuAnyAttackWhileHidden(LivingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (player == event.getEntity()) return;
        LivingEntity victim = event.getEntity();
        // 同上:两参判定取代旧的 `|| victim instanceof Player`(队友/无关玩家不再算敌对)
        if (!PartyRelations.isHostileTo(player, victim)) return;
        if (!isEquipped(player)) return;
        onAttackWhileHidden(player);
    }

    // 骇客立牌:末影珍珠落地时记录短时免疫窗口,免疫随后的传送摔落伤害
    @SubscribeEvent
    public static void onNancyLuEnderPearlImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof net.minecraft.world.entity.projectile.ThrownEnderpearl pearl
                && pearl.getOwner() instanceof Player player
                && NancyLuSignItem.isEquipped(player)) {
            ModAttachments.setNancyLuEnderPearlImmuneUntil(player,
                    player.level().getGameTime() + com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.ENDER_PEARL_IMMUNE_TICKS);
        }
    }


    // 骇客立牌:免疫末影珍珠传送产生的摔落伤害
    // 必须在伤害判定最前置处"取消",而不是把伤害改成 0:
    // LivingAttackEvent 由 ForgeHooks.onLivingAttack 在 LivingEntity.hurt 的
    // 第一条语句派发(Forge 47.4.10 LivingEntity.java:1089,先于 isInvulnerableTo
    // 与全部伤害处理),取消后 hurt 直接 return false,于是
    // invulnerableTime/hurtDuration/hurtTime 不被赋值、不 markHurt(无击退同步)、
    // 不 indicateDamage(即不发送 ClientboundHurtAnimationPacket,无红屏与屏幕震动)、
    // 不 playHurtSound(无受伤音效)。旧实现只 setAmount(0),hurt 仍走完整个流程
    // 并播放全部受伤反馈。
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onNancyLuEnderPearlDamage(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (!NancyLuSignItem.isEquipped(player)) return;
        if (!event.getSource().is(net.minecraft.world.damagesource.DamageTypes.FALL)) return;
        if (player.level().getGameTime() < ModAttachments.getNancyLuEnderPearlImmuneUntil(player)) {
            event.setCanceled(true);
        }
    }

    // 2026-11-11 P1 补齐：与 P0 同口径的机器可读拒绝。
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("nancylu", owner, "needs_player_card_channel");
    }
}
