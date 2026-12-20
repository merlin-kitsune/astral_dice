package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerLevel;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 多名秘密侦探共队时选择调查阶段最高者，并列时随机抽取一人。 */
public final class InvestigationArbitration {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvestigationArbitration.class);

    private InvestigationArbitration() {
    }

    /** 隐匿调查只查在线队员。未加入队伍时只有触发者本人。 */
    static List<Player> investigationTeam(Player triggerer) {
        if (!(triggerer.level() instanceof ServerLevel level)) return List.of();
        List<Player> team = PartyRelations.collectTeamPlayers(triggerer);
        if (!triggerer.isSpectator() && level.getServer().getPlayerList().getPlayer(triggerer.getUUID()) == triggerer) {
            team.add(0, triggerer);
        }
        return team;
    }

    public static List<Player> teamDetectives(Player triggerer) {
        List<Player> detectives = new ArrayList<>();
        for (Player player : investigationTeam(triggerer)) {
            if (holdsDetectiveSign(player)) detectives.add(player);
        }
        return detectives;
    }

    public static boolean teamHasSecretDetective(Player triggerer) {
        return !teamDetectives(triggerer).isEmpty();
    }

    /** 非击杀来源必须有在队且装备生效的秘密侦探。 */
    public static boolean canDispatchSecretOnly(Player triggerer) {
        return teamHasSecretDetective(triggerer);
    }

    /**
     * 取阶段最高的秘密侦探;并列最高时随机抽一个。
     *
     * @return 抽中的侦探;队内没有任何秘密侦探时返回 {@link Optional#empty()}
     */
    public static Optional<Player> pickHighestTier(Player triggerer) {
        return pickHighestTier(triggerer, teamDetectives(triggerer));
    }

    static Optional<Player> pickHighestTier(Player triggerer, List<Player> detectives) {
        if (detectives.isEmpty()) {
            return Optional.empty();
        }
        int max = Integer.MIN_VALUE;
        for (Player p : detectives) {
            max = Math.max(max, ModAttachments.getInvestigationStage(p));
        }
        List<Player> top = new ArrayList<>();
        for (Player p : detectives) {
            if (ModAttachments.getInvestigationStage(p) == max) {
                top.add(p);
            }
        }
        Player chosen = top.size() == 1 ? top.get(0) : top.get(triggerer.getRandom().nextInt(top.size()));
        LOGGER.info("AP_EVENT_TIER_PICK: chosen={}:tier={}:tied={}:candidates={}",
                chosen.getName().getString(), max, top.size(), detectives.size());
        return Optional.of(chosen);
    }

    /** 是否佩戴秘密侦探立牌。 */
    static boolean holdsDetectiveSign(Player player) {
        return SignEquipCheck.isEquipped(player, ModItems.BONNIE_SIGN.get());
    }
}
