package com.merlinkitsune.astral_dice.client;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

/** Internal sign effects also stay hidden when loading an older, visible instance. */
public enum HiddenSignEffect implements IClientMobEffectExtensions {
    INSTANCE;

    @Override
    public boolean isVisibleInInventory(MobEffectInstance instance) {
        return false;
    }

    @Override
    public boolean isVisibleInGui(MobEffectInstance instance) {
        return false;
    }
}
