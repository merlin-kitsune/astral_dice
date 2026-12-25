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
import com.merlinkitsune.astral_dice.network.ChatNotices;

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
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        long now = holder.level().getGameTime();

        // 主动攻击力加成到期
        if (now >= ModAttachments.getNancyLuActiveBonusUntil(holder)) {
            ModAttachments.setNancyLuActiveBonus(holder, 0);
            ModAttachments.setNancyLuActiveBonusUntil(holder, 0);
            ModEffectRemoval.remove(holder, ModEffects.NANCY_LU_HACK);
        }
        if (!(holder instanceof Player) && ModAttachments.getNancyLuHiddenUntil(holder) > 0
                && !holder.hasEffect(ModEffects.HIRO_STEALTH)) {
            ModAttachments.setNancyLuHiddenUntil(holder, 0);
        }
        // 防御力折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值;按当前被动加成更新)
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                holder, PASSIVE_DEFENSE_KEY, getDefenseBonus(holder));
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

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        clearActiveInvisibility(holder);
        setPassiveBonus(holder, false);
        ModAttachments.setNancyLuActiveBonus(holder, 0);
        ModAttachments.setNancyLuActiveBonusUntil(holder, 0);
        ModAttachments.setNancyLuEnderPearlImmuneUntil(holder, 0);
        ModEffectRemoval.remove(holder, ModEffects.NANCY_LU_HACK);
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

    @Override
    protected int actorLockTicks(LivingEntity actor) {
        if (ModAttachments.getNancyLuHiddenUntil(actor) <= 0) return 0;
        MobEffectInstance stealth = actor.getEffect(ModEffects.HIRO_STEALTH);
        return stealth == null ? 0 : Math.max(0, stealth.getDuration());
    }

    public static boolean canActivateForEntity(LivingEntity actor) {
        if (actor == null || !actor.isAlive() || !isEquipped(actor)) return false;
        MobEffectInstance probe = new MobEffectInstance(ModEffects.HIRO_STEALTH,
                SignSkillUpgrade.NANCY_HIDDEN_TICKS.value(actor, HIDDEN_DURATION_TICKS), 0, false, false, true);
        return actor.canBeAffected(probe) && SignControls.replacesActive(actor, probe);
    }

    public static boolean activateAt(LivingEntity actor, LivingEntity target) {
        if (actor == null || target == null || actor.level().isClientSide() || !isEquipped(actor)) return false;
        if (!(target.level() instanceof net.minecraft.server.level.ServerLevel targetLevel)) return false;
        MobEffectInstance stealthEffect = new MobEffectInstance(ModEffects.HIRO_STEALTH,
                SignSkillUpgrade.NANCY_HIDDEN_TICKS.value(actor, HIDDEN_DURATION_TICKS), 0, false, false, true);
        if (!actor.canBeAffected(stealthEffect) || !SignControls.replacesActive(actor, stealthEffect)) return false;
        var safe = DorothySignItem.findSafeSpot(target);
        if (safe == null) return false;
        Vec3 origin = actor.position();
        if (!SkillTeleport.moveActor(actor, targetLevel, Vec3.atBottomCenterOf(safe), false)) return false;
        boolean applied = PlayerEffectProtection.apply(actor, stealthEffect);
        MobEffectInstance stealth = actor.getEffect(ModEffects.HIRO_STEALTH);
        if (!applied || stealth == null) {
            actor.teleportTo(origin.x, origin.y, origin.z);
            actor.resetFallDistance();
            return false;
        }
        ModAttachments.setNancyLuHiddenUntil(actor, actor.level().getGameTime() + stealth.getDuration());
        clearNearbyMobTargets(actor);
        return SignEntitySkills.ok("nancy_lu", actor, stealth.getDuration());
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

    public static void onAttackWhileHidden(LivingEntity actor) {
        if (actor instanceof Player player) {
            onAttackWhileHidden(player);
            return;
        }
        if (actor == null || actor.level().isClientSide() || !isEquipped(actor)) return;
        long now = actor.level().getGameTime();
        if (!isHiddenLockActive(actor)) return;

        clearActiveInvisibility(actor);

        ModAttachments.setNancyLuActiveBonus(actor, ACTIVE_ATTACK_BONUS);
        ModAttachments.setNancyLuActiveBonusUntil(actor, now + ACTIVE_DURATION_TICKS);
        PlayerEffectProtection.apply(actor, new MobEffectInstance(ModEffects.NANCY_LU_HACK,
                ACTIVE_DURATION_TICKS, 0, false, true, true));
    }

    // 主动技能 ActionBar:完全隐身提示(注册到主动技能响应事件)
    @SubscribeEvent
    public static void onSignActiveTriggered(com.merlinkitsune.starengine.event.SignActiveTriggeredEvent event) {
        if (event.getSignStack().is(ModItems.NANCY_LU_SIGN.get())) {
            ChatNotices.send(event.getPlayer(), "msg.astral_dice.nancy_lu_active", SignSkillUpgrade.NANCY_HIDDEN_TICKS.value(event.getPlayer(), HIDDEN_DURATION_TICKS) / 20);
            event.setHandled();
        }
    }

    // === 被动 ===

    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.NANCY_LU_SIGN.get());
    }

    // 是否处于完全隐身(绝对无法被生物索敌)状态
    public static boolean isHidden(Player player) {
        return isHidden((LivingEntity) player);
    }

    public static boolean isHidden(LivingEntity actor) {
        if (actor == null || actor.level().isClientSide()) return false;
        if (HiroSignItem.isStealthed(actor)) return true;
        if (!isEquipped(actor)) return false;
        return isHiddenLockActive(actor);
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
        clearActiveInvisibility((LivingEntity) player);
    }

    static void clearActiveInvisibility(LivingEntity player) {
        if (ModAttachments.getNancyLuHiddenUntil(player) <= 0) return;
        ModAttachments.setNancyLuHiddenUntil(player, 0);
        PlayerEffectProtection.removeNow(player, ModEffects.HIRO_STEALTH);
    }

    private static boolean isHiddenLockActive(Player player) {
        return ModAttachments.getNancyLuHiddenUntil(player) > 0
                && SIGN_ID.equals(getSignActiveLockSignId(player))
                && isSignActiveLocked(player);
    }

    private static boolean isHiddenLockActive(LivingEntity actor) {
        if (actor instanceof Player player) return isHiddenLockActive(player);
        return ModAttachments.getNancyLuHiddenUntil(actor) > 0
                && actor.hasEffect(ModEffects.HIRO_STEALTH);
    }

    // 客户端使用已同步的标记和隐身效果。锁定的实际截止时间由服务端维护。
    public static boolean isHiddenClient(Player player) {
        if (HiroSignItem.isStealthed(player)) return true;
        return CurioSlotUtil.hasDiceEquipped(player) && ModAttachments.getNancyLuHiddenUntil(player) > 0
                && player.hasEffect(ModEffects.HIRO_STEALTH);
    }

    public static int getAttackBonus(Player player) {
        return getAttackBonus((LivingEntity) player);
    }

    public static int getAttackBonus(LivingEntity holder) {
        return isEquipped(holder) && ModAttachments.getNancyLuPassiveType(holder) == PASSIVE_BOTH
                ? PASSIVE_BONUS : 0;
    }

    public static int getDefenseBonus(Player player) {
        return getDefenseBonus((LivingEntity) player);
    }

    public static int getDefenseBonus(LivingEntity holder) {
        return isEquipped(holder) && ModAttachments.getNancyLuPassiveType(holder) == PASSIVE_BOTH
                ? PASSIVE_BONUS : 0;
    }

    public static int getActiveAttackBonus(Player player) {
        return getActiveAttackBonus((LivingEntity) player);
    }

    public static int getActiveAttackBonus(LivingEntity holder) {
        if (!isEquipped(holder)) return 0;
        if (holder.hasEffect(ModEffects.NANCY_LU_HACK)) {
            return ModAttachments.getNancyLuActiveBonus(holder);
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

    public static void onDiceBlessingEnded(LivingEntity actor) {
        if (actor instanceof Player player) {
            onDiceBlessingEnded(player);
            return;
        }
        if (actor == null || actor.level().isClientSide() || !isEquipped(actor)) return;
        setPassiveBonus(actor, false);
        if (!isHidden(actor) && !nearbyEnemies(actor, SignSkillUpgrade.NANCY_PASSIVE_RANGE.value(actor, (int) PASSIVE_RANGE)).isEmpty()) return;

        setPassiveBonus(actor, true);
        RandomCardHandler.giveCardTo(actor, RandomCardHandler.CardCategory.BATTLE);
    }

    private static java.util.List<Mob> nearbyEnemies(Player player, double range) {
        return RadiusTargets.find(player.level(), Mob.class, player.position(), range,
                mob -> mob.isAlive()
                        && PartyRelations.isHostileTo(player, mob));
    }

    private static java.util.List<Mob> nearbyEnemies(LivingEntity actor, double range) {
        return RadiusTargets.find(actor.level(), Mob.class, actor.position(), range,
                mob -> mob.isAlive()
                        && PartyRelations.isHostileTo(actor, mob));
    }

    private static void setPassiveBonus(Player player, boolean enabled) {
        ModAttachments.setNancyLuPassiveType(player, enabled ? PASSIVE_BOTH : PASSIVE_NONE);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, PASSIVE_DEFENSE_KEY, enabled ? PASSIVE_BONUS : 0);
    }

    private static void setPassiveBonus(LivingEntity actor, boolean enabled) {
        ModAttachments.setNancyLuPassiveType(actor, enabled ? PASSIVE_BOTH : PASSIVE_NONE);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                actor, PASSIVE_DEFENSE_KEY, enabled ? PASSIVE_BONUS : 0);
    }

    // === 主动辅助 ===

    // 清除附近已把该实体设为目标生物的仇恨
    static void clearNearbyMobTargets(Player player) {
        clearNearbyMobTargets((LivingEntity) player);
    }

    static void clearNearbyMobTargets(LivingEntity holder) {
        for (Mob mob : RadiusTargets.find(holder.level(), Mob.class, holder.position(), 64.0, mob -> mob.getTarget() == holder)) {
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
    // HIGH 优先级确保非玩家近战破隐先于 DiceCombatEvents(NORMAL) 结算，使本次破隐攻击吃到 +6 攻击力加成。
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onNancyLuAnyAttackWhileHidden(LivingDamageEvent.Pre event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (attacker == event.getEntity()) return;
        if (!NancyLuSignItem.isEquipped(attacker)) return;
        NancyLuSignItem.onAttackWhileHidden(attacker);
    }

    // 骇客立牌:末影珍珠落地时记录短时免疫窗口,免疫随后的传送摔落伤害
    @SubscribeEvent
    public static void onNancyLuEnderPearlImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl pearl
                && pearl.getOwner() instanceof LivingEntity holder
                && NancyLuSignItem.isEquipped(holder)) {
            ModAttachments.setNancyLuEnderPearlImmuneUntil(holder,
                    holder.level().getGameTime() + com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.ENDER_PEARL_IMMUNE_TICKS);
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
        LivingEntity holder = event.getEntity();
        if (holder.level().isClientSide()) return;
        if (!NancyLuSignItem.isEquipped(holder)) return;
        if (!event.getSource().is(net.minecraft.world.damagesource.DamageTypes.FALL)) return;
        if (holder.level().getGameTime() < ModAttachments.getNancyLuEnderPearlImmuneUntil(holder)) {
            event.setCanceled(true);
        }
    }
    @Override
    public void handleDiceBlessingEnded(Player player) {
        onDiceBlessingEnded(player);
    }

    @Override
    public void handleDiceBlessingEnded(LivingEntity actor) {
        onDiceBlessingEnded(actor);
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("nancylu", owner, "needs_player_card_channel");
    }
}
