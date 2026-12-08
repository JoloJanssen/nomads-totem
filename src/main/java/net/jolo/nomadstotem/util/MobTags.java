package net.jolo.nomadstotem.util;

import net.jolo.nomadstotem.NomadsTotem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public class MobTags {
    public static final TagKey<EntityType<?>> AGGRO_NEUTRALS = create("aggro_neutral_mobs");

    private static TagKey<EntityType<?>> create(String path) {
        return TagKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(NomadsTotem.MOD_ID, path));
    }
}
