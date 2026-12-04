package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.api.combat.HostileTargets;
import com.merlinkitsune.starengine.event.ModEffectRemoval;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.neoforged.bus.api.SubscribeEvent;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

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
 * - 隐身期间攻击敌对目标并破除隐身时,固定获得 +6 攻击力,持续 2:00;
 * - 按下主动本身不给攻击力加成,隐身自然到期而未攻击同样不给;不消耗任何卡牌。
 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class NancyLuSignItem extends BaseSignItem implements SignHooks.BlessingEnded {
    public static final int PASSIVE_NONE = 0;
    public static final int PASSIVE_ATTACK = 1;
    public static final int PASSIVE_DEFENSE = 2;
    public static final int PASSIVE_BONUS = 3;
    public static final double PASSIVE_RANGE = 3.0;
    private static final String SIGN_ID = "astral_dice:nancy_lu_sign";

    public static final int ACTIVE_ATTACK_BONUS = 6;
    public static final int ACTIVE_DURATION_TICKS = 2400;
    public static final int HIDDEN_DURATION_TICKS = 600;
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
            ModEffectRemoval.remove(player, ModEffects.NANCY_LU_HACK);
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
        ModEffectRemoval.remove(player, ModEffects.NANCY_LU_HACK);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(player, "nancy_lu_def_armor", 0);
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        long now = level.getGameTime();

        PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.NANCY_LU_STEALTH,
                HIDDEN_DURATION_TICKS, 0, false, false, true));
        ModAttachments.setNancyLuHiddenUntil(player, now + HIDDEN_DURATION_TICKS);
        // 清除附近已经锁定该玩家的生物目标,确保“绝对无法被生物索敌”
        clearNearbyMobTargets(player);

        return InteractionResult.SUCCESS;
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

    // 隐身状态下攻击敌对目标时调用:先解除隐身,再固定给 +6 攻击力(不消耗战斗牌)
    public static void onAttackWhileHidden(Player player) {
        if (player == null || player.level().isClientSide()) return;
        long now = player.level().getGameTime();
        if (!isHiddenLockActive(player)) return;

        clearActiveInvisibility(player);

        // 破隐奖励固定 +6 / 2:00:只有"攻击敌对目标并破除隐身"这一条路径给加成,
        // 按下主动本身与隐身自然到期都不给,也不消耗任何卡牌。
        ModAttachments.setNancyLuActiveBonus(player, ACTIVE_ATTACK_BONUS);
        ModAttachments.setNancyLuActiveBonusUntil(player, now + ACTIVE_DURATION_TICKS);
        PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.NANCY_LU_HACK,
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
        if (ModAttachments.getNancyLuHiddenUntil(player) <= 0 || player.hasEffect(ModEffects.NANCY_LU_STEALTH)) return;
        MobEffectInstance legacy = player.getEffect(MobEffects.INVISIBILITY);
        if (legacy == null) return;

        long lastSeen = ModAttachments.getSignActiveLockLastSeen(player);
        long savedAt = lastSeen > 0 ? lastSeen : player.level().getGameTime();
        long lockRemaining = Math.max(0L, ModAttachments.getSignActiveLockEnd(player) - savedAt);
        int legacyRemaining = legacy.isInfiniteDuration() ? HIDDEN_DURATION_TICKS : legacy.getDuration();
        int duration = (int) Math.min(Math.min(legacyRemaining, HIDDEN_DURATION_TICKS), lockRemaining);
        if (duration > 0) {
            PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.NANCY_LU_STEALTH, duration,
                    0, false, false, true));
            // 旧主动隐藏粒子，且效果时长与保存的锁只差至多一刻。其它原版实例继续独立保留。
            if (!legacy.isInfiniteDuration() && legacy.getAmplifier() == 0 && !legacy.isAmbient()
                    && !legacy.isVisible() && legacy.showIcon()
                    && Math.abs(lockRemaining - legacy.getDuration()) <= 1) {
                PlayerEffectProtection.removeNow(player, MobEffects.INVISIBILITY);
            }
        }
    }

    public static void clearActiveInvisibility(Player player) {
        if (ModAttachments.getNancyLuHiddenUntil(player) > 0) {
            ModAttachments.setNancyLuHiddenUntil(player, 0);
        }
        if (player.hasEffect(ModEffects.NANCY_LU_STEALTH)) {
            PlayerEffectProtection.removeNow(player, ModEffects.NANCY_LU_STEALTH);
        }
    }

    // 客户端使用已同步的隐身效果和标记，不读取服务端截止刻。
    public static boolean isHiddenClient(Player player) {
        return player != null && hasActiveInvisibility(player);
    }

    private static boolean hasActiveInvisibility(Player player) {
        return ModAttachments.getNancyLuHiddenUntil(player) > 0 && player.hasEffect(ModEffects.NANCY_LU_STEALTH);
    }

    /** 原版隐身旗标只依赖实际生效的效果，由技能锁负责清除。 */
    public static boolean hasCloakEffect(Player player) {
        return player.hasEffect(ModEffects.NANCY_LU_STEALTH);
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
        if (player.hasEffect(ModEffects.NANCY_LU_HACK)) {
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
            net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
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
    public static void onNancyLuAnyAttackWhileHidden(LivingDamageEvent.Pre event) {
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
        if (event.getProjectile() instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl pearl
                && pearl.getOwner() instanceof Player player
                && NancyLuSignItem.isEquipped(player)) {
            ModAttachments.setNancyLuEnderPearlImmuneUntil(player,
                    player.level().getGameTime() + com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.ENDER_PEARL_IMMUNE_TICKS);
        }
    }


    // 骇客立牌:免疫末影珍珠传送产生的摔落伤害
    // 必须在伤害判定最前置处"取消",而不是把伤害改成 0:
    // LivingIncomingDamageEvent 由 CommonHooks.onEntityIncomingDamage 在
    // LivingEntity.hurt 压入 DamageContainer 后立即派发(NeoForge 21.1
    // LivingEntity.java:1152-1153),取消后 hurt 直接 return false,于是
    // invulnerableTime/hurtDuration/hurtTime 不被赋值、不 broadcastDamageEvent、
    // 不 markHurt(无击退同步)、不 indicateDamage(即不发送
    // ClientboundHurtAnimationPacket,无红屏与屏幕震动)、不 playHurtSound(无受伤音效)。
    // 旧实现只 setNewDamage(0),hurt 仍走完整个流程并播放全部受伤反馈。
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onNancyLuEnderPearlDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (!NancyLuSignItem.isEquipped(player)) return;
        if (!event.getSource().is(net.minecraft.world.damagesource.DamageTypes.FALL)) return;
        if (player.level().getGameTime() < ModAttachments.getNancyLuEnderPearlImmuneUntil(player)) {
            event.setCanceled(true);
        }
    }
    @Override
    public void handleDiceBlessingEnded(Player player) {
        onDiceBlessingEnded(player);
    }

    // 2026-11-11 P1 补齐：与 P0 同口径的机器可读拒绝。
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("nancylu", owner, "needs_player_card_channel");
    }
}
