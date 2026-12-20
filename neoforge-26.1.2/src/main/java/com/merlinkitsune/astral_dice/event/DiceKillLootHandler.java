package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.WitherChallenge;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.DeathTriggerGuard;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.MagicCoreRewards;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.ModTags;
import com.merlinkitsune.astral_dice.loot.DiceKillCredit;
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
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class DiceKillLootHandler {
    public static final int GOLDEN_STAR_PLATE_ELITE_DROP_PERCENT = 3;
    private static final String CORE_KILLER_UUID = "astral_dice:magic_core_killer";
    private static final String DRAGON_GOLDEN_PLATE_DROP = "astral_dice:dragon_golden_plate_drop";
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
        if (victim instanceof Player) return;
        DiceKillCredit credit = killer(event.getSource());
        if (credit == null || credit.diceTier() < 2) return;

        if (victim.getType() == EntityType.ENDER_DRAGON) {
            // Its loot event can run before it lands to start the death animation.
            victim.getPersistentData().putBoolean(DRAGON_GOLDEN_PLATE_DROP, true);
            return;
        }
        if (isBoss(victim) || (isResearchElite(victim)
                && victim.getRandom().nextInt(100) < GOLDEN_STAR_PLATE_ELITE_DROP_PERCENT)) {
            event.getDrops().add(goldenPlateDrop(victim));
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
            data.remove(DRAGON_GOLDEN_PLATE_DROP);
            if (goldenPlate && mobDropsEnabled(level)) dropDragonPlate(level, dragon);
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

    public static boolean isResearchElite(LivingEntity victim) {
        return victim.getType().builtInRegistryHolder().is(ELITES);
    }

    public static boolean isBoss(LivingEntity victim) {
        if (victim.getType().builtInRegistryHolder().is(BOSSES) || victim.entityTags().contains(BOSS_COMMAND_TAG)) return true;
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
        return id != null && !"minecraft".equals(id.getNamespace()) && BossEntityUtil.isBossEntity(victim);
    }

    private static boolean mobDropsEnabled(ServerLevel level) {
        return level.getGameRules().get(GameRules.MOB_DROPS);
    }

    private static void dropDragonPlate(ServerLevel level, EnderDragon dragon) {
        ItemEntity drop = goldenPlateDrop(dragon);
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

    private static ItemEntity goldenPlateDrop(LivingEntity victim) {
        ItemEntity drop = new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(),
                new ItemStack(ModItems.GOLDEN_STAR_PLATE.get()));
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
        return stack.is(ModTags.Items.DICE_T2) ? 2 : 0;
    }
}
