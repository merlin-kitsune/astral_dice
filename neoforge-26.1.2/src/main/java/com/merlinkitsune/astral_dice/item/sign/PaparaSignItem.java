package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.neoforged.fml.common.EventBusSubscriber;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.EventPriority;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

/**
 * 吸血鬼立牌(命名:papara)。
 * 被动:生命值 ≤ 最大生命值一半时,攻击力/防御力 +3(血量高于一半后效果消失,动态判断)。
 * 主动：在汲取期间从符合条件的击杀和敌对伤害中回血。
 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class PaparaSignItem extends BaseSignItem {
    public PaparaSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        // 主动:获得"汲取"效果 2:00(visible=true 使效果图标在 HUD 正常显示)
        PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.PAPARA_BITE, 2400, 0, false, true, true));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        // 被动:半血时防御力 +3 → 护甲 +6(动态判断,经 ARMOR 属性生效)
        boolean active = holder.getHealth() <= holder.getMaxHealth() / 2.0f;
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                holder, "papara_def_armor", active ? SignSkillUpgrade.PAPARA_POWER.value(stack, 3) : 0);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(player, "papara_def_armor", 0);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(holder, "papara_def_armor", 0);
        com.merlinkitsune.starengine.event.ModEffectRemoval.remove(holder, ModEffects.PAPARA_BITE);
        com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem.reconcileArmor(holder);
    }

    // 第二批「三态化」:主动施加 "汲取" 2:00 ⇒ 进入锁定(生效中)态;锁定结束才起主动技能冷却
    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        net.minecraft.world.effect.MobEffectInstance instance = player.getEffect(ModEffects.PAPARA_BITE);
        if (instance == null) return false;
        Attempt.begin(player, "bite").forTicks(instance.getDuration());
        beginActiveLock(player, "astral_dice:papara_sign", now + instance.getDuration());
        return true;
    }

    // 门控效果实例仍在:效果被外力提前移除时锁定提前结束(硬上界不延长)
    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(ModEffects.PAPARA_BITE);
    }

    @Override
    protected int actorLockTicks(LivingEntity actor) {
        var effect = actor.getEffect(ModEffects.PAPARA_BITE);
        return effect == null ? 0 : Math.max(0, effect.getDuration());
    }

    private static final String HURT_HEAL_READY = "astral_dice:papara_hurt_heal_ready";
    private static final int HURT_HEAL_INTERVAL = 100;
    private static final Tier1SignLogic.BiteTracker<LivingEntity, DamageSource> PENDING_BITE_KILLS =
            new Tier1SignLogic.BiteTracker<>();

    public static void onHealthDamage(LivingEntity victim, DamageSource source, float damage) {
        if (victim.isAlive() && hasBite(victim)
                && DiceCombatEvents.isHostileAttack(victim, source)) {
            long now = victim.level().getGameTime();
            var data = victim.getPersistentData();
            if (now >= data.getLongOr(HURT_HEAL_READY, 0L)) {
                data.putLong(HURT_HEAL_READY, now + HURT_HEAL_INTERVAL);
                float before = victim.getHealth();
                victim.heal(damage * 0.5F);
                if (victim instanceof Player player) {
                    var biteRun = Attempt.find(player, "bite");
                    if (biteRun != null && player.getHealth() > before && source.getEntity() != null)
                        biteRun.targets.add(source.getEntity().getUUID());
                }
            }
        }
        // 26.1.2 sends LivingDeathEvent before LivingDamageEvent.Post.
        var kill = PENDING_BITE_KILLS.consume(victim, source, victim.level().getGameTime());
        if (kill != null && victim.isDeadOrDying()
                && source.getEntity() instanceof LivingEntity killer && killer.isAlive() && hasBite(killer)) {
            float before = killer.getHealth();
            killer.heal(damage * 0.5F);
            if (killer instanceof Player player) {
                var biteRun = Attempt.find(player, "bite");
                if (biteRun != null && biteRun.targets.contains(victim.getUUID()) && player.getHealth() > before)
                    Adv.award(player, "h39");
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBiteKill(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        if (!victim.level().isClientSide() && victim.getMaxHealth() >= 20.0F
                && source.getEntity() instanceof LivingEntity killer && killer != victim && hasBite(killer)) {
            PENDING_BITE_KILLS.record(victim, source, 0.0F, victim.level().getGameTime());
        }
    }

    @SubscribeEvent
    public static void onServerTickPost(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        PENDING_BITE_KILLS.purgeTickEnd();
    }

    @SubscribeEvent
    public static void onServerStopping(net.neoforged.neoforge.event.server.ServerStoppingEvent event) {
        PENDING_BITE_KILLS.clear();
    }

    public static boolean hasBite(Player player) {
        return hasBite((LivingEntity) player);
    }

    public static boolean hasBite(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.PAPARA_SIGN.get())
                && holder.hasEffect(ModEffects.PAPARA_BITE);
    }

    public static boolean isBiteActiveForChips(LivingEntity holder) {
        if (holder == null) return false;
        return holder instanceof Player ? holder.hasEffect(ModEffects.PAPARA_BITE) : hasBite(holder);
    }


    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        if (owner == null || owner.level().isClientSide()) return false;
        if (SignEquipCheck.findActiveSign(owner, this).isEmpty()) return false;
        if (!PlayerEffectProtection.apply(owner, new MobEffectInstance(ModEffects.PAPARA_BITE, 2400, 0, false, true, true))) {
            return false;
        }
        return SignEntitySkills.ok("papara", owner, 2400);
    }
}
