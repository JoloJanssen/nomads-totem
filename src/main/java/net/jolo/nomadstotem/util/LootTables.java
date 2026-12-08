package net.jolo.nomadstotem.util;

import net.jolo.nomadstotem.NomadsTotem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

public class LootTables {
    public static final ResourceKey<LootTable> SETTLE_REWARD = create("rewards/settle_reward");
    public static final ResourceKey<LootTable> TIPPED_ARROW_REWARD = create("rewards/tipped_arrow_reward");
    public static final ResourceKey<LootTable> SPECIAL_REWARD = create("rewards/special_reward");

    private static ResourceKey<LootTable> create(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(NomadsTotem.MOD_ID, path));
    }
}
