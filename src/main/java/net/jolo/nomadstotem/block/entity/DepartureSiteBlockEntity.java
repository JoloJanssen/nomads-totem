package net.jolo.nomadstotem.block.entity;

import net.jolo.nomadstotem.NomadsTotem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DepartureSiteBlockEntity extends BlockEntity {
    @Nullable
    public GlobalPos totemLocation;

    public DepartureSiteBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.DEPARTURE_SITE_BE.get(), pos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        if (totemLocation != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, totemLocation)
                    .resultOrPartial(err -> NomadsTotem.LOGGER.error("Failed to save Totem Location: {}", err))
                    .ifPresent(encoded -> tag.put("totem_location", encoded));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("totem_location")) {
            GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("totem_location"))
                    .resultOrPartial(err -> NomadsTotem.LOGGER.error("Failed to load Totem Location: {}", err))
                    .ifPresent(loaded -> this.totemLocation = loaded);
        } else {
            this.totemLocation = null;
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithFullMetadata(registries);
    }

}
