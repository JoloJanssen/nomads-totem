package net.jolo.nomadstotem.block.custom;

import com.mojang.serialization.MapCodec;
import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.block.entity.TotemBlockEntity;
import net.jolo.nomadstotem.data.ModDataAttatchments;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class TotemBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE = Block.box(2,0,2,14,13,14);
    public static final MapCodec<TotemBlock> CODEC = simpleCodec(TotemBlock::new);
    private static final List<Item> UPGRADE_ITEMS =
            List.of(
                    Items.DIAMOND, Items.NETHERITE_INGOT, Items.DRAGON_EGG
            );

    public TotemBlock(Properties properties) {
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
        return new TotemBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            if (!UPGRADE_ITEMS.contains(stack.getItem())) {
                if (level.getBlockEntity(pos) instanceof TotemBlockEntity totemBlockEntity) {
                    int player_wrath = player.getData(ModDataAttatchments.PLAYER_WRATH);
                    player.setData(ModDataAttatchments.PLAYER_WRATH, 0);
                    totemBlockEntity.totem_wrath = totemBlockEntity.totem_wrath + player_wrath;
                    //totemBlockEntity.totem_favour += 2;
                    //totemBlockEntity.totem_taint += 3;
                    level.playSound(player, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1f, 1f);

                    totemBlockEntity.setChanged();
                    level.setBlock(pos, state, 3);
                }
            } else {
                //Upgrade logic here
                NomadsTotem.LOGGER.info("HELLO FROM TOTEMBLOCK USE ITEM ON");
            }
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.nomadstotem.totem_block"));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
