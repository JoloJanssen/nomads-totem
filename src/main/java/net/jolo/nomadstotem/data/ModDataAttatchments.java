package net.jolo.nomadstotem.data;

import com.mojang.serialization.Codec;
import net.jolo.nomadstotem.NomadsTotem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModDataAttatchments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, NomadsTotem.MOD_ID);

    // Serialization via codec
    public static final Supplier<AttachmentType<Integer>> PLAYER_WRATH = ATTACHMENT_TYPES.register(
            "player_wrath", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
