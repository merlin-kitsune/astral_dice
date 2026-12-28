package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.starengine.api.astral.EntityActions.*;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.*;

import static com.merlinkitsune.astral_dice.apiimpl.EntityActionService.result;

/** Server-thread state for short-lived companion orders. No reservation and no delayed search for a target. */
public final class SignPlans {
    private SignPlans() {}
    private static final Map<UUID, Order> ORDERS = new HashMap<>();
    private static long sequence;

    private record Stack(ItemStack live, ItemStack copy) {
        Stack(ItemStack live) { this(live, live.copy()); }
        boolean matches(ItemStack current) { return live == current && ItemStack.matches(copy, current); }
    }

    public record Order(ServerPlayer owner, LivingEntity actor, ServerLevel world, ItemStack sign, Target target,
                        long token, long expires, List<Stack> snapshots, Draft draft) {
        boolean current() {
            return actor.level() == world && owner.level() == world && world.getGameTime() < expires
                    && ActorAuthority.owner(actor) == owner && snapshots.get(0).matches(BaseSignItem.equippedSignStack(actor))
                    && snapshots.get(1).live == TemporaryCardUtil.findEquippedDice(actor)
                    && DiceStarUpgrade.starLevel(snapshots.get(1).copy) == DiceStarUpgrade.starLevel(snapshots.get(1).live);
        }

        public Result execute() {
            if (!current()) return result(Reason.REJECTED);
            var fresh = calculate(actor, sign, target);
            if (!fresh.view.check().ready()) return fresh.view.check();
            if (!draft.matches(fresh) || !draft.destinations.equals(fresh.destinations)
                    || draft.bonus != fresh.bonus) return result(Reason.REJECTED);
            if (fresh.pack != null) {
                if (draft.pack.precision() != fresh.pack.precision() || draft.pack.damage() != fresh.pack.damage()
                        || snapshots.size() != fresh.pack.sources().size() + 2) return result(Reason.REJECTED);
                for (int i = 2; i < snapshots.size(); i++)
                    if (!snapshots.get(i).matches(fresh.pack.sources().get(i - 2).stack())) return result(Reason.REJECTED);
                if (!fresh.pack.execute(actor, target.entity())) return result(Reason.REJECTED);
            } else if (fresh.view.dragon().isPresent()) {
                if (!DragonSkill.confirm(actor, target.entity(), sign, fresh.view.dragon().get()))
                    return result(Reason.REJECTED);
            } else {
                SherrySignItem.launch(actor, fresh.destinations);
            }
            long cd = ActorSigns.startCooldown(actor, (BaseSignItem) sign.getItem());
            return new Result(fresh.view.returns() > 0 ? Reason.APPLIED : Reason.SCHEDULED, cd,
                    fresh.pack == null ? 0 : fresh.pack.taken());
        }
    }

    private record Draft(SignPlan view, PackCast pack, List<SherrySignItem.Throw> destinations, int bonus) {
        boolean matches(Draft fresh) {
            if (view.dragon().isEmpty()) return view.equals(fresh.view);
            var old = view.dragon().get();
            var now = fresh.view.dragon().orElse(null);
            // Income is not a change of consent. The wallet still has to approve the exact same charge.
            return now != null && old.scales() == now.scales() && old.limit() == now.limit()
                    && old.spent() == now.spent() && old.retained() == now.retained()
                    && old.budget() == now.budget() && old.debit() == now.debit();
        }

        static Draft failed(Result result) { return new Draft(SignPlan.rejected(result), null, List.of(), 0); }
    }

    private static Draft calculate(LivingEntity actor, ItemStack stack, Target target) {
        var sign = (BaseSignItem) stack.getItem();
        var ready = result(Reason.READY);
        if (sign instanceof SherrySignItem) {
            if (target.block() == null || target.face() != Direction.UP) return Draft.failed(result(Reason.INVALID_TARGET));
            long left = ActorSigns.remaining(actor, sign);
            if (left > 0) return Draft.failed(new Result(Reason.COOLDOWN, left, 0));
            if (sign.actorLockTicks(actor) > 0) return Draft.failed(result(Reason.REJECTED));
            var targets = SherrySignItem.findThrowTargets(actor);
            if (targets.isEmpty()) return Draft.failed(result(Reason.INVALID_TARGET));
            var throwsTo = SherrySignItem.specified(actor, target.block(), targets);
            if (throwsTo.isEmpty()) return Draft.failed(result(Reason.OBSTRUCTED));
            var list = throwsTo.stream().map(t -> new Landing(t.target().getUUID(), t.target().getName().getString(),
                    t.dest().x, t.dest().y, t.dest().z)).toList();
            return new Draft(new SignPlan(ready, 0, 0, List.of(), 0, false, 0, list, Optional.empty()),
                    null, throwsTo, SherrySignItem.getLayers(actor));
        }
        boolean recycle = sign instanceof MimiSignItem;
        if (!recycle && !(sign instanceof MegasSignItem || sign instanceof GptSignItem))
            return Draft.failed(result(Reason.UNSUPPORTED));
        var check = ActorSigns.run(actor, stack, target, false);
        if (!check.ready()) return Draft.failed(check);
        if (sign instanceof GptSignItem) {
            var cost = DragonSkill.quote(actor, stack);
            if (cost.isEmpty()) return Draft.failed(result(Reason.NOT_OWNED));
            return new Draft(new SignPlan(ready, 0, 0, List.of(), 0, false, 0, List.of(), cost), null, List.of(), 0);
        }
        var pack = PackCast.plan(actor, recycle);
        if (pack == null) return Draft.failed(result(Reason.LIMIT));
        return new Draft(new SignPlan(ready, 0, 0, pack.lines(), recycle ? pack.taken() + 1 : 0,
                recycle, pack.strikes(), List.of(), Optional.empty()), pack, List.of(), 0);
    }

    public static SignPlan inspect(ServerPlayer owner, LivingEntity actor, ItemStack sign, Target target, boolean prepare) {
        var draft = calculate(actor, sign, target);
        var view = draft.view;
        if (!prepare || !view.check().ready()) return view;
        List<Stack> snapshots = new ArrayList<>();
        snapshots.add(new Stack(sign));
        snapshots.add(new Stack(TemporaryCardUtil.findEquippedDice(actor)));
        if (draft.pack != null) for (var card : draft.pack.sources()) snapshots.add(new Stack(card.stack()));
        long token = ++sequence;
        long expires = actor.level().getGameTime() + (view.dragon().isPresent() || !view.landings().isEmpty() ? 40 : 600);
        ORDERS.put(actor.getUUID(), new Order(owner, actor, (ServerLevel) actor.level(), sign, target, token,
                expires, List.copyOf(snapshots), draft));
        return new SignPlan(view.check(), token, expires, view.materials(), view.returns(), view.overflow(),
                view.strikes(), view.landings(), view.dragon());
    }

    public static Order take(ServerPlayer owner, LivingEntity actor, long token) {
        var order = ORDERS.get(actor.getUUID());
        if (order == null || order.owner != owner || order.actor != actor || order.token != token) return null;
        return ORDERS.remove(actor.getUUID());
    }

    static void expire(MinecraftServer server) {
        ORDERS.values().removeIf(order -> order.world.getServer() == server && !order.current());
    }
    public static void clear(UUID actor) { ORDERS.remove(actor); }
    static void clearAll() { ORDERS.clear(); }
}
