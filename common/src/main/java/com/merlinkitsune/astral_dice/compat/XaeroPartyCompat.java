package com.merlinkitsune.astral_dice.compat;

import com.merlinkitsune.astral_dice.party.PartyManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Xaero 世界地图 / 小地图的服务端同步玩家追踪适配（零硬依赖，纯反射代理）。
 *
 * <p>注册 {@code astral_dice} 追踪器到两款 Xaero 的 {@code SyncedPlayerTrackerSystemManager}：
 * 同属星之骰戏队伍的在线玩家返回 tracking level {@code 2}（地图全图常显头像）。
 * 若双方同时处于 FTB Teams 或 Open Parties and Claims（OPAC）同队/结盟关系中，
 * 则显式返回 {@code 0} 退让给对方原生追踪器，避免重复显示。
 */
public final class XaeroPartyCompat {

    private static final Logger LOGGER = LoggerFactory.getLogger(XaeroPartyCompat.class);
    private static final String TRACKER_ID = "astral_dice";

    private XaeroPartyCompat() {
    }

    public static void register(MinecraftServer server) {
        if (server == null) return;
        registerInto(server, "Xaero's World Map",
                "xaero.map.server.MinecraftServerData",
                "xaero.map.server.radar.tracker.ISyncedPlayerTrackerSystem");
        registerInto(server, "Xaero's Minimap",
                "xaero.common.server.MinecraftServerData",
                "xaero.common.server.radar.tracker.ISyncedPlayerTrackerSystem");
    }

    private static void registerInto(
            MinecraftServer server,
            String modLabel,
            String serverDataClassName,
            String trackerInterfaceName
    ) {
        try {
            Class<?> serverDataCls = Class.forName(serverDataClassName);
            Class<?> trackerIface = Class.forName(trackerInterfaceName);
            Method getData = serverDataCls.getMethod("get", MinecraftServer.class);
            Object serverData = getData.invoke(null, server);
            if (serverData == null) {
                LOGGER.debug("[Astral Dice] {} server data unavailable; skipping party tracker registration.", modLabel);
                return;
            }
            Method getManager = serverDataCls.getMethod("getSyncedPlayerTrackerSystemManager");
            Object manager = getManager.invoke(serverData);
            if (manager == null) return;
            Method register = manager.getClass().getMethod("register", String.class, trackerIface);

            Object proxy = Proxy.newProxyInstance(
                    trackerIface.getClassLoader(),
                    new Class<?>[]{trackerIface},
                    (instance, method, args) -> {
                        String name = method.getName();
                        if ("getTrackingLevel".equals(name) && args != null && args.length == 2) {
                            Player tracker = args[0] instanceof Player p ? p : null;
                            Player tracked = args[1] instanceof Player p ? p : null;
                            return trackingLevel(server, tracker, tracked);
                        }
                        if ("isPartySystem".equals(name)) {
                            return Boolean.TRUE;
                        }
                        if ("toString".equals(name)) {
                            return "AstralDiceXaeroTracker(" + modLabel + ")";
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(instance);
                        }
                        if ("equals".equals(name) && args != null && args.length == 1) {
                            return instance == args[0];
                        }
                        return null;
                    });
            register.invoke(manager, TRACKER_ID, proxy);
            LOGGER.info("[Astral Dice] Registered Xaero party player tracker for {}.", modLabel);
        } catch (ClassNotFoundException absent) {
            LOGGER.debug("[Astral Dice] {} not present; skipping party tracker registration.", modLabel);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            LOGGER.warn("[Astral Dice] Failed to register Xaero party player tracker for {}: {}", modLabel, ex.toString());
        }
    }

    public static int trackingLevel(MinecraftServer server, Player tracker, Player tracked) {
        if (server == null || tracker == null || tracked == null) return 0;
        UUID a = tracker.getUUID();
        UUID b = tracked.getUUID();
        if (a.equals(b)) return 0;
        if (!PartyManager.sameParty(server, a, b)) return 0;
        if (sharesExternalParty(server, a, b)) return 0;
        return 2;
    }

    private static boolean sharesExternalParty(MinecraftServer server, UUID a, UUID b) {
        return FtbTeamsProbe.sharesPartyOrAlly(a, b) || OpacProbe.sharesPartyOrAlly(server, a, b);
    }

    private static final class FtbTeamsProbe {
        private static final boolean PRESENT;
        private static final Method API_METHOD;
        private static final Method IS_LOADED;
        private static final Method GET_MANAGER;
        private static final Method SAME_TEAM;
        private static final Method GET_TEAM_FOR_PLAYER;
        private static final Method IS_ALLY;

