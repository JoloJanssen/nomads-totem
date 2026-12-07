package net.jolo.nomadstotem.util;

import net.jolo.nomadstotem.NomadsTotem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootTable;

public class ModTags {
    public static final TagKey<Item> TOTEM_INTERACT_ITEMS = create("totem_interact_items");

    private static TagKey<Item> create(String path) {
        return TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(NomadsTotem.MOD_ID, path));
    }
}
