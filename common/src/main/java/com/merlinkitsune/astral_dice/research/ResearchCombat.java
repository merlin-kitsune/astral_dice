package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.combat.DeathTriggerGuard;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.LinglingSignManager;
import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

import static com.merlinkitsune.astral_dice.research.ResearchTopic.ADVANCED;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.CHARGE;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.MARK;

public final class ResearchCombat {
    private ResearchCombat() {}

    private static boolean hostile(ServerPlayer player, LivingEntity target) {
        return target instanceof Mob && (target instanceof Enemy || target.getType().getCategory() == MobCategory.MONSTER
                || DiceKillLootHandler.isResearchElite(target)) && PartyRelations.principalId(target) == null
                && !PartyRelations.isSameTeam(player, target);
    }

    public static void lockTarget(ServerPlayer player) {
        tryLockTarget(player);
    }

    static boolean tryLockTarget(ServerPlayer player) {
        Project p = ResearchTasks.active(player, MARK);
        if (p == null || p.done(2)) {
            ActionBars.deny(player, "terminal.astral_dice.no_pursuit");
            return false;
        }
        Vec3 from = player.getEyePosition();
        Vec3 to = player.pick(24.0D, 1.0F, false).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(player, from, to,
                player.getBoundingBox().expandTowards(to.subtract(from)).inflate(1.0),
                entity -> entity instanceof LivingEntity target && target.isAlive()
                        && target.isPickable() && hostile(player, target), from.distanceToSqr(to));
        if (hit == null || !player.hasLineOfSight(hit.getEntity())) {
            ActionBars.deny(player, "terminal.astral_dice.no_target");
            return false;
        }
        ResearchChallenges.lock(p, ResearchPlatform.dimension((ServerLevel) player.level()),
                hit.getEntity().getUUID().toString(), player.level().getGameTime());
        ActionBars.notice(player, "terminal.astral_dice.locked", hit.getEntity().getName());
        return true;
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
        if (p != null && !p.done(2) && p.done(1) && ResearchPlatform.blessing(player) != null) {
            ResearchChallenges.action(p, pair(player), action);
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
        if (p != null && !p.done(3)) ResearchChallenges.startBlessing(p);
    }

    public static void interrupt(ServerPlayer player, boolean endSurge) {
        Project p = ResearchTasks.active(player, ADVANCED);
        if (p != null && !p.done(3)) ResearchChallenges.resetRound(p);
        if (endSurge) endSurge(player);
    }

    public static void endSurge(ServerPlayer player) {
        Project charge = ResearchTasks.active(player, CHARGE);
        if (charge != null && charge.value("surge") != 0) ResearchChallenges.surge(charge, false);
    }

    public static void killed(ServerPlayer player, LivingEntity target, DamageSource source) {
        Project mark = ResearchTasks.active(player, MARK);
        Project charge = ResearchTasks.active(player, CHARGE);
        Project advanced = ResearchTasks.active(player, ADVANCED);
        if (mark == null && charge == null && advanced == null) return;
        if (!hostile(player, target) || !DeathTriggerGuard.claim(target, "terminal")) return;
        var kind = DamageRuleRegistry.hitCategory(source, target);
        boolean dice = kind == DamageRuleRegistry.Category.DICE_MELEE && source.getDirectEntity() == player;
        boolean card = source.is(ModDamageTypes.CARD_SPELL);
        boolean ranged = kind == DamageRuleRegistry.Category.RANGED || kind == DamageRuleRegistry.Category.GUN;
        if (!dice && !card && !ranged) return;
        boolean elite = DiceKillLootHandler.isResearchElite(target);
        ServerLevel level = (ServerLevel) target.level();
        if (mark != null) {
            String type = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString();
            if (card || ranged) ResearchChallenges.clearMob(mark, type, elite);
            ResearchChallenges.pursue(mark, ResearchPlatform.dimension(level), target.getUUID().toString(),
                    type, elite, level.getGameTime());
        }
        if (dice && charge != null && !charge.done(2) && charge.value("surge") != 0
                && ResearchPlatform.surge(player) != null && LinglingSignManager.isEquipped(player)) {
            ResearchChallenges.surgeKill(charge, ChargeManager.getStacks(player), LinglingSignManager.isTrackedByAny(target));
        }
        if (advanced == null || !advanced.done(1) || advanced.done(3) || advanced.value("spent") != 0
                || !dice && !card || ResearchPlatform.blessing(player) == null || player.level() != level) return;
        if (!advanced.done(2)) {
            if (dice) ResearchChallenges.action(advanced, pair(player), ResearchChallenges.KILL);
            return;
        }
        if (!elite && target.getMaxHealth() < 20.0F) return;
        var pos = target.blockPosition();
        for (var start : level.structureManager().startsForStructure(new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4), structure -> true)) {
            if (!start.isValid() || !start.getBoundingBox().isInside(pos)) continue;
            String site = ResearchPlatform.site(level, start);
            if (ResearchChallenges.battle(advanced, site, dice, elite, target.getMaxHealth())) break;
        }
    }
}
