package net.jolo.nomadstotem.event;

import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.data.ModDataAttatchments;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = NomadsTotem.MOD_ID)
public class ModEvent {
    private static final int INTERVAL = 100; // ticks between check (20 = once per second) Set INTERVAL to 100 for release

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Staggering per player
        if ((player.tickCount + player.getId()) % INTERVAL != 0) return;
        if (player.gameMode.isCreative()) return;

        //Ran every INTERVAL ticks (1/24 default, 0.04167f)
        if (player.getRandom().nextDouble() < 0.5) {
            int wrath = player.getData(ModDataAttatchments.PLAYER_WRATH);
            wrath ++;
            player.setData(ModDataAttatchments.PLAYER_WRATH, wrath);
        }
    }


}
