package net.jolo.nomadstotem.block.custom;

import com.mojang.serialization.MapCodec;
import net.jolo.nomadstotem.block.entity.DepartureSiteBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

public class DepartureSiteBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE = Block.box(2,0,2,14,2,14);
    public static final MapCodec<DepartureSiteBlock> CODEC = simpleCodec(DepartureSiteBlock::new);

    public DepartureSiteBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    //Block Entity Stuff
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DepartureSiteBlockEntity(pos, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.literal("This is a debug item. Place it where a totem once was, to restore teleport function"));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            if (!(player instanceof ServerPlayer serverPlayer)) return ItemInteractionResult.FAIL;
            if (!(level.getBlockEntity(pos) instanceof DepartureSiteBlockEntity departureSiteBlockEntity)) return ItemInteractionResult.FAIL;
            if (serverPlayer.getServer() == null) return ItemInteractionResult.FAIL;
            GlobalPos globalPos = departureSiteBlockEntity.totemLocation;
            if (globalPos == null) {
                player.displayClientMessage(Component.literal("§cThis departure site does not have a destination yet"), false);
                return ItemInteractionResult.SUCCESS;
            }
            ServerLevel targetLevel = serverPlayer.getServer().getLevel(globalPos.dimension());
            if (targetLevel == null) {
                player.displayClientMessage(Component.literal("§4Something went wrong with finding the destination. Contact a server admin"), false);
                return ItemInteractionResult.SUCCESS;
            }
            BlockPos blockPos = globalPos.pos();
            Entity mount = serverPlayer.getRootVehicle();
            if (mount == player) serverPlayer.teleportTo(targetLevel, blockPos.getX(), blockPos.getY(), blockPos.getZ(), Set.of(), player.getYRot(), player.getXRot());
            else {
                player.stopRiding();
                Entity newMount = mount.changeDimension(new DimensionTransition(targetLevel, blockPos.getCenter(), Vec3.ZERO, mount.getYRot(), mount.getXRot(), DimensionTransition.DO_NOTHING));
                serverPlayer.teleportTo(targetLevel, blockPos.getX(), blockPos.getY(), blockPos.getZ(), Set.of(), player.getYRot(), player.getXRot());
                if (newMount != null) serverPlayer.startRiding(newMount, true);

            }
        }
        return ItemInteractionResult.SUCCESS;
    }
}