        static {
            boolean present = false;
            Method api = null, loaded = null, manager = null, same = null, getTeam = null, ally = null;
            try {
                Class<?> apiCls = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI");
                Class<?> managerCls = Class.forName("dev.ftb.mods.ftbteams.api.TeamManager");
                Class<?> teamCls = Class.forName("dev.ftb.mods.ftbteams.api.Team");
                api = apiCls.getMethod("api");
                Class<?> accessorCls;
                try {
                    accessorCls = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI$API");
                } catch (ClassNotFoundException older) {
                    accessorCls = apiCls;
                }
                loaded = accessorCls.getMethod("isManagerLoaded");
                manager = accessorCls.getMethod("getManager");
                same = managerCls.getMethod("arePlayersInSameTeam", UUID.class, UUID.class);
                try {
                    getTeam = managerCls.getMethod("getTeamForPlayerID", UUID.class);
                    ally = teamCls.getMethod("isAlly", UUID.class);
                } catch (NoSuchMethodException ignored) {
                    getTeam = null;
                    ally = null;
                }
                present = true;
            } catch (ClassNotFoundException | NoSuchMethodException | LinkageError ignored) {
            }
            PRESENT = present;
            API_METHOD = api;
            IS_LOADED = loaded;
            GET_MANAGER = manager;
            SAME_TEAM = same;
            GET_TEAM_FOR_PLAYER = getTeam;
            IS_ALLY = ally;
        }

        static boolean sharesPartyOrAlly(UUID a, UUID b) {
            if (!PRESENT) return false;
            try {
                Object access = API_METHOD.invoke(null);
                if (access == null || !Boolean.TRUE.equals(IS_LOADED.invoke(access))) return false;
                Object mgr = GET_MANAGER.invoke(access);
                if (mgr == null) return false;
                if (Boolean.TRUE.equals(SAME_TEAM.invoke(mgr, a, b))) return true;
                if (GET_TEAM_FOR_PLAYER != null && IS_ALLY != null) {
                    Object team = GET_TEAM_FOR_PLAYER.invoke(mgr, a);
                    if (team instanceof Optional<?> opt) team = opt.orElse(null);
                    if (team != null && Boolean.TRUE.equals(IS_ALLY.invoke(team, b))) return true;
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            }
            return false;
        }
    }

    private static final class OpacProbe {
        private static final boolean PRESENT;
        private static final Method API_GET;
        private static final Method GET_MANAGER;
        private static final Method GET_PARTY;
        private static final Method GET_ID;
        private static final Method IS_ALLY;

        static {
            boolean present = false;
            Method apiGet = null, getManager = null, getParty = null, getId = null, isAlly = null;
            try {
                Class<?> apiCls = Class.forName("xaero.pac.common.server.api.OpenPACServerAPI");
                Class<?> managerCls = Class.forName("xaero.pac.common.server.parties.party.api.IPartyManagerAPI");
                Class<?> partyCls = Class.forName("xaero.pac.common.server.parties.party.api.IServerPartyAPI");
                apiGet = apiCls.getMethod("get", MinecraftServer.class);
                getManager = apiCls.getMethod("getPartyManager");
                getParty = managerCls.getMethod("getPartyByMember", UUID.class);
                getId = partyCls.getMethod("getId");
                try {
                    isAlly = partyCls.getMethod("isAlly", UUID.class);
                } catch (NoSuchMethodException ignored) {
                    isAlly = null;
                }
                present = true;
            } catch (ClassNotFoundException | NoSuchMethodException | LinkageError ignored) {
            }
            PRESENT = present;
            API_GET = apiGet;
            GET_MANAGER = getManager;
            GET_PARTY = getParty;
            GET_ID = getId;
            IS_ALLY = isAlly;
        }

        static boolean sharesPartyOrAlly(MinecraftServer server, UUID a, UUID b) {
            if (!PRESENT) return false;
            try {
                Object access = API_GET.invoke(null, server);
                if (access == null) return false;
                Object mgr = GET_MANAGER.invoke(access);
                if (mgr == null) return false;
                Object partyA = GET_PARTY.invoke(mgr, a);
                Object partyB = GET_PARTY.invoke(mgr, b);
                if (partyA == null || partyB == null) return false;
                Object idA = GET_ID.invoke(partyA);
                Object idB = GET_ID.invoke(partyB);
                if (Objects.equals(idA, idB)) return true;
                if (IS_ALLY != null && idB instanceof UUID otherId) {
                    return Boolean.TRUE.equals(IS_ALLY.invoke(partyA, otherId));
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            }
            return false;
        }
    }
}
