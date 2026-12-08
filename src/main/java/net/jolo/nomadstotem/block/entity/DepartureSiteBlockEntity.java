package net.jolo.nomadstotem.block.entity;

import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.data.ModDataAttatchments;
import net.jolo.nomadstotem.data.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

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
