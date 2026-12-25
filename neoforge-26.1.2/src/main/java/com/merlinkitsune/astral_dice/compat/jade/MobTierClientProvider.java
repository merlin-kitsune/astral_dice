package com.merlinkitsune.astral_dice.compat.jade;

import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Jade 客户端提供器：在精英或首领目标下显示带染色的「精英」或「首领」文本。 */
public enum MobTierClientProvider implements IEntityComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof LivingEntity entity)) return;
        byte tier = accessor.getServerData().getByte(MobTierServerDataProvider.NBT_KEY).orElse((byte) 0);
        if (tier == 0) {
            tier = DiceKillLootHandler.isBoss(entity) ? (byte) 2
                    : DiceKillLootHandler.isResearchElite(entity) ? (byte) 1 : (byte) 0;
        }
        if (tier == 2) {
            tooltip.add(Component.translatable("jade.astral_dice.mob_tier.boss").withStyle(ChatFormatting.RED));
        } else if (tier == 1) {
            tooltip.add(Component.translatable("jade.astral_dice.mob_tier.elite").withStyle(ChatFormatting.GOLD));
        }
    }

    @Override
    public Identifier getUid() {
        return MobTierServerDataProvider.UID;
    }
}
