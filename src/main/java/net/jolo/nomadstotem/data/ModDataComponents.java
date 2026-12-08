package net.jolo.nomadstotem.data;

import com.mojang.serialization.Codec;
import net.jolo.nomadstotem.NomadsTotem;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE,NomadsTotem.MOD_ID);

    //Block Pos Data Component
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TOTEM_WRATH = register("totem_wrath",
            builder -> builder.persistent(Codec.INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MAX_TOTEM_WRATH = register("max_totem_wrath",
            builder -> builder.persistent(Codec.INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> TOTEM_FAVOUR = register("totem_favour",
            builder -> builder.persistent(Codec.DOUBLE));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> TOTEM_TAINT_OVERWORLD = register("totem_taint_overworld",
            builder -> builder.persistent(Codec.DOUBLE));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> TOTEM_TAINT_NETHER = register("totem_taint_nether",
            builder -> builder.persistent(Codec.DOUBLE));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> TOTEM_TAINT_END = register("totem_taint_end",
            builder -> builder.persistent(Codec.DOUBLE));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> TOTEM_TAINT_OTHER = register("totem_taint_other",
            builder -> builder.persistent(Codec.DOUBLE));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> TOTEM_UPGRADE_DIAMOND = register("totem_upgrade_diamond",
            builder -> builder.persistent(Codec.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> TOTEM_UPGRADE_NETHERITE = register("totem_upgrade_netherite",
            builder -> builder.persistent(Codec.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> TOTEM_UPGRADE_ELYTRA = register("totem_upgrade_elytra",
            builder -> builder.persistent(Codec.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<GlobalPos>>> SETTLES = register("settles",
            builder -> builder
                    .persistent(GlobalPos.CODEC.listOf())
                    .networkSynchronized(GlobalPos.STREAM_CODEC.apply(ByteBufCodecs.list()))
                    .cacheEncoding()
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<UUID>>> PLAYERS = register("players",
            builder -> builder
                    .persistent(UUIDUtil.CODEC.listOf())
                    .networkSynchronized(UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()))
                    .cacheEncoding()
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> TOTEM_LOCATION = register("totem_location",
            builder -> builder.persistent(GlobalPos.CODEC));

    //Helper Methods
    private static <T>DeferredHolder<DataComponentType<?>,DataComponentType<T>> register(String name,
                                                                                         UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return DATA_COMPONENT_TYPES.register(name, () -> builderOperator.apply(DataComponentType.builder()).build());
    }

    public static void register(IEventBus eventBus) {
        DATA_COMPONENT_TYPES.register(eventBus);
    }

}
