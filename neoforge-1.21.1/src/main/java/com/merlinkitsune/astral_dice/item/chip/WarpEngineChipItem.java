package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ChargeEffect;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.event.WaystoneWarpCompat;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * 跃迁引擎筹码:触发指定传送后,获得 2 层充能并获得迅捷 0:10。
 *
 * <p>计入触发的传送:
 * <ul>
 *   <li>末影珍珠传送;</li>
 *   <li>末影骰子不死图腾后的安全瞬移;</li>
 *   <li>进入维度传送门(EntityTravelToDimensionEvent);</li>
 *   <li>Waystone 传送(通过 WaystoneWarpCompat 可选接入,避免跨维度时双重计数)。</li>
 * </ul>
 *
 * <p>传送门与 Waystone 触发共享 3:00 冷却(2026-10-15 用户裁决:5:00 → 3:00):通过任意一种
 * 方式获得充能后,3 分钟内不能再通过传送门或 Waystone 触发;末影珍珠与末影骰子瞬移不受此冷却限制。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class WarpEngineChipItem extends BaseChipItem {
    /** 每次触发传送获得的充能层数 */
    public static final int STACK_GAIN = 2;
    /** 迅捷持续时间(0:10) */
    public static final int SPEED_DURATION_TICKS = 200;
    /** 传送门/Waystone 触发的共享冷却时长(3:00;2026-10-15 用户裁决:5:00 → 3:00) */
    public static final int PORTAL_WAYSTONE_COOLDOWN_TICKS = 20 * 60 * 3;
    /** 主人合法传送后允许随从跟随瞬移触发跃迁引擎的时间窗口（5 秒）。 */
    private static final int OWNER_FOLLOW_WINDOW_TICKS = 100;

    private record OwnerWarpEvent(long seq, int expiresAtTick, boolean usesPortalCooldown) {}

    private static final ThreadLocal<Player> SKILL_TRAVEL = new ThreadLocal<>();
    private static final AtomicLong WARP_SEQ = new AtomicLong();
    private static final Map<UUID, OwnerWarpEvent> OWNER_EVENTS = new HashMap<>();
    private static final Map<UUID, Long> CONSUMED_OWNER_SEQ = new HashMap<>();
    private static final Map<UUID, Long> COMPANION_PORTAL_COOLDOWN_END = new HashMap<>();

    public WarpEngineChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(LivingEntity player) {
        return CompanionChips.equipped(player, ModItems.WARP_ENGINE_CHIP.get());
    }

    private static void recordOwnerTeleport(Player player, boolean usesPortalCooldown) {
        if (player == null || player.level().isClientSide()) return;
        MinecraftServer server = player.getServer();
        if (server == null) return;
        int tick = server.getTickCount();
        if (OWNER_EVENTS.size() > 64) {
            OWNER_EVENTS.entrySet().removeIf(e -> tick > e.getValue().expiresAtTick());
        }
        OWNER_EVENTS.put(player.getUUID(), new OwnerWarpEvent(
                WARP_SEQ.incrementAndGet(), tick + OWNER_FOLLOW_WINDOW_TICKS, usesPortalCooldown));
    }

    /** 通用传送成功结算(末影珍珠/末影骰子等不受传送门冷却限制的来源) */
    public static void onTeleport(Player player) {
        if (player == null || player.level().isClientSide()) return;
        recordOwnerTeleport(player, false);
        if (!isEquipped(player)) return;
        grantTeleportReward(player);
    }

    /** A dimension change during a skill belongs to that skill, not to a portal. */
    public static void duringSkillTeleport(Player player, Runnable teleport) {
        Player previous = SKILL_TRAVEL.get();
        SKILL_TRAVEL.set(player);
        try {
            teleport.run();
        } finally {
            if (previous == null) SKILL_TRAVEL.remove();
            else SKILL_TRAVEL.set(previous);
        }
    }

    public static void onSkillTeleport(Player player, boolean equippedAtStart) {
        if (player != null && !player.level().isClientSide()) {
            recordOwnerTeleport(player, false);
        }
        if (equippedAtStart) grantTeleportReward(player);
    }

    /** 传送门/Waystone 专属结算:共享 3:00 冷却 */
    public static void onPortalOrWaystoneTeleport(Player player) {
        if (player == null || player.level().isClientSide()) return;
        recordOwnerTeleport(player, true);
        if (!isEquipped(player)) return;
        long now = player.level().getGameTime();
        if (now < ModAttachments.getWarpEnginePortalCooldownEnd(player)) return;
        ModAttachments.setWarpEnginePortalCooldownEnd(player, now + PORTAL_WAYSTONE_COOLDOWN_TICKS);
        grantTeleportReward(player);
    }

    /** 随从（如女仆）触发跃迁引擎：跟随主人瞬移仅在主人有未消费的合法传送窗口时生效。 */
    public static boolean triggerCompanionWarp(LivingEntity companion, Player owner,
                                               boolean causedByOwnerFollow, boolean usesPortalCooldown) {
        if (companion == null || companion.level().isClientSide() || !companion.isAlive() || !isEquipped(companion)) {
            return false;
        }
        MinecraftServer server = companion.getServer();
        if (server == null) return false;
        long serverTick = server.getTickCount();
        boolean portalCd = usesPortalCooldown;
        if (causedByOwnerFollow) {
            if (owner == null) return false;
            OwnerWarpEvent evt = OWNER_EVENTS.get(owner.getUUID());
            if (evt == null || serverTick > evt.expiresAtTick()) {
                return false;
            }
            if (Long.valueOf(evt.seq()).equals(CONSUMED_OWNER_SEQ.get(companion.getUUID()))) {
                return false;
            }
            CONSUMED_OWNER_SEQ.put(companion.getUUID(), evt.seq());
            portalCd = evt.usesPortalCooldown();
        }
        if (portalCd) {
            long cdEnd = COMPANION_PORTAL_COOLDOWN_END.getOrDefault(companion.getUUID(), 0L);
            if (serverTick < cdEnd) {
                return false;
            }
            COMPANION_PORTAL_COOLDOWN_END.put(companion.getUUID(), serverTick + PORTAL_WAYSTONE_COOLDOWN_TICKS);
        }
        if (companion instanceof Player player) {
            grantTeleportReward(player);
        } else {
            ChargeEffect.addStacks(companion, STACK_GAIN);
            companion.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                    SPEED_DURATION_TICKS, 0, false, true));
        }
        return true;
    }

    public static void clearServerState() {
        OWNER_EVENTS.clear();
        CONSUMED_OWNER_SEQ.clear();
        COMPANION_PORTAL_COOLDOWN_END.clear();
    }

    private static void grantTeleportReward(Player player) {
        ChargeManager.addStacks(player, STACK_GAIN);
        PlayerEffectProtection.apply(player, new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                SPEED_DURATION_TICKS, 0, false, true));
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        clearServerState();
    }

    // 末影珍珠落地传送(事件在服务端传送前触发)
    @SubscribeEvent
    public static void onEnderPearlTeleport(EntityTeleportEvent.EnderPearl event) {
        if (event.isCanceled()) return;
        onTeleport(event.getPlayer());
    }

    // 维度传送门(EntityTravelToDimensionEvent 在真正进入新维度前触发)
    @SubscribeEvent
    public static void onDimensionTravel(EntityTravelToDimensionEvent event) {
        if (event.isCanceled()) return;
        if (event.getEntity() instanceof Player player) {
            if (SKILL_TRAVEL.get() == player) return;
            // Waystone 跨维度传送也会经过此事件;Pre 标记后这里只消费标记,不重复给充能,
            // 由 WaystoneTeleportEntityEvent.Post 在实际传送成功后统一结算。
            if (WaystoneWarpCompat.isPendingAndClear(player)) return;
            onPortalOrWaystoneTeleport(player);
        }
    }
}
