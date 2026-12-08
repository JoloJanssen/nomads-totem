package net.jolo.nomadstotem.block;

import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.block.custom.DepartureSiteBlock;
import net.jolo.nomadstotem.block.custom.TotemBlock;
import net.jolo.nomadstotem.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NomadsTotem.MOD_ID);

    //Simple Blocks
    /*
    public static final DeferredBlock<Block> SIMPLE_BLOCK = registerBlock("simple_block", () -> new Block(BlockBehaviour.Properties.of()
            .strength(4f).requiresCorrectToolForDrops().sound(SoundType.AMETHYST)));
     */

    //Custom Blocks
    public static final DeferredBlock<Block> TOTEM = registerBlock("totem_block",
            () -> new TotemBlock(BlockBehaviour.Properties.of().noOcclusion().strength(1f).randomTicks()));
    public static final DeferredBlock<Block> DEPARTURE_SITE = registerBlock("departure_site_block",
            () -> new DepartureSiteBlock(BlockBehaviour.Properties.of().noOcclusion().strength(1f).requiresCorrectToolForDrops()));

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
