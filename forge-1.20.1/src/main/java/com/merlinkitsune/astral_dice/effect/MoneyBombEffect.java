package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/** 可通过星币转账传递的金钱炸弹。效果的剩余时长就是引信。 */
public final class MoneyBombEffect extends MobEffect {
    private static final int FUSE_TICKS = 3 * 60 * 20;
    private static final double RADIUS = 4.0D;
    private static final float DAMAGE = 8.0F;

    public MoneyBombEffect() {
        super(MobEffectCategory.NEUTRAL, 0xDFAC49);
    }

    public static void arm(ServerPlayer player) {
        arm((LivingEntity) player);
    }

    public static void arm(LivingEntity player) {
        if (applyFuse(player, FUSE_TICKS)) {
            playFuse(player);
        }
    }

    /** 两人都持有炸弹时，各自保留自己的引信。 */
    public static void transfer(ServerPlayer sender, ServerPlayer recipient) {
        if (!sender.isAlive()) {
            return;
        }
        var effect = ModEffects.MONEY_BOMB.get();
        MobEffectInstance bomb = sender.getEffect(effect);
        if (bomb == null || !applyFuse(recipient, bomb.getDuration())) {
            return;
        }
        PlayerEffectProtection.removeNow(sender, effect);
        if (sender.hasEffect(effect)) {
            PlayerEffectProtection.removeNow(recipient, effect);
            return;
        }
        playFuse(recipient);
        ChatNotices.sendToOther(sender, recipient, "msg.astral_dice.money_bomb_received", sender.getDisplayName());
    }

    private static boolean applyFuse(LivingEntity player, int duration) {
        var effect = ModEffects.MONEY_BOMB.get();
        if (duration <= 0 || !player.isAlive() || player.hasEffect(effect)) {
            return false;
        }
        return PlayerEffectProtection.apply(player, new MobEffectInstance(effect, duration, 0, false, false, true));
    }

    private static void playFuse(LivingEntity player) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CREEPER_PRIMED, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration == 1;
    }

    @Override
    public void applyEffectTick(LivingEntity holder, int amplifier) {
        if (holder instanceof ServerPlayer player && player.isAlive() && player.level() instanceof ServerLevel level) {
            var effectId = ForgeRegistries.MOB_EFFECTS.getKey(ModEffects.MONEY_BOMB.get());
            EffectTimerGuard.forget(player, effectId.toString());
            detonate(level, player);
        } else if (holder.isAlive() && !(holder instanceof net.minecraft.world.entity.player.Player)
                && holder.level() instanceof ServerLevel world
                && com.merlinkitsune.starengine.api.party.PartyApi.companionOwner(holder).isPresent()) {
            detonate(world, holder);
        }
    }

    private static void detonate(ServerLevel level, LivingEntity holder) {
        double x = holder.getX();
        double y = holder.getY(0.5D);
        double z = holder.getZ();
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.0F);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, holder.getBoundingBox().inflate(RADIUS),
                nearby -> nearby != holder && nearby.isAlive() && nearby.distanceToSqr(holder) <= RADIUS * RADIUS)) {
            damage(level, victim);
        }
        damage(level, holder);
    }

    private static void damage(ServerLevel level, LivingEntity victim) {
        var source = ModDamageTypes.moneyBomb(level, victim);
        victim.hurt(source, DAMAGE);
    }
}
