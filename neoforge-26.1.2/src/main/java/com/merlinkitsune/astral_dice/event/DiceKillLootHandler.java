package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.WitherChallenge;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.DeathTriggerGuard;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.MagicCoreRewards;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.ModTags;
import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import com.merlinkitsune.astral_dice.loot.DiceKillCredit;
import com.merlinkitsune.astral_dice.loot.MobKillDropRules;
import com.merlinkitsune.starengine.item.BossEntityUtil;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class DiceKillLootHandler {
    public static final int GOLDEN_STAR_PLATE_ELITE_DROP_PERCENT = MobKillDropRules.GOLDEN_STAR_PLATE_ELITE_DROP_PERCENT;
    private static final String CORE_KILLER_UUID = "astral_dice:magic_core_killer";
    private static final String DRAGON_GOLDEN_PLATE_DROP = "astral_dice:dragon_golden_plate_drop";
    private static final String DRAGON_STAR_COIN_COUNT = "astral_dice:dragon_star_coin_count";
    private static final String DRAGON_STAR_PLATE_COUNT = "astral_dice:dragon_star_plate_count";
    private static final String BOSS_COMMAND_TAG = "astral_dice_boss";
    private static final TagKey<EntityType<?>> BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "golden_star_plate_bosses"));
    private static final TagKey<EntityType<?>> ELITES =
            TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "golden_star_plate_elites"));

    private DiceKillLootHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBossDeath(LivingDeathEvent event) {
        LivingEntity boss = event.getEntity();
        if (!(boss.level() instanceof ServerLevel) || MagicCoreRewards.countFor(boss) == 0
                || !DeathTriggerGuard.claim(boss, "magic_core")) return;

        var data = boss.getPersistentData();
        DiceKillCredit credit = killer(event.getSource());
        if (credit != null && credit.diceTier() >= 3) {
            data.putString(CORE_KILLER_UUID, credit.playerId().toString());
        } else {
            data.remove(CORE_KILLER_UUID);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMonsterDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level) || !mobDropsEnabled(level)) return;
        if (victim instanceof Player || isPlayerOwned(victim)) return;

        MobKillDropRules.MobTier tier = MobKillDropRules.classify(
                isBoss(victim), isResearchElite(victim), isHostileMonster(victim));
        ServerPlayer playerKiller = resolvePlayerKiller(level, victim, event.getSource(), event.isRecentlyHit());
        DiceKillCredit diceCredit = killer(event.getSource());

        float normalChance = SignLevelSixUpgrade.starCoinDropChance(
                MobKillDropRules.NORMAL_HOSTILE_STAR_COIN_CHANCE, playerKiller);
        int starCoins = MobKillDropRules.rollStarCoinCount(
                tier, playerKiller != null, normalChance, victim.getRandom()::nextInt, victim.getRandom()::nextFloat);
        var typeKey = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
        int diceTier = diceCredit == null ? 0 : diceCredit.diceTier();
        int starPlates = MobKillDropRules.rollStarPlateCount(
                typeKey == null ? "" : typeKey.toString(), tier, diceTier, victim.getRandom()::nextInt, victim.getRandom()::nextFloat);
        int goldenPlates = MobKillDropRules.rollGoldenStarPlateCount(
                tier, diceTier, victim.getRandom()::nextInt);

        if (victim.getType() == EntityType.ENDER_DRAGON) {
            // Its loot event can run before it lands to start the death animation.
            var data = victim.getPersistentData();
            if (goldenPlates > 0) data.putBoolean(DRAGON_GOLDEN_PLATE_DROP, true);
            if (starCoins > 0) data.putInt(DRAGON_STAR_COIN_COUNT, starCoins);
            if (starPlates > 0) data.putInt(DRAGON_STAR_PLATE_COUNT, starPlates);
            return;
        }
        if (starCoins > 0) {
            event.getDrops().add(itemDrop(victim, ModItems.STAR_COIN.get(), starCoins));
        }
        if (starPlates > 0) {
            event.getDrops().add(itemDrop(victim, ModItems.STAR_PLATE.get(), starPlates));
        }
        if (goldenPlates > 0) {
            event.getDrops().add(itemDrop(victim, ModItems.GOLDEN_STAR_PLATE.get(), goldenPlates));
        }
    }

    @SubscribeEvent
    public static void onBossRemoved(EntityLeaveLevelEvent event) {
        Entity boss = event.getEntity();
        WitherChallenge.removed(boss);
        if (!(event.getLevel() instanceof ServerLevel level) || boss.getRemovalReason() != Entity.RemovalReason.KILLED) return;
        int count = MagicCoreRewards.countFor(boss);
        if (count == 0 || !(boss instanceof LivingEntity living)) return;

        var data = living.getPersistentData();
        if (boss instanceof EnderDragon dragon) {
            if (dragon.dragonDeathTime < 200) return;
            boolean goldenPlate = data.getBooleanOr(DRAGON_GOLDEN_PLATE_DROP, false);
            int starCoins = data.getIntOr(DRAGON_STAR_COIN_COUNT, 0);
            int starPlates = data.getIntOr(DRAGON_STAR_PLATE_COUNT, 0);
            data.remove(DRAGON_GOLDEN_PLATE_DROP);
            data.remove(DRAGON_STAR_COIN_COUNT);
            data.remove(DRAGON_STAR_PLATE_COUNT);
            if (mobDropsEnabled(level)) {
                if (goldenPlate) dropDragonItem(level, dragon, ModItems.GOLDEN_STAR_PLATE.get(), 1);
                if (starCoins > 0) dropDragonItem(level, dragon, ModItems.STAR_COIN.get(), starCoins);
                if (starPlates > 0) dropDragonItem(level, dragon, ModItems.STAR_PLATE.get(), starPlates);
            }
        }
        String credit = data.getStringOr(CORE_KILLER_UUID, "");
        if (credit.isEmpty()) return;
        data.remove(CORE_KILLER_UUID);
        UUID killer;
        try {
            killer = UUID.fromString(credit);
        } catch (IllegalArgumentException invalidCredit) {
            return;
        }
        var server = level.getServer();
        ServerPlayer recipient = server.getPlayerList().getPlayer(killer);
        if (MagicCoreRewards.canReceive(recipient)) {
            MagicCoreRewards.give(recipient, ModItems.MAGIC_CORE.get(), count);
        } else {
            MagicCoreRewardStorage storage = MagicCoreRewardStorage.get(server);
            storage.pending.add(killer, boss.getUUID(), count);
            storage.setDirty();
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        deliverPending(event.getEntity(), true);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        deliverPending(event.getEntity(), false);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.tickCount % 20 == 0) {
            deliverPending(player, false);
        }
    }

    private static void deliverPending(Player player, boolean login) {
        if (!(player instanceof ServerPlayer serverPlayer) || !MagicCoreRewards.canReceive(serverPlayer)
                || !(player.level() instanceof ServerLevel level)) return;
        MagicCoreRewardStorage storage = MagicCoreRewardStorage.find(level.getServer());
        if (storage == null) return;
        if (storage.pending.deliver(serverPlayer, ModItems.MAGIC_CORE.get(),
                () -> MagicCoreRewards.Pending.receipts(player.getPersistentData(), Player.PERSISTED_NBT_TAG), login)) {
            storage.setDirty();
        }
    }

    public static final float DYNAMIC_ELITE_MIN_MAX_HEALTH = 30.0F;
    public static final int DYNAMIC_ELITE_MIN_DEFENSE = 10;

    public static boolean isResearchElite(LivingEntity victim) {
        if (victim == null || victim instanceof Player || isPlayerOwned(victim)) return false;
        if (com.merlinkitsune.starengine.combat.PartyRelations.principalId(victim) != null) return false;
        if (victim instanceof net.minecraft.world.entity.monster.MagmaCube cube) {
            return cube.getSize() >= 4;
        }
        if (victim.getType().builtInRegistryHolder().is(ELITES)) return true;
        if (!isHostileMonster(victim) || isBoss(victim)) return false;
        if (victim.getMaxHealth() >= DYNAMIC_ELITE_MIN_MAX_HEALTH) return true;
        return com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.defensePowerBeforeRolls(victim) >= DYNAMIC_ELITE_MIN_DEFENSE;
    }

    public static boolean isBoss(LivingEntity victim) {
        if (victim == null) return false;
        if (victim.getType().builtInRegistryHolder().is(BOSSES) || victim.entityTags().contains(BOSS_COMMAND_TAG)) return true;
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
        return id != null && !"minecraft".equals(id.getNamespace()) && BossEntityUtil.isBossEntity(victim);
    }

    private static boolean isPlayerOwned(LivingEntity victim) {
        return victim instanceof OwnableEntity ownable && ownable.getOwnerReference() != null;
    }

    private static boolean isHostileMonster(LivingEntity victim) {
        return victim instanceof Enemy || victim.getType().getCategory() == MobCategory.MONSTER;
    }

    private static ServerPlayer resolvePlayerKiller(ServerLevel level, LivingEntity victim, DamageSource source, boolean recentlyHit) {
        DiceKillCredit scoped = DiceKillCredit.fromBlockExplosion(source);
        if (scoped != null) {
            if (scoped.playerId() == null) return null;
            ServerPlayer sp = level.getServer().getPlayerList().getPlayer(scoped.playerId());
            return sp instanceof FakePlayer ? null : sp;
        }
        if (source.getEntity() instanceof ServerPlayer sp && !(sp instanceof FakePlayer)) return sp;
        if (recentlyHit && victim.getKillCredit() instanceof ServerPlayer sp && !(sp instanceof FakePlayer)) return sp;
        return null;
    }

    private static boolean mobDropsEnabled(ServerLevel level) {
        return level.getGameRules().get(GameRules.MOB_DROPS);
    }

    private static void dropDragonItem(ServerLevel level, EnderDragon dragon, Item item, int count) {
        ItemEntity drop = itemDrop(dragon, item, count);
        if (dragon.getDragonFight() != null) {
            BlockPos podium = EndPodiumFeature.getLocation(dragon.getFightOrigin());
            int radius = EndPodiumFeature.PODIUM_RADIUS;
            if (Math.abs(dragon.getBlockX() - podium.getX()) <= radius && Math.abs(dragon.getBlockZ() - podium.getZ()) <= radius) {
                BlockPos rim = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, podium.east(radius - 1));
                drop.setPos(rim.getX() + 0.5, rim.getY() + 0.1, rim.getZ() + 0.5);
                drop.setDeltaMovement(0, 0, 0);
            }
        }
        level.addFreshEntity(drop);
    }

    private static ItemEntity itemDrop(LivingEntity victim, Item item, int count) {
        ItemEntity drop = new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(),
                new ItemStack(item, count));
        drop.setDefaultPickUpDelay();
        return drop;
    }

    private static DiceKillCredit killer(DamageSource source) {
        DiceKillCredit scoped = DiceKillCredit.fromBlockExplosion(source);
        if (scoped != null) return scoped;
        return source.getEntity() instanceof ServerPlayer player ? equippedCredit(player) : null;
    }

    public static DiceKillCredit equippedCredit(Player player) {
        if (!(player instanceof ServerPlayer)) return null;
        int[] tier = {0};
        CurioSlotUtil.forEachCurioStack(player, "dice", stack -> tier[0] = Math.max(tier[0], lootDiceTier(stack)));
        return new DiceKillCredit(player.getUUID(), tier[0]);
    }

    private static int lootDiceTier(ItemStack stack) {
        if (stack.is(ModTags.Items.DICE_T4)) return 4;
        if (stack.is(ModTags.Items.DICE_T3)) return 3;
        if (stack.is(ModTags.Items.DICE_T2)) return 2;
        return stack.is(ModTags.Items.DICE_T1) ? 1 : 0;
    }
}
