package net.jolo.nomadstotem.block.custom;

import com.mojang.serialization.MapCodec;
import net.jolo.nomadstotem.Config;
import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.block.entity.TotemBlockEntity;
import net.jolo.nomadstotem.data.ModDataAttatchments;
import net.jolo.nomadstotem.data.ModDataComponents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
        if (level.getBlockEntity(pos) instanceof TotemBlockEntity totemBlockEntity) {
            if (!UPGRADE_ITEMS.contains(stack.getItem())) {
                //Feedback effects
                level.playSound(player, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1f, 1f);
                if (!level.isClientSide()) {
                    //New Settle?
                    GlobalPos newGlobalPos = GlobalPos.of(level.dimension(), pos);
                    List<GlobalPos> currentGlobalPos = new ArrayList<>(List.copyOf(totemBlockEntity.settles));
                    if (!currentGlobalPos.contains(newGlobalPos)) {
                        //Settling Code
                        settle(level, totemBlockEntity, player, currentGlobalPos, newGlobalPos);
                    }

                    //Add to Tribe
                    if (!totemBlockEntity.players.contains(player.getUUID())) {
                        totemBlockEntity.players.add(player.getUUID());
                        totemBlockEntity.max_totem_wrath = totemBlockEntity.max_totem_wrath + Config.TOTEM_STORAGE.getAsInt();
                        for (UUID uuid: totemBlockEntity.players) {
                            Player tribe_people = level.getServer().getPlayerList().getPlayer(uuid);
                            if (tribe_people == null) continue;
                            tribe_people.displayClientMessage(Component.literal("§2" + player.getDisplayName().getString() + " has joined the tribe!"), true);
                        }
                    }

                    //Store Wrath
                    int player_wrath = player.getData(ModDataAttatchments.PLAYER_WRATH);
                    if (totemBlockEntity.totem_wrath == totemBlockEntity.max_totem_wrath) {
                        player.displayClientMessage(Component.literal("§cThe totem could not cleanse any of your Wrath! You should settle elsewhere!"), true);
                    } else if (totemBlockEntity.totem_wrath + player_wrath > totemBlockEntity.max_totem_wrath) {
                        int remainder = totemBlockEntity.totem_wrath + player_wrath - totemBlockEntity.max_totem_wrath;
                        player.setData(ModDataAttatchments.PLAYER_WRATH, remainder);
                        totemBlockEntity.totem_wrath = totemBlockEntity.max_totem_wrath;
                        player.displayClientMessage(Component.literal("§cThe spirits of these lands are no longer want you here! The totem cleansed your Wrath partially! It is now full!"), true);
                    } else {
                        player.setData(ModDataAttatchments.PLAYER_WRATH, 0);
                        totemBlockEntity.totem_wrath = totemBlockEntity.totem_wrath + player_wrath;
                    }

                    //Update
                    totemBlockEntity.setChanged();
                    level.setBlock(pos, state, 3);
                }
            } else if (!level.isClientSide()) {
                //Upgrade logic here
                NomadsTotem.LOGGER.info("HELLO FROM TOTEMBLOCK UPGRADE");

            }
        }
        return ItemInteractionResult.SUCCESS;
    }

    //Run when new settle
    public static void settle(Level level, TotemBlockEntity totemBlockEntity, Player player,
                              List<GlobalPos> updateGlobalPos, GlobalPos newGlobalPos) {
        double lowestDistance = Config.MAXIMUM_TRAVEL_DISTANCE_REWARD.getAsInt() * Config.MAXIMUM_TRAVEL_DISTANCE_REWARD.getAsInt();
        for (GlobalPos globalPos : updateGlobalPos) {
            if (!globalPos.dimension().equals(newGlobalPos.dimension())) continue;
            if (globalPos.pos().closerThan(newGlobalPos.pos(), Config.MINIMUM_TRAVEL_DISTANCE_REWARD.getAsInt())) return;

            double distance = globalPos.pos().distSqr(newGlobalPos.pos());
            if (distance < lowestDistance) lowestDistance = distance;
        }
        if (lowestDistance == 0) return;
        lowestDistance = Math.sqrt(lowestDistance);
        double expectedRewardedDistance = (double) (Config.MAXIMUM_TRAVEL_DISTANCE_REWARD.getAsInt() - Config.MINIMUM_TRAVEL_DISTANCE_REWARD.getAsInt()) /2;
        double rewardableDistance = lowestDistance - Config.MINIMUM_TRAVEL_DISTANCE_REWARD.getAsInt();
        double expectedTotemWrath = (double) (Config.TOTEM_STORAGE.getAsInt() * 2) / 3;
        double amplifier = Config.FAVOUR_AMPLIFIER.getAsDouble();
        double rewardableWrath = 0;
        if (!totemBlockEntity.players.isEmpty()) rewardableWrath = (double) totemBlockEntity.totem_wrath / totemBlockEntity.players.size();
        double favourGain = amplifier * (rewardableWrath/expectedTotemWrath) * (rewardableDistance/expectedRewardedDistance);

        totemBlockEntity.totem_favour = totemBlockEntity.totem_favour + favourGain;
        totemBlockEntity.totem_wrath = 0;
        totemBlockEntity.max_totem_wrath = 0;
        totemBlockEntity.players.clear();

        updateGlobalPos.add(newGlobalPos);
        totemBlockEntity.settles = List.copyOf(updateGlobalPos);
    }


    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (stack.get(ModDataComponents.SETTLES) == null) {
            tooltipComponents.add(Component.translatable("tooltip.nomadstotem.totem_block_empty"));
        } else if (stack.get(ModDataComponents.SETTLES).isEmpty()) {
            tooltipComponents.add(Component.translatable("tooltip.nomadstotem.totem_block_empty"));
        } else {
            tooltipComponents.add(Component.literal("Settled Location: " ));
            for (GlobalPos globalPos : stack.get(ModDataComponents.SETTLES)) {
                if (globalPos.dimension().equals(Level.OVERWORLD))
                    tooltipComponents.add(Component.literal("§2Overworld§r: " + globalPos.pos().getX() + " " + globalPos.pos().getY() + " " + globalPos.pos().getZ()));
                else if (globalPos.dimension().equals(Level.NETHER))
                    tooltipComponents.add(Component.literal("§3Nether§r: " + globalPos.pos().getX() + " " + globalPos.pos().getY() + " " + globalPos.pos().getZ()));
                else if (globalPos.dimension().equals(Level.END))
                    tooltipComponents.add(Component.literal("§5End§r: " + globalPos.pos().getX() + " " + globalPos.pos().getY() + " " + globalPos.pos().getZ()));
            }

            if(Screen.hasShiftDown()) {
                tooltipComponents.add(Component.translatable("tooltip.nomadstotem.totem.shift_down"));
            } else {
                tooltipComponents.add(Component.translatable("tooltip.nomadstotem.totem.shift_up"));
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }


}
