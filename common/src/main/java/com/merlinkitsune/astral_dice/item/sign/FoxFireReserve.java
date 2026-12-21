package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/** 降神仍在别人身上时，把卸牌时剩下的狐光留给原施法记录，不能在重新装备时取回。 */
final class FoxFireReserve {
    private FoxFireReserve() {}

    private static SignActiveTargetStorage storage(LivingEntity caster) {
        return caster.level() instanceof ServerLevel level ? SignActiveTargetStorage.find(level.getServer()) : null;
    }

    private static SignActiveTargetState.Cast current(SignActiveTargetStorage storage, LivingEntity caster) {
        var cast = storage == null ? null : storage.state.get(caster.getUUID());
        return cast != null && cast.active() && TeruSignItem.SIGN_ID.equals(cast.signId()) ? cast : null;
    }

    static void detach(LivingEntity caster, int amount) {
        var storage = storage(caster);
        var cast = current(storage, caster);
        if (cast == null || cast.reserve() >= 0 || cast.target().equals(caster.getUUID())) return;
        storage.state.reserveFoxFire(cast, amount);
        storage.setDirty();
    }

    static int layers(LivingEntity caster) {
        var cast = current(storage(caster), caster);
        return cast != null && cast.reserve() >= 0 ? cast.reserve() : TeruSignItem.getLayers(caster);
    }

    static void adjust(LivingEntity caster, int delta) {
        var storage = storage(caster);
        var cast = current(storage, caster);
        if (cast == null) return;
        if (cast.reserve() < 0) {
            TeruSignItem.addLayers(caster, delta);
        } else {
            storage.state.reserveFoxFire(cast, Math.max(0, Math.min(TeruSignItem.MAX_HUGUANG, cast.reserve() + delta)));
            storage.setDirty();
        }
    }
}
