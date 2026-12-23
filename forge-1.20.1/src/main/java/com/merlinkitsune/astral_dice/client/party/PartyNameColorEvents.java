package com.merlinkitsune.astral_dice.client.party;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.party.PartyMirror;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 本地客户端渲染：同队队员头顶名牌显示为黄色（不修改原版计分板）。 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class PartyNameColorEvents {

    private PartyNameColorEvents() {
    }

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (event.getEntity() instanceof Player player && PartyMirror.isTeammate(player.getUUID())) {
            event.setContent(PartyMirror.highlightTeammateName(player.getUUID(), event.getContent()));
        }
    }
}
