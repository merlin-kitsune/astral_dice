package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.LivingPageItem;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import net.minecraft.world.entity.LivingEntity;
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

    // Global coin payouts are per beneficiary. A second sign can raise the payout but cannot multiply it.
    void applyGlobalBonus(LivingEntity triggerer, List<Player> players, List<LivingEntity> companions) {
        var rewards = new java.util.LinkedHashMap<Player, Integer>();
        for (Player player : players) {
            if (!ActorAuthority.live(player) || !rewarded.add(player.getUUID())) continue;
            collectBonus(triggerer, player, player, rewards);
            if (SignEquipCheck.isEquipped(player, ModItems.RIN_SIGN.get())) giveItem(player, LivingPageItem.createFor(player));
        }
        for (var companion : companions) {
            if (!ActorAuthority.companion(companion)) continue;
            var owner = ActorAuthority.owner(companion);
            rewardCompanion(companion.getUUID(), owner != null,
                    () -> collectBonus(triggerer, companion, owner, rewards),
                    () -> {
                        if (SignEquipCheck.isEquipped(companion, ModItems.RIN_SIGN.get()))
                            CompanionEvents.giveCard(companion, LivingPageItem.createFor(companion));
                    });
        }
        rewards.forEach((player, amount) -> {
            if (ActorAuthority.live(player)) giveStarCoins(player, amount);
        });
    }

    // One grant per living body. Losing access to the owner's account does not forfeit the page.
    void rewardCompanion(UUID id, boolean accountAvailable, Runnable account, Runnable personal) {
        if (!rewarded.add(id)) return;
        if (accountAvailable) account.run();
        personal.run();
    }

    private static void collectBonus(LivingEntity triggerer, LivingEntity wearer, Player account,
                                     java.util.Map<Player, Integer> payouts) {
        var stack = SignEquipCheck.findActiveSign(wearer, ModItems.FANNY_SIGN.get());
        if (stack.isEmpty()) return;
        int amount = wearer == triggerer ? 3 : SignSkillUpgrade.FANNY_TEAM_EVENT_COINS.value(stack, 0);
        if (amount > 0) payouts.merge(account, amount, Math::max);
    }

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
