package net.jolo.nomadstotem.util;

import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.block.ModBlocks;
import net.jolo.nomadstotem.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NomadsTotem.MOD_ID);

    public static final Supplier<CreativeModeTab> NOMAD_ITEM_TAB = CREATIVE_MODE_TAB.register("nomad_item_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.TOTEM.asItem()))
                    .title(Component.translatable("creativetab.nomadstotem.nomad_items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.TOTEM);
                        output.accept(ModBlocks.DEPARTURE_SITE);
                        output.accept(ModItems.SHINY_ROCK);
                        output.accept(ModItems.OFFERING);
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
