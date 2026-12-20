package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.sign.EmaSignItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class EmaGiftEffect extends MobEffect {
    public EmaGiftEffect(boolean battle) {
        super(MobEffectCategory.BENEFICIAL, battle ? 0xAF538B : 0xE78DB1);
        if (battle) {
            addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "ema_battle_attack"),
                    AttributeModifier.Operation.ADD_VALUE, amp -> EmaSignItem.BATTLE_ATTACK_BONUS);
        } else {
            addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "ema_gift_speed"),
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, amp -> EmaSignItem.GIFT_SPEED_BONUS);
        }
    }
}
