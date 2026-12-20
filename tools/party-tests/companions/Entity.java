package net.minecraft.world.entity;

import java.util.UUID;

public class Entity {
    private final UUID id = UUID.randomUUID();
    private final EntityType<?> type;
    public boolean spectator;

    public Entity(EntityType<?> type) { this.type = type; }
    public EntityType<?> getType() { return type; }
    public UUID getUUID() { return id; }
    public boolean isSpectator() { return spectator; }
}
