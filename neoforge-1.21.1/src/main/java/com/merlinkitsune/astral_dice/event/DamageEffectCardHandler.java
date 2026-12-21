package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.audio.ModSounds;
import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import com.merlinkitsune.astral_dice.combat.LivingPageImpact;
import com.merlinkitsune.astral_dice.combat.SpellDamageContext;
import com.merlinkitsune.astral_dice.combat.SpellDamageModifier;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.combat.SpellDamageRegistry;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 将本模组魔法增伤并入同一次命中，确认伤害后执行命中回调。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class DamageEffectCardHandler {
    private static final int LIVING_PAGE_BIG_HIT_THRESHOLD = 8;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingIncomingDamagePre(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (!ModDamageTypes.isMagicDamage(source) || event.getAmount() <= 0.0F
                || target.level().isClientSide()) return;
        DamageRuleRegistry.Hit hit = DamageRuleRegistry.currentHit(source, target);
        if (DamageRuleRegistry.hitCategory(source, target) != DamageRuleRegistry.Category.MAGIC) return;
        if (!(source.getEntity() instanceof Player player)) {
            if (!(source.getEntity() instanceof LivingEntity caster)
                    || !DiceCombatEvents.isBlessingTarget(target, caster)) return;
            var dragon = ModDamageTypes.dragon(source);
            if (dragon == null) return;
            int bonus = dragon.bonus();
            if (bonus > 0) event.setAmount(event.getAmount() + bonus);
            if (hit != null) hit.deferSpellHitEffects(dragon::onDamage);
            return;
        }
        if (!DiceCombatEvents.isBlessingTarget(target, player)) return;

        SpellDamageContext ctx = new SpellDamageContext(player, target, event, source, source.getDirectEntity());

        // 聚合加成(按注册顺序):单次遍历收集生效修饰器,避免 isActive 重复求值
        List<SpellDamageModifier> active = new ArrayList<>();
        double bonus = 0;
        for (SpellDamageModifier modifier : SpellDamageRegistry.modifiers()) {
            if (modifier.isActive(ctx)) {
                active.add(modifier);
                bonus = modifier.apply(ctx, bonus);
            }
        }

        if (bonus > 0.0) event.setAmount((float) (event.getAmount() + bonus));
        if (hit != null) {
            double appliedBonus = bonus;
            hit.deferSpellHitEffects(() -> runHitEffects(ctx, active, appliedBonus));
        }
    }

    private static void runHitEffects(SpellDamageContext ctx, List<SpellDamageModifier> active, double bonus) {
        for (SpellDamageModifier modifier : active) {
            modifier.onHit(ctx, bonus);
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onMagicHit(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        if (!ModDamageTypes.isMagicDamage(source)) return;
        if (event.getNewDamage() > 0.0F
                || event.getReduction(DamageContainer.Reduction.ABSORPTION) > 0.0F) {
            DamageRuleRegistry.Hit hit = DamageRuleRegistry.currentHit(source, event.getEntity());
            if (hit != null) hit.runSpellHitEffects();
        }
    }

    /** 使用活体书页本次命中的结算值选择音效。 */
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingDamageSound(LivingDamageEvent.Pre event) {
        DamageSource source = event.getSource();
        if (!source.is(ModDamageTypes.CARD_SPELL) || !LivingPageImpact.isPageSource(source)) return;
        LivingEntity target = event.getEntity();
        SoundPlayback.playAt(target.level(), target.getX(), target.getY(), target.getZ(),
                Math.round(event.getNewDamage()) >= LIVING_PAGE_BIG_HIT_THRESHOLD
                        ? ModSounds.DAMAGE_EFFECT_CARD_BIGHIT.get()
                        : ModSounds.DAMAGE_EFFECT_CARD_HIT.get());
    }
}
