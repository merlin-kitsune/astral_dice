package com.merlinkitsune.astral_dice.party;

import net.minecraft.world.entity.OwnableEntity;
import java.util.UUID;

/** Do not resolve the owner entity. It may be outside the client's tracking range. */
final class PartyOwner {
    private PartyOwner() {}

    static UUID id(OwnableEntity entity) {
        var ref = entity.getOwnerReference();
        return ref == null ? null : ref.getUUID();
    }
}
