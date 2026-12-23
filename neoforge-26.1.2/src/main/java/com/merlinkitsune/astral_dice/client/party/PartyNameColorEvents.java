package com.merlinkitsune.astral_dice.client.party;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.party.PartyMirror;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;

/** 本地客户端渲染：同队队员头顶名牌显示为黄色（不修改原版计分板）。 */
@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class PartyNameColorEvents {

    private PartyNameColorEvents() {
    }

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent.CanRender event) {
        if (event.getEntity() instanceof Player player && PartyMirror.isTeammate(player.getUUID())) {
            event.setContent(PartyMirror.highlightTeammateName(player.getUUID(), event.getContent()));
        }
    }
}
