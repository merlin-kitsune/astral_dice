package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.audio.ModSounds;
import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import com.merlinkitsune.astral_dice.combat.LivingPageImpact;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.combat.ForgeMeleeSettlement;
import com.merlinkitsune.astral_dice.combat.SpellDamageContext;
import com.merlinkitsune.astral_dice.combat.SpellDamageModifier;
import com.merlinkitsune.astral_dice.combat.SpellDamageRegistry;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Forge 在受击冷却之前计算本模组魔法增伤，确认伤害后执行命中回调。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public class DamageEffectCardHandler {
    private static final int LIVING_PAGE_BIG_HIT_THRESHOLD = 8;

    public static float prepareMagicDamage(LivingEntity target, DamageSource source, float base) {
        if (!ModDamageTypes.isMagicDamage(source) || base <= 0.0F) return base;
        Player player = spellAttacker(target, source);
        if (player == null) {
            var dragon = nonPlayerDragonPlay(target, source);
            if (dragon == null) return base;
            int bonus = dragon.bonus();
            if (ForgeMeleeSettlement.rememberSpellHit(target, source,
                    event -> deferDragonHit(target, source, dragon)) && bonus > 0) {
                return base + bonus;
            }
            return base;
        }

        // The modifier sees the incoming amount without dispatching a second Forge event.
        SpellDamageContext context = new SpellDamageContext(player, target,
                new LivingHurtEvent(target, source, base), source, source.getDirectEntity());
        List<SpellDamageModifier> active = new ArrayList<>();
        double bonus = collectBonus(context, active);
        if (ForgeMeleeSettlement.rememberSpellHit(target, source,
                event -> finishSpellHit(context.withHurtEvent(event), active, bonus)) && bonus > 0.0) {
            return (float) (base + bonus);
        }
        return base;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurtPre(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (target.level().isClientSide() || !ModDamageTypes.isMagicDamage(source)) return;
        if (ForgeMeleeSettlement.dispatchPreparedSpellHit(event) || event.getAmount() <= 0.0F) return;

        Player player = spellAttacker(target, source);
        if (player == null) {
            var dragon = nonPlayerDragonPlay(target, source);
            if (dragon == null) return;
            int bonus = dragon.bonus();
            if (bonus > 0) event.setAmount(event.getAmount() + bonus);
            deferDragonHit(target, source, dragon);
            return;
        }
        SpellDamageContext context = new SpellDamageContext(player, target, event, source, source.getDirectEntity());
        List<SpellDamageModifier> active = new ArrayList<>();
        double bonus = collectBonus(context, active);
        if (bonus > 0.0) event.setAmount((float) (event.getAmount() + bonus));
        finishSpellHit(context, active, bonus);
    }

    private static com.merlinkitsune.astral_dice.item.sign.DragonSkill.Play nonPlayerDragonPlay(
            LivingEntity target, DamageSource source) {
        if (source.getEntity() instanceof Player
                || !(source.getEntity() instanceof LivingEntity caster)
                || DamageRuleRegistry.hitCategory(source, target) != DamageRuleRegistry.Category.MAGIC
                || !DiceCombatEvents.isBlessingTarget(target, caster)) return null;
        return ModDamageTypes.dragon(source);
    }

    private static void deferDragonHit(LivingEntity target, DamageSource source,
                                       com.merlinkitsune.astral_dice.item.sign.DragonSkill.Play dragon) {
        DamageRuleRegistry.Hit hit = ForgeMeleeSettlement.damageHit(target, source);
        if (hit != null) {
            hit.deferSpellHitEffects(dragon::onDamage);
        }
    }

    private static Player spellAttacker(LivingEntity target, DamageSource source) {
        if (!(source.getEntity() instanceof Player player)
                || DamageRuleRegistry.hitCategory(source, target) != DamageRuleRegistry.Category.MAGIC) return null;
        return DiceCombatEvents.isBlessingTarget(target, player) ? player : null;
    }

    private static double collectBonus(SpellDamageContext context, List<SpellDamageModifier> active) {
        double bonus = 0.0;
        for (SpellDamageModifier modifier : SpellDamageRegistry.modifiers()) {
            if (modifier.isActive(context)) {
                active.add(modifier);
                bonus = modifier.apply(context, bonus);
            }
        }
        return bonus;
    }

    private static void finishSpellHit(SpellDamageContext context, List<SpellDamageModifier> active, double bonus) {
        DamageRuleRegistry.Hit hit = ForgeMeleeSettlement.damageHit(context.target, context.source);
        if (hit != null) {
            hit.deferSpellHitEffects(() -> runHitEffects(context, active, bonus));
        }
    }

    private static void runHitEffects(SpellDamageContext context, List<SpellDamageModifier> active, double bonus) {
        for (SpellDamageModifier modifier : active) {
            modifier.onHit(context, bonus);
        }
    }

    /** 使用活体书页本次命中的结算值选择音效。 */
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingDamageSound(LivingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!source.is(ModDamageTypes.CARD_SPELL) || !LivingPageImpact.isPageSource(source)) return;
        LivingEntity target = event.getEntity();
        SoundPlayback.playAt(target.level(), target.getX(), target.getY(), target.getZ(),
                Math.round(event.getAmount()) >= LIVING_PAGE_BIG_HIT_THRESHOLD
                        ? ModSounds.DAMAGE_EFFECT_CARD_BIGHIT.get()
                        : ModSounds.DAMAGE_EFFECT_CARD_HIT.get());
    }
}
