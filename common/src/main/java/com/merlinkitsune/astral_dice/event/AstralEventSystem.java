package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.LivingPageItem;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/** 每次弹卡独立记录发放对象。同一玩家可以在同一 tick 参与多个事件。 */
public final class AstralEventSystem {
    public static final double EVENT_TARGET_RADIUS = 64.0D;
    private static final AtomicLong NEXT_ID = new AtomicLong();
    private final long instanceId = NEXT_ID.incrementAndGet();
    private final Set<UUID> rewarded = new HashSet<>();

    AstralEventSystem() {}

    long instanceId() { return instanceId; }

    void applyEventBonus(Player triggerer, List<Player> targets, boolean rewardWholeAudience) {
        var team = !rewardWholeAudience && triggerer != null && PartyRelations.hasTeam(triggerer)
                ? PartyRelations.collectTeamPlayers(triggerer) : List.of();
        for (Player target : targets) {
            if (target.level().isClientSide() || !rewarded.add(target.getUUID())) continue;
            ItemStack fanny = SignEquipCheck.findActiveSign(target, ModItems.FANNY_SIGN.get());
            if (!fanny.isEmpty()) {
                if (target == triggerer) giveStarCoins(target, 3);
                else if (rewardWholeAudience || team.contains(target)) {
                    int coins = SignSkillUpgrade.FANNY_TEAM_EVENT_COINS.value(fanny, 0);
                    if (coins > 0) giveStarCoins(target, coins);
                }
            }
            if (SignEquipCheck.isEquipped(target, ModItems.RIN_SIGN.get())) {
                giveItem(target, LivingPageItem.createFor(target));
            }
        }
    }

    private static void giveStarCoins(Player player, int count) {
        giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), count));
    }

    /** 卡牌触发发牌联动。其余物品使用统一发放入口，以便星币按玩家设置存入钱包。 */
    private static void giveItem(Player player, ItemStack item) {
        if (ModItems.isCardItem(item)) {
            VitaminPillChipItem.giveCard(player, item);
        } else {
            ResourceConversion.giveItem(player, item);
        }
    }
}
