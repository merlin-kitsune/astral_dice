package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/** 青之诅咒，直接降低 Astral Dice 的防御力。 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public class BlueCurseEffect extends MobEffect {
    public static final int DEFENSE_PENALTY = 4;
    private static final UUID LEGACY_ARMOR = UUID.fromString("35d97c55-f446-5313-b56e-a200101bd0dd");
    private static final UUID LEGACY_TOUGHNESS = UUID.fromString("fa11733c-38c7-5f3d-aabb-967339705ba0");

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
