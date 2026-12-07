package net.jolo.nomadstotem.item;

import net.jolo.nomadstotem.NomadsTotem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NomadsTotem.MOD_ID);

    public static final DeferredItem<Item> SHINY_ROCK = ITEMS.register("shiny_rock",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> OFFERING = ITEMS.register("offering",
            () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

}
