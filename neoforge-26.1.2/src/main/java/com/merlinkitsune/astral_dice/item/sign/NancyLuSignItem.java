package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.event.ModEffectRemoval;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import com.merlinkitsune.astral_dice.event.SkillTeleport;
import net.minecraft.world.phys.Vec3;

/** 远程侵入与网络防火墙的目标选择、隐身及攻击加成。 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class NancyLuSignItem extends BaseSignItem implements SignHooks.BlessingEnded {
    public static final int PASSIVE_NONE = 0;
    public static final int PASSIVE_BOTH = 1;
    public static final int PASSIVE_BONUS = 3;
    public static final double PASSIVE_RANGE = 6.0;
    private static final String SIGN_ID = "astral_dice:nancy_lu_sign";
    private static final String PASSIVE_DEFENSE_KEY = "nancy_lu_def_armor";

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
        // 防御力折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值;按当前被动加成更新)
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, PASSIVE_DEFENSE_KEY, getDefenseBonus(player));
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        Attempt.take(player, "firewall");
        super.clearSignData(player, stack);
        clearActiveInvisibility(player);
        setPassiveBonus(player, false);
        ModAttachments.setNancyLuActiveBonus(player, 0);
        ModAttachments.setNancyLuActiveBonusUntil(player, 0);
        ModAttachments.setNancyLuEnderPearlImmuneUntil(player, 0);
        ModEffectRemoval.remove(player, ModEffects.NANCY_LU_HACK);
    }

    public static final String ACTION_ID = "nancy_lu_infiltrate";

    public static boolean isTeleportTarget(Player caster, LivingEntity target) {
        return target != caster && PartyRelations.isHostileTo(caster, target);
    }

    static {
        com.merlinkitsune.starengine.target.TargetSelectionRegistry.register(
                new com.merlinkitsune.starengine.target.TargetSelectionAction() {
                    @Override
                    public String id() {
                        return ACTION_ID;
                    }

                    @Override
                    public com.merlinkitsune.starengine.api.target.TargetType targetType() {
                        return com.merlinkitsune.starengine.api.target.TargetType.ENEMY_OR_RIVAL;
                    }

                    @Override
                    public void apply(net.minecraft.server.level.ServerPlayer player, LivingEntity target) {
                        var safe = DorothySignItem.findSafeSpot(target);
                        if (safe == null) {
                            com.merlinkitsune.starengine.target.SignSelectionGate.take(player, ACTION_ID);
                            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED,
                                    "msg.astral_dice.dorothy_no_spot");
                            return;
                        }
                        if (!SkillTeleport.move(player, (net.minecraft.server.level.ServerLevel) target.level(),
                                Vec3.atBottomCenterOf(safe), false)) {
                            com.merlinkitsune.starengine.target.SignSelectionGate.take(player, ACTION_ID);
                            return;
                        }
                        boolean applied = PlayerEffectProtection.apply(player,
                                new MobEffectInstance(ModEffects.HIRO_STEALTH,
                                        SignSkillUpgrade.NANCY_HIDDEN_TICKS.value(player, HIDDEN_DURATION_TICKS), 0, false, false, true));
                        MobEffectInstance stealth = player.getEffect(ModEffects.HIRO_STEALTH);
                        if (applied && stealth != null) {
                            Attempt.take(player, "firewall");
                            ModAttachments.setNancyLuHiddenUntil(player, player.level().getGameTime() + stealth.getDuration());
                            beginActiveLock(player, SIGN_ID, 0L);
                            recordActiveCooldown(player, SIGN_ID, true);
                            clearNearbyMobTargets(player);
                            com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem.onActiveSkillUsed(player);
                        } else {
                            com.merlinkitsune.starengine.target.SignSelectionGate.take(player, ACTION_ID);
                        }
                    }
                });
    }

    @Override
    protected String selectorActionId() {
        return ACTION_ID;
    }

    // 只读取主动施加的隐身效果，原版药水无法延长锁定。
    @Override
    protected boolean isGateEffectActive(Player player) {
        return ModAttachments.getNancyLuHiddenUntil(player) > 0 && player.hasEffect(ModEffects.HIRO_STEALTH);
    }

    // 隐身状态下攻击任意目标时调用:先解除隐身,再固定给 +6 攻击力(不消耗战斗牌)
    public static void onAttackWhileHidden(Player player) {
        if (player == null || player.level().isClientSide()) return;
        long now = player.level().getGameTime();
        if (!isHiddenLockActive(player)) return;

        clearActiveInvisibility(player);

        // 破隐奖励固定 +6 / 2:00:只有"攻击并破除隐身"这一条路径给加成,
        // 按下主动本身与隐身自然到期都不给,也不消耗任何卡牌。
        ModAttachments.setNancyLuActiveBonus(player, ACTIVE_ATTACK_BONUS);
        if (Attempt.take(player, "firewall") != null) Adv.award(player, "h42");
        ModAttachments.setNancyLuActiveBonusUntil(player, now + ACTIVE_DURATION_TICKS);
        PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.NANCY_LU_HACK,
                ACTIVE_DURATION_TICKS, 0, false, true, true));
    }

    // 主动技能 ActionBar:完全隐身提示(注册到主动技能响应事件)
    @SubscribeEvent
    public static void onSignActiveTriggered(com.merlinkitsune.starengine.event.SignActiveTriggeredEvent event) {
        if (event.getSignStack().is(ModItems.NANCY_LU_SIGN.get())) {
            sendSignActionBar(event.getPlayer(), "msg.astral_dice.nancy_lu_active", SignSkillUpgrade.NANCY_HIDDEN_TICKS.value(event.getPlayer(), HIDDEN_DURATION_TICKS) / 20);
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

    // 是否处于完全隐身(绝对无法被生物索敌)状态
    public static boolean isHidden(Player player) {
        if (player == null || player.level().isClientSide()) return false;
        if (HiroSignItem.isStealthed(player)) return true;
        if (!isEquipped(player)) return false;
        return isHiddenLockActive(player);
    }

    /** 恢复旧存档里仍有效的骇客锁。原版隐身可能来自药水或其他模组，保持其原有计时。 */
    public static void restoreSavedInvisibility(Player player) {
        long markedUntil = ModAttachments.getNancyLuHiddenUntil(player);
        if (markedUntil <= 0) return;
        if (!SIGN_ID.equals(getSignActiveLockSignId(player))) {
            ModAttachments.setNancyLuHiddenUntil(player, 0);
            return;
        }
        if (player.hasEffect(ModEffects.HIRO_STEALTH)) return;
        MobEffectInstance legacy = player.getEffect(MobEffects.INVISIBILITY);
        if (legacy == null) return;

        long lastSeen = ModAttachments.getSignActiveLockLastSeen(player);
        long restoredAt = lastSeen > 0 ? lastSeen : player.level().getGameTime();
        long remaining = ModAttachments.getSignActiveLockEnd(player) - restoredAt;
        int maximum = SignSkillUpgrade.NANCY_HIDDEN_TICKS.value(player, HIDDEN_DURATION_TICKS);
        long limit = legacy.isInfiniteDuration() ? maximum : Math.min(maximum, legacy.getDuration());
        int restoredDuration = (int) Math.min(limit, Math.max(0, remaining));
        if (restoredDuration > 0) {
            // 旧存档没有记录原版隐身的来源，保留原版效果并单独恢复立牌状态。
            player.addEffect(new MobEffectInstance(ModEffects.HIRO_STEALTH, restoredDuration,
                    0, false, false, true));
        }
    }

    /** 结束骇客自己的隐身与同步标记，原版隐身效果仍由原版处理。 */
    static void clearActiveInvisibility(Player player) {
        if (ModAttachments.getNancyLuHiddenUntil(player) <= 0) return;
        ModAttachments.setNancyLuHiddenUntil(player, 0);
        PlayerEffectProtection.removeNow(player, ModEffects.HIRO_STEALTH);
    }

    private static boolean isHiddenLockActive(Player player) {
        return ModAttachments.getNancyLuHiddenUntil(player) > 0
                && SIGN_ID.equals(getSignActiveLockSignId(player))
                && isSignActiveLocked(player);
    }

    // 客户端使用已同步的标记和隐身效果。锁定的实际截止时间由服务端维护。
    public static boolean isHiddenClient(Player player) {
        if (HiroSignItem.isStealthed(player)) return true;
        return CurioSlotUtil.hasDiceEquipped(player) && ModAttachments.getNancyLuHiddenUntil(player) > 0
                && player.hasEffect(ModEffects.HIRO_STEALTH);
    }

    public static int getAttackBonus(Player player) {
        return isEquipped(player) && ModAttachments.getNancyLuPassiveType(player) == PASSIVE_BOTH
                ? PASSIVE_BONUS : 0;
    }

    public static int getDefenseBonus(Player player) {
        return isEquipped(player) && ModAttachments.getNancyLuPassiveType(player) == PASSIVE_BOTH
                ? PASSIVE_BONUS : 0;
    }

    public static int getActiveAttackBonus(Player player) {
        if (!isEquipped(player)) return 0;
        if (player.hasEffect(ModEffects.NANCY_LU_HACK)) {
            return ModAttachments.getNancyLuActiveBonus(player);
        }
        return 0;
    }

    // 每次赐福结束先收回旧加成，再按此刻的隐身状态和周围生物判定。
    public static void onDiceBlessingEnded(Player player) {
        if (player == null || player.level().isClientSide() || !isEquipped(player)) return;
        setPassiveBonus(player, false);
        if (!isHidden(player) && !nearbyEnemies(player, SignSkillUpgrade.NANCY_PASSIVE_RANGE.value(player, (int) PASSIVE_RANGE)).isEmpty()) return;

        setPassiveBonus(player, true);
        RandomCardHandler.giveCardTo(player, RandomCardHandler.CardCategory.BATTLE);
        if (isHidden(player) && !nearbyEnemies(player, SignSkillUpgrade.NANCY_PASSIVE_RANGE.value(player, (int) PASSIVE_RANGE)).isEmpty())
            Attempt.begin(player, "firewall");
    }

    private static java.util.List<Mob> nearbyEnemies(Player player, double range) {
        return RadiusTargets.find(player.level(), Mob.class, player.position(), range,
                mob -> mob.isAlive()
                        && PartyRelations.isHostileTo(player, mob));
    }

    private static void setPassiveBonus(Player player, boolean enabled) {
        ModAttachments.setNancyLuPassiveType(player, enabled ? PASSIVE_BOTH : PASSIVE_NONE);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, PASSIVE_DEFENSE_KEY, enabled ? PASSIVE_BONUS : 0);
    }

    // === 主动辅助 ===

    // 清除附近已把该玩家设为目标生物的仇恨
    static void clearNearbyMobTargets(Player player) {
        for (Mob mob : RadiusTargets.find(player.level(), Mob.class, player.position(), 64.0, mob -> mob.getTarget() == player)) {
            mob.setTarget(null);
        }
    }

    // 骇客立牌:完全隐身状态下攻击任意目标 → 解除隐身并获得固定攻击力加成
    @SubscribeEvent
    public static void onNancyLuAttackWhileHidden(
            net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!NancyLuSignItem.isEquipped(player)) return;
        NancyLuSignItem.onAttackWhileHidden(player);
    }


    // 骇客立牌:任何攻击行为(含远程/投掷物/魔法)命中目标时,同样解除隐身并获得固定攻击力加成
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onNancyLuAnyAttackWhileHidden(LivingDamageEvent.Pre event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (player == event.getEntity()) return;
        NancyLuSignItem.onAttackWhileHidden(player);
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

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("nancylu", owner, "needs_player_card_channel");
    }
}
