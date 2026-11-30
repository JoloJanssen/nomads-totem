package net.jolo.nomadstotem.block.entity;

import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.block.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, NomadsTotem.MOD_ID);

    public static final Supplier<BlockEntityType<TotemBlockEntity>> PEDESTAL_BE =
            BLOCK_ENTITIES.register("pedestal_be" , () -> BlockEntityType.Builder.of(
                    TotemBlockEntity::new, ModBlocks.TOTEM.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
