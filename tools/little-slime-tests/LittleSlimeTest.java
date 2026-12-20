package com.merlinkitsune.astral_dice.item.sign;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Exercise the same Healing counter, NBT codec and range check that run on the server. */
public final class LittleSlimeTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
    }

    private static LittleSlimeState reload(LittleSlimeState state) {
        var nbt = LittleSlimeState.CODEC.encodeStart(NbtOps.INSTANCE, state).result().orElseThrow();
        return LittleSlimeState.CODEC.parse(NbtOps.INSTANCE, nbt).result().orElseThrow();
    }

    private static LittleSlimeState legacy(UUID owner, UUID first, UUID second) {
        var row = new JsonObject();
        row.add("owner", UUIDUtil.CODEC.encodeStart(JsonOps.INSTANCE, owner).result().orElseThrow());
        row.addProperty("remainder", 1);
        var ids = new JsonArray();
        for (UUID id : new UUID[]{first, second}) {
            ids.add(UUIDUtil.CODEC.encodeStart(JsonOps.INSTANCE, id).result().orElseThrow());
        }
        row.add("slimes", ids);
        var saved = new JsonArray();
        saved.add(row);
        return LittleSlimeState.CODEC.parse(JsonOps.INSTANCE, saved).result().orElseThrow();
    }

    public static void main(String[] args) {
        var a = new UUID(1, 1);
        var b = new UUID(1, 2);
        var first = new UUID(2, 1);
        var second = new UUID(2, 2);
        var retired = new UUID(2, 3);
        var state = new LittleSlimeState();

        check(LuluPotential.LIFETIME_TICKS == 12_000, "ten minutes in game ticks");
        check(state.consume(a, 1) == 0, "one stack is not enough");
        check(state.consume(a, 0) == 0 && state.consume(a, -2) == 0, "ignore non-positive amounts");
        check(state.consume(b, 3) == 1, "the second owner has a separate counter");
        state = reload(state);
        check(state.consume(a, 1) == 1, "unspent half-pair survives reload");
        check(state.consume(a, 10) == 2, "one settlement places at most two");
        check(state.consume(a, 20) == 2, "a full bar still places at most two");
        check(state.consume(a, 1) == 0, "excess complete pairs do not roll over");
        check(state.consume(a, 1) == 1, "a new pair is independent of earlier placements");
        check(state.consume(a, 7) == 2, "odd bulk spend stays capped");
        state = reload(state);
        check(state.consume(a, 1) == 1, "only the odd stack carries across a save");
        check(state.consume(a, 4) + state.consume(a, 4) + state.consume(a, 4) == 6,
                "three separate settlements can place six");
        check(state.consume(b, 1) == 1, "B still has its own remainder");
        check(state.consume(a, 1) == 0 && state.resetProgress(a), "clear progress on death or removal");
        check(!state.resetProgress(a) && state.consume(a, 1) == 0, "cleared remainder cannot be spent");
        var data = LittleSlimeState.CODEC.encodeStart(JsonOps.INSTANCE, state).result().orElseThrow();
        check(!data.getAsJsonArray().get(0).getAsJsonObject().has("slimes"), "new placements need no UUID list");

        state = reload(legacy(a, first, second));
        check(state.consume(a, 1) == 1, "use the old save's remainder");
        check(!state.claimLegacy(b, first), "other owners cannot migrate this slime");
        check(!state.claimLegacy(a, retired), "a previously replaced entity must not reappear");
        check(state.claimLegacy(a, first), "a valid legacy entity gets one deadline");
        state = reload(state);
        check(!state.claimLegacy(a, first), "legacy migration cannot be replayed");
        check(state.claimLegacy(a, second), "a second unloaded entity can still migrate");
        check(LittleSlimeState.CODEC.encodeStart(JsonOps.INSTANCE, state).result().orElseThrow()
                .getAsJsonArray().size() == 0, "no lingering owner entry after migration");

        var origin = new Vec3(0.5, 64, -0.5);
        check(LuluPotential.inRange(origin, 6.5, 64, -0.5), "include exactly six blocks");
        check(!LuluPotential.inRange(origin, 6.501, 64, -0.5), "reject outside the radius");
        check(!LuluPotential.inRange(origin, 5.5, 64, 4.5), "reject corners of the search square");
        check(!LuluPotential.inRange(origin, 6.5, 65, -0.5), "include elevation in distance");
        check(LuluPotential.inRange(origin, -2.5, 60, -2.5), "negative coordinates and slopes");
        System.out.println("Little Slime checks passed: " + checks);
    }
}
