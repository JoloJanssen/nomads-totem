package net.jolo.nomadstotem.component;

import com.mojang.serialization.Codec;
import net.jolo.nomadstotem.NomadsTotem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.UnaryOperator;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE,NomadsTotem.MOD_ID);

    //Block Pos Data Component
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> TOTEM_WRATH = register("totem_wrath",
            builder -> builder.persistent(Codec.FLOAT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> TOTEM_FAVOUR = register("totem_favour",
            builder -> builder.persistent(Codec.FLOAT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> TOTEM_TAINT = register("totem_taint",
            builder -> builder.persistent(Codec.FLOAT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> PLAYER_WRATH = register("player_wrath",
            builder -> builder.persistent(Codec.FLOAT));

    //Helper Methods
    private static <T>DeferredHolder<DataComponentType<?>,DataComponentType<T>> register(String name,
                                                                                         UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return DATA_COMPONENT_TYPES.register(name, () -> builderOperator.apply(DataComponentType.builder()).build());
    }

    public static void register(IEventBus eventBus) {
        DATA_COMPONENT_TYPES.register(eventBus);
    }

}
