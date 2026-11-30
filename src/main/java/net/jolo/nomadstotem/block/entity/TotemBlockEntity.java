package net.jolo.nomadstotem.block.entity;

import net.jolo.nomadstotem.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class TotemBlockEntity extends BlockEntity {
    public final ItemStackHandler inventory = new ItemStackHandler(1) {
        //Limit stacksize to 1 per slot
        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return 1;
        }

        //Update all neighbors
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (!level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }
    };
    public float totem_wrath = 0;
    public float totem_favour = 0;
    public float totem_taint = 0;


    public TotemBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.PEDESTAL_BE.get(), pos, blockState);
    }

    public void clearContents() {
        inventory.setStackInSlot(0, ItemStack.EMPTY);
    }

    //Drops container inventory
    public void drops() {
        SimpleContainer inv = new SimpleContainer(inventory.getSlots());
        for(int i = 0; i < inventory.getSlots(); i++) {
            inv.setItem(i, inventory.getStackInSlot(i));
        }

        Containers.dropContents(this.level, this.worldPosition, inv);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putFloat("totem_wrath", totem_wrath);
        tag.putFloat("totem_favour", totem_favour);
        tag.putFloat("totem_taint", totem_taint);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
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
