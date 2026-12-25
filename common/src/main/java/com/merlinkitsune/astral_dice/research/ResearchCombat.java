package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.combat.DeathTriggerGuard;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.LinglingSignManager;
import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.merlinkitsune.astral_dice.research.ResearchTopic.ADVANCED;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.CHARGE;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.MARK;

public final class ResearchCombat {
    private ResearchCombat() {}

    private static boolean hostile(ServerPlayer player, LivingEntity target) {
        return target instanceof Mob && (target instanceof Enemy || target.getType().getCategory() == MobCategory.MONSTER
                || DiceKillLootHandler.isResearchElite(target) || DiceKillLootHandler.isBoss(target))
                && PartyRelations.principalId(target) == null
                && !PartyRelations.isSameTeam(player, target);
    }

    public static void lockTarget(ServerPlayer player) {
        tryLockTarget(player);
    }

    static boolean tryLockTarget(ServerPlayer player) {
        // Legacy sneak-lock pursuit was replaced by cross-dimension dice-combat elite hunting.
        return false;
    }

    public static void absorbed(UUID owner, Mob target) {
        if (owner == null || !(target.level() instanceof ServerLevel level)) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        if (player == null) return;
        Project p = ResearchTasks.active(player, CHARGE);
        if (p != null && !p.done(1) && hostile(player, target) && LinglingSignManager.isEquipped(player)) {
            ResearchChallenges.absorbed(p, target.getUUID().toString());
        }
    }

    public static void signUsed(ServerPlayer player, ItemStack sign) {
        if (sign.is(ModItems.LINGLING_SIGN.get())) {
            Project p = ResearchTasks.active(player, CHARGE);
            if (p != null && LinglingSignManager.isEquipped(player) && ResearchPlatform.surge(player) != null) {
                ResearchChallenges.surge(p, true);
            }
        }
        action(player, ResearchChallenges.SIGN);
    }

    public static void effectUsed(Player player) {
        if (player instanceof ServerPlayer server) action(server, ResearchChallenges.CARD);
    }

    private static void action(ServerPlayer player, int action) {
        Project p = ResearchTasks.active(player, ADVANCED);
        if (p != null && !p.done(2) && ResearchPlatform.blessing(player) != null) {
            if (ResearchChallenges.action(p, pair(player), action) && !p.done(2)) {
                int actions = p.value("actions");
                ActionBars.notice(player, "terminal.astral_dice.kill_dual",
                        actions & 1, (actions >> 1) & 1, (actions >> 2) & 1);
            }
        }
    }

    private static int pair(ServerPlayer player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return 0;
        int mask = 0;
        for (var school : CurioSlotUtil.equippedChipSchools(player)) {
            if (school == School.GENERIC) continue;
            ChipResearch permission = ChipResearch.valueOf(school.name());
            if (permission.unlocked(player)) mask |= 1 << school.ordinal();
        }
        return mask;
    }

    public static void equipmentChanged(ServerPlayer player) {
        Project p = ResearchTasks.active(player, ADVANCED);
        if (p != null && !p.done(2) && p.value("pair") != 0) ResearchChallenges.schoolChanged(p, pair(player));
        Project charge = ResearchTasks.active(player, CHARGE);
        if (charge != null && charge.value("surge") != 0 && !LinglingSignManager.isEquipped(player)) {
            ResearchChallenges.surge(charge, false);
        }
    }

    public static void startBlessing(Player player) {
        if (!(player instanceof ServerPlayer server)) return;
        Project p = ResearchTasks.active(server, ADVANCED);
        if (p != null && (!p.done(2) || !p.done(3))) ResearchChallenges.startBlessing(p);
    }

    public static void interrupt(ServerPlayer player, boolean endSurge) {
        Project p = ResearchTasks.active(player, ADVANCED);
        if (p != null && (!p.done(2) || !p.done(3))) ResearchChallenges.resetRound(p);
        if (endSurge) endSurge(player);
    }

    public static void endSurge(ServerPlayer player) {
        Project charge = ResearchTasks.active(player, CHARGE);
        if (charge != null && charge.value("surge") != 0) ResearchChallenges.surge(charge, false);
    }

