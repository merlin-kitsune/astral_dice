package net.minecraft.tags;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/** Only on the 1.20.1 test classpath. Its vanilla ItemTags would bootstrap the entire Forge item registry. */
public final class ItemTags {
    public static TagKey<Item> create(ResourceLocation id) {
        return TagKey.create(null, id);
    }
}
