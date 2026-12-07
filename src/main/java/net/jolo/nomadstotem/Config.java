package net.jolo.nomadstotem;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue MINIMUM_TRAVEL_DISTANCE_REWARD = BUILDER
            .translation("Minimum Distance")
            .comment("The minimum distance a totem has move to gain favor reward. Moving it less than this, does not count as \"moving\" it. Favour is rewarded based on the average between minimum and maximum.")
            .defineInRange("min_distance", 3000, 0, Integer.MAX_VALUE-1);
    public static final ModConfigSpec.IntValue MAXIMUM_TRAVEL_DISTANCE_REWARD = BUILDER
            .translation("Maximum Distance")
            .comment("The maximum distance a totem can move to cap out the favor reward. Favour is rewarded based on the average between minimum and maximum.")
            .defineInRange("max_distance", 23000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue FAVOUR_AMPLIFIER = BUILDER
            .translation("Favour Amplifier")
            .comment("An amplifier on the favour gain. 1 for normal scaling, 2 for double scaling, 1.5 for 1.5x scaling.")
            .defineInRange("favour_amp", 1d, 0d, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue TOTEM_STORAGE = BUILDER
            .translation("Maximum Totem Wrath")
            .comment("The maximum wrath a totem can store. Increasing this allows for more time to stay in 1 place.")
            .defineInRange("max_totem_wrath", 360, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue ANIMAL_REWARDS = BUILDER
            .translation("Maximum Totem Wrath")
            .comment("The maximum wrath a totem can store. Increasing this allows for more time to stay in 1 place.")
            .defineInRange("animal_rewards", 3, 1, 32);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }
}
