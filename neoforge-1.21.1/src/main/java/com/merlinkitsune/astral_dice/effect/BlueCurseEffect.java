package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** 青之诅咒，直接降低 Astral Dice 的防御力。 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class BlueCurseEffect extends MobEffect {
    public static final int DEFENSE_PENALTY = 4;
    private static final ResourceLocation LEGACY_ARMOR = ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "blue_curse_armor");
    private static final ResourceLocation LEGACY_TOUGHNESS = ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "blue_curse_toughness");

    public BlueCurseEffect() {
        super(MobEffectCategory.HARMFUL, 0x1E90FF);
    }

    /** Clears the permanent modifiers serialized by older versions of this effect. */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity entity)) return;
        var armor = entity.getAttribute(Attributes.ARMOR);
        if (armor != null) armor.removeModifier(LEGACY_ARMOR);
        var toughness = entity.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (toughness != null) toughness.removeModifier(LEGACY_TOUGHNESS);
    }
}
