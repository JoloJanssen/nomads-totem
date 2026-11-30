package net.jolo.nomadstotem.block.entity;

import net.jolo.nomadstotem.data.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TotemBlockEntity extends BlockEntity {
    public float totem_wrath = 0;
    public float totem_favour = 0;
    public float totem_taint = 0;

    public TotemBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.TOTEM_BE.get(), pos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("totem_wrath", totem_wrath);
        tag.putFloat("totem_favour", totem_favour);
        tag.putFloat("totem_taint", totem_taint);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        totem_wrath = tag.getFloat("totem_wrath");
        totem_favour = tag.getFloat("totem_favour");
        totem_taint = tag.getFloat("totem_taint");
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

    //Data from itemstack to blockstate
    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.totem_wrath = input.getOrDefault(ModDataComponents.TOTEM_WRATH.get(), 0).floatValue();
        this.totem_favour = input.getOrDefault(ModDataComponents.TOTEM_FAVOUR.get(), 0).floatValue();
        this.totem_taint = input.getOrDefault(ModDataComponents.TOTEM_TAINT.get(), 0).floatValue();
    }

    //Data from blockstate to itemstack
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.TOTEM_WRATH.get(), this.totem_wrath);
        components.set(ModDataComponents.TOTEM_FAVOUR.get(), this.totem_favour);
        components.set(ModDataComponents.TOTEM_TAINT.get(), this.totem_taint);
    }
}
