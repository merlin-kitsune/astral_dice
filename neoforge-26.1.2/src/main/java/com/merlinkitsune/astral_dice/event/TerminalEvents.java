package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.research.ResearchCombat;
import com.merlinkitsune.astral_dice.research.ResearchFarm;
import com.merlinkitsune.astral_dice.research.ResearchJournal;
import com.merlinkitsune.astral_dice.research.ResearchTasks;
import com.merlinkitsune.astral_dice.research.ResearchTrade;
import com.merlinkitsune.astral_dice.research.TerminalSession;
import com.merlinkitsune.starengine.event.SignActiveTriggeredEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class TerminalEvents {
    private TerminalEvents() {}

    private static ServerPlayer human(Entity entity) {
        return entity instanceof ServerPlayer player && !(player instanceof FakePlayer) ? player : null;
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
        ServerPlayer player = human(event.getEntity());
        if (player != null) ResearchTasks.join(player);
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        if (human(event.getEntity()) != null) {
            ResearchJournal.copy(event.getOriginal(), event.getEntity());
            Adv.copy(event.getOriginal(), event.getEntity());
        }
    }

    @SubscribeEvent
    public static void quit(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer current) TerminalSession.menuChanged(current);
        ServerPlayer player = human(event.getEntity());
        if (player != null) {
            ResearchCombat.interrupt(player, true);
            ResearchTrade.clearOpenChest(player);
            ResearchFarm.clearPending(player);
        }
    }

    @SubscribeEvent
    public static void rightClickChest(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        ServerPlayer player = human(event.getEntity());
        if (player == null || player.isSpectator()) return;
        BlockEntity be = level.getBlockEntity(event.getPos());
        if (be == null) return;
        if (player.isSecondaryUseActive() && LootrCompat.isLootrContainer(be)) return;
        // A click only queues a candidate. The actual open menu must prove which inventory it contains.
        var other = ChestPartners.other(level, event.getPos());
        if (be instanceof ChestBlockEntity && ChestPartners.blocked(level, event.getPos(), other)) return;
        String partner = other == null ? null : ResearchTrade.blockKey(level, other);
        ResearchTrade.reopenPendingChest(player, ResearchTrade.blockKey(level, event.getPos()), partner);
    }

    @SubscribeEvent
    public static void rightClickEntityChest(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        ServerPlayer player = human(event.getEntity());
        if (player == null || player.isSpectator()) return;
        if (event.getTarget() instanceof ContainerEntity || event.getTarget() instanceof Container
                || LootrCompat.isLootrContainer(event.getTarget())) {
            if (player.isSecondaryUseActive() && LootrCompat.isLootrContainer(event.getTarget())) return;
            ResearchTrade.reopenPendingChest(player, ResearchTrade.entityKey(level, event.getTarget()), null);
        }
    }

    @SubscribeEvent
    public static void containerOpened(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer current) TerminalSession.menuChanged(current);
        ServerPlayer player = human(event.getEntity());
        if (player != null) ResearchTrade.lootChestOpened(player, event.getContainer());
    }

    @SubscribeEvent
    public static void containerClosed(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer current) TerminalSession.menuChanged(current);
        ServerPlayer player = human(event.getEntity());
        if (player != null) ResearchTrade.lootChestClosed(player, event.getContainer());
    }

    @SubscribeEvent
    public static void travel(PlayerEvent.PlayerChangedDimensionEvent event) {
        ServerPlayer player = human(event.getEntity());
        if (player != null) {
            ResearchCombat.interrupt(player, false);
            ResearchFarm.clearPending(player);
        }
    }

    @SubscribeEvent
    public static void crafted(PlayerEvent.ItemCraftedEvent event) {
        ServerPlayer player = human(event.getEntity());
        if (player != null) ResearchTasks.crafted(player, event.getCrafting());
    }

    @SubscribeEvent
    public static void trade(TradeWithVillagerEvent event) {
        ServerPlayer player = human(event.getEntity());
        if (player != null && event.getAbstractVillager() instanceof Villager vendor) {
            ResearchTrade.traded(player, vendor, event.getMerchantOffer());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void rightClickCropPre(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ResearchFarm.beginHarvestProbe(level, human(event.getEntity()), event.getPos(), 3);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void rightClickCropPost(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ResearchFarm.finishHarvestProbe(level, human(event.getEntity()), false);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void planted(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ServerPlayer player = human(event.getEntity());
            if (event instanceof BlockEvent.EntityMultiPlaceEvent multi) {
                for (var snapshot : multi.getReplacedBlockSnapshots()) {
                    var pos = snapshot.getPos();
                    var state = level.getBlockState(pos);
                    ResearchFarm.plant(level, player, pos, state);
                    ResearchTrade.orePlaced(level, pos, state);
                }
            } else {
                ResearchFarm.plant(level, player, event.getPos(), event.getPlacedBlock());
                ResearchTrade.orePlaced(level, event.getPos(), event.getPlacedBlock());
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pickedPre(BreakBlockEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ResearchFarm.beginHarvestProbe(level, human(event.getPlayer()), event.getPos(), 3);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void picked(BreakBlockEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ServerPlayer player = human(event.getPlayer());
            ResearchFarm.harvest(level, player, event.getPos(), event.getState());
            ResearchTrade.oreBroken(level, player, event.getPos(), event.getState());
            ResearchFarm.finishHarvestProbe(level, player, false);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ResearchFarm.flushPendingHarvests(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ResearchFarm.clearAllPending();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void born(BabyEntitySpawnEvent event) {
        ServerPlayer player = human(event.getCausedByPlayer());
        if (player != null) ResearchFarm.newborn(player, event.getParentA(), event.getParentB(), event.getChild());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        ServerPlayer player = human(event.getEntity());
        if (player != null) ResearchCombat.interrupt(player, true);
        ServerPlayer killer = human(event.getSource().getEntity());
        if (killer == null) killer = human(event.getEntity().getKillCredit());
        if (killer != null) ResearchCombat.killed(killer, event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    public static void active(SignActiveTriggeredEvent event) {
        ServerPlayer player = human(event.getPlayer());
        if (player != null) ResearchCombat.signUsed(player, event.getSignStack());
    }

    @SubscribeEvent
    public static void equipment(CurioChangeEvent.Item event) {
        ServerPlayer player = human(event.getEntity());
        if (player != null) ResearchCombat.equipmentChanged(player);
        if (player != null) Adv.equipment(player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void expired(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect().value() == ModEffects.LINGLING_SURGE.get()) {
            ServerPlayer player = human(event.getEntity());
            if (player != null) ResearchCombat.endSurge(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void removed(MobEffectEvent.Remove event) {
        if (event.getEffect().value() == ModEffects.LINGLING_SURGE.get()) {
            ServerPlayer player = human(event.getEntity());
            if (player != null) ResearchCombat.endSurge(player);
        }
    }
}
