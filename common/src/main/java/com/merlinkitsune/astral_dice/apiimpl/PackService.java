package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import com.merlinkitsune.astral_dice.research.PackResearch;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.shop.ChipShopService;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import com.merlinkitsune.starengine.api.astral.PackAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.slf4j.LoggerFactory;

import java.util.EnumSet;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/** Shared by the three loaders. Player data stays with its normal owner. */
public final class PackService implements PackAccess {
    static final PackService INSTANCE = new PackService();
    private PackService() {}

    private static final AtomicBoolean PENDING = new AtomicBoolean();

    // Coalesce script writes until the next server tick. A script-only reload has no datapack sync.
    public static void flush(net.minecraft.server.MinecraftServer server) {
        if (PENDING.get() && PENDING.getAndSet(false)) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) ChipResearch.refresh(player);
        }
        com.merlinkitsune.astral_dice.research.ResearchService.INSTANCE.flush(server);
    }

    @Override public void clearOverrides() {
        PackResearch.clear();
        PackParameters.clear();
        PENDING.set(true);
    }

    @Override public void researchMode(String id, Mode mode) { PackResearch.set(id, mode); PENDING.set(true); }
    @Override public Progress research(ServerPlayer player, String id) { return PackResearch.progress(player, id); }
    @Override public boolean changeResearch(ServerPlayer player, String id, Action action) {
        return PackResearch.change(player, id, action);
    }

    @Override public String required(ItemStack stack) {
        ChipResearch topic = stack.isEmpty() ? null : ChipResearch.required(stack.getItem());
        return topic == null ? "" : topic.id();
    }
    @Override public boolean canUse(ServerPlayer player, ItemStack stack) {
        return !stack.isEmpty() && !ChipResearch.locked(player, stack);
    }
    @Override public void setParameter(String group, String id, String field, int value) {
        PackParameters.set(group, id, field, value);
        PENDING.set(true);
    }
    @Override public int parameter(String group, String id, String field) {
        return PackParameters.get(group, id, field);
    }

    @Override public Tokens tokens(ServerPlayer player) {
        var b = TokenWallet.balance(player);
        return new Tokens(b.available(), b.capacity(), b.frozen(), b.own(), b.takeHome(), b.pooled());
    }

    @Override public int resource(ServerPlayer player, Resource key) {
        return switch (key) {
            case HEALING -> HealingManager.getPoints(player);
            case STARLIGHT -> StarLightManager.get(player);
            case CHARGE -> ChargeManager.getStacks(player);
            case MARK -> MarkManager.getLevel(player);
            case COUNTER -> CounterStateManager.charges(player);
            case REFRESH -> ChipShopState.get(player).refreshesLeft();
            case VOUCHER -> ChipShopState.get(player).vouchers();
            case TOKEN -> TokenWallet.balance(player).available();
        };
    }

    @Override public int award(ServerPlayer player, Resource key, int amount) {
        if (amount < 1 || amount > 1000000) throw new IllegalArgumentException("award amount must be 1..1000000");
        switch (key) {
            case HEALING -> HealingManager.add(player, amount);
            case STARLIGHT -> StarLightManager.add(player, amount);
            case CHARGE -> ChargeManager.addStacks(player, amount);
            case MARK -> {
                for (int i = 0; i < amount; i++) {
                    int before = MarkManager.getLevel(player);
                    if (MarkManager.apply(player) <= before) break;
                }
            }
            case COUNTER -> CounterStateManager.grant(player, amount);
            case REFRESH -> ChipShopState.store(player, ChipShopState.get(player).withUpgradeRefreshesGranted(amount));
            case VOUCHER -> ChipShopService.grantVouchers(player, amount);
            case TOKEN -> TokenWallet.credit(player, amount);
        }
        return resource(player, key);
    }

    private record Watch(Kind kind, Consumer<Observation> listener) {}
    private final CopyOnWriteArrayList<Watch> watchers = new CopyOnWriteArrayList<>();
    private final ThreadLocal<EnumSet<Kind>> delivering = ThreadLocal.withInitial(() -> EnumSet.noneOf(Kind.class));

    @Override public Runnable observe(Kind kind, Consumer<Observation> listener) {
        Watch watch = new Watch(Objects.requireNonNull(kind), Objects.requireNonNull(listener));
        watchers.add(watch);
        return () -> watchers.removeIf(w -> w == watch);
    }

    public static void emit(Kind kind, ServerPlayer player, LivingEntity target, String id, long amount) {
        if (INSTANCE.watchers.isEmpty()) return;
        var active = INSTANCE.delivering.get();
        if (!active.add(kind)) return;
        try {
            Observation event = new Observation(kind, player, target, id, amount);
            for (Watch w : INSTANCE.watchers) {
                if (w.kind() != kind) continue;
                try {
                    w.listener().accept(event);
                } catch (RuntimeException failure) {
                    LoggerFactory.getLogger(PackService.class).error("Observer failed for " + kind, failure);
                }
            }
        } finally {
            active.remove(kind);
            if (active.isEmpty()) INSTANCE.delivering.remove();
        }
    }
}