    private static List<String> structureSites(ServerLevel level, BlockPos targetPos, BlockPos playerPos) {
        List<String> sites = new ArrayList<>();
        collectSites(level, targetPos, sites);
        if (!playerPos.equals(targetPos)) {
            collectSites(level, playerPos, sites);
        }
        return sites;
    }

    private static void collectSites(ServerLevel level, BlockPos pos, List<String> out) {
        ChunkPos chunk = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
        for (var start : level.structureManager().startsForStructure(chunk, structure -> true)) {
            if (!start.isValid() || !start.getBoundingBox().isInside(pos)) continue;
            String site = ResearchPlatform.site(level, start);
            if (site != null && !out.contains(site)) out.add(site);
        }
    }

    public static void killed(ServerPlayer player, LivingEntity target, DamageSource source) {
        Project mark = ResearchTasks.active(player, MARK);
        Project charge = ResearchTasks.active(player, CHARGE);
        Project advanced = ResearchTasks.active(player, ADVANCED);
        if (mark == null && charge == null && advanced == null) return;
        if (!hostile(player, target) || !DeathTriggerGuard.claim(target, "terminal")) return;
        boolean directKiller = source.getEntity() == player;
        var kind = DamageRuleRegistry.hitCategory(source, target);
        boolean dice = directKiller && kind == DamageRuleRegistry.Category.DICE_MELEE && source.getDirectEntity() == player;
        boolean card = directKiller && source.is(ModDamageTypes.CARD_SPELL);
        boolean ranged = directKiller && (kind == DamageRuleRegistry.Category.RANGED || kind == DamageRuleRegistry.Category.GUN);
        boolean boss = DiceKillLootHandler.isBoss(target);
        boolean elite = DiceKillLootHandler.isResearchElite(target) || boss;
        ServerLevel level = (ServerLevel) target.level();
        if (mark != null && (dice || card || ranged)) {
            String type = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString();
            if ((card || ranged) && ResearchChallenges.clearMob(mark, type, elite) && !mark.done(1)) {
                ActionBars.notice(player, "terminal.astral_dice.kill_clear",
                        mark.progress(1), mark.value("types"), mark.value("elites"));
            }
            if (dice && elite && ResearchChallenges.pursue(mark, ResearchPlatform.dimension(level), type, true) && !mark.done(2)) {
                ActionBars.notice(player, "terminal.astral_dice.kill_pursuit",
                        target.getType().getDescription(),
                        ResearchChallenges.pursuitTotalElites(mark),
                        ResearchChallenges.pursuitQualifiedDimensions(mark));
            }
        }
        if (dice && charge != null && !charge.done(2) && charge.value("surge") != 0
                && ResearchPlatform.surge(player) != null && LinglingSignManager.isEquipped(player)) {
            if (ResearchChallenges.surgeKill(charge, ChargeManager.getStacks(player), LinglingSignManager.isTrackedByAny(target))
                    && !charge.done(2)) {
                ActionBars.notice(player, "terminal.astral_dice.kill_surge", charge.progress(2));
            }
        }
        if (advanced == null || ResearchPlatform.blessing(player) == null || player.level() != level) return;
        if (!advanced.done(2) && boss) {
            if (ResearchChallenges.action(advanced, pair(player), ResearchChallenges.KILL) && !advanced.done(2)) {
                int actions = advanced.value("actions");
                ActionBars.notice(player, "terminal.astral_dice.kill_dual",
                        actions & 1, (actions >> 1) & 1, (actions >> 2) & 1);
            }
        }
        if (!advanced.done(3) && advanced.value("siegeSpent") == 0) {
            List<String> sites = structureSites(level, target.blockPosition(), player.blockPosition());
            if (!sites.isEmpty() && ResearchChallenges.battle(advanced, sites, elite) && !advanced.done(3)) {
                ActionBars.notice(player, "terminal.astral_dice.kill_siege",
                        advanced.value("total"), advanced.value("elite"), advanced.progress(3));
            }
        }
    }
}
