package net.jolo.nomadstotem.block.custom;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.jolo.nomadstotem.Config;
import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.block.entity.ModBlockEntities;
import net.jolo.nomadstotem.block.entity.TotemBlockEntity;
import net.jolo.nomadstotem.data.ModDataAttatchments;
import net.jolo.nomadstotem.data.ModDataComponents;
import net.jolo.nomadstotem.util.LootTables;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class TotemBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE = Block.box(2,0,2,14,13,14);
    public static final MapCodec<TotemBlock> CODEC = simpleCodec(TotemBlock::new);
    private static final List<Item> UPGRADE_ITEMS =
            List.of(
                    Items.DIAMOND, Items.NETHERITE_INGOT, Items.DRAGON_EGG
            );

    private static final List<Item> SPECIAL_REWARDS =
            List.of(
                    Items.DIAMOND, Items.NETHERITE_SCRAP, Items.IRON_BLOCK, Items.COOKIE, Items.WITHER_SKELETON_SKULL,
                    Items.GOLD_BLOCK, Items.ENCHANTED_GOLDEN_APPLE, Items.CAKE, Items.TOTEM_OF_UNDYING, Items.TRIAL_KEY,
                    Items.OMINOUS_TRIAL_KEY, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE
            );
    private static final List<EntityType<?>> ANIMALS =
            List.of(
                    EntityType.ARMADILLO, EntityType.BEE, EntityType.CAMEL, EntityType.CAT, EntityType.CHICKEN,
                    EntityType.COW, EntityType.DONKEY, EntityType.FOX, EntityType.FROG, EntityType.GLOW_SQUID,
                    EntityType.GOAT, EntityType.HORSE, EntityType.LLAMA, EntityType.PARROT, EntityType.PIG,
                    EntityType.RABBIT, EntityType.SHEEP, EntityType.SQUID, EntityType.STRIDER,
                    EntityType.TURTLE, EntityType.WANDERING_TRADER, EntityType.WOLF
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

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, ModBlockEntities.TOTEM_BE.get(), TotemBlockEntity::serverTick);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isClientSide) {
            int radius = 4;
            if (level.getBlockEntity(pos) instanceof TotemBlockEntity totemBlockEntity) {
                if (totemBlockEntity.totem_favour >= 10) radius = radius*2;
            }
            tickBoost(level, pos, radius, 1);
        }
        super.randomTick(state, level, pos, random);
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

        updateGlobalPos.add(newGlobalPos);
        if (totemBlockEntity.totem_favour >= 1) {
            for (int i = 0; i < totemBlockEntity.players.size(); i++) {
                for (GlobalPos pos: updateGlobalPos) {
                    dropTravelReward(level, player, pos, newGlobalPos);
                }
            }
        }
        //Fixed Loot item
        if (totemBlockEntity.totem_favour >= 2) {
            for (int i = 0; i < totemBlockEntity.players.size(); i++) {
                ItemStack itemStack = new ItemStack(Items.BUNDLE);
                ItemEntity itemEntity = new ItemEntity(level, newGlobalPos.pos().getX() + 0.5, newGlobalPos.pos().getY() + 0.5, newGlobalPos.pos().getZ() + 0.5, itemStack);
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
            }
        }
        //Tipped Arrows
        if (totemBlockEntity.totem_favour >= 4) {
            ServerLevel serverLevel = (ServerLevel) level;
            for (int i = 0; i < totemBlockEntity.players.size(); i++) {
                ResourceKey<LootTable> key = LootTables.TIPPED_ARROW_REWARD;
                LootParams params = new LootParams.Builder(serverLevel)
                        .withParameter(LootContextParams.ORIGIN, player.position())
                        .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD))
                        .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                        .withLuck(player.getLuck())
                        .create(LootContextParamSets.FISHING);
                LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(key);

                ObjectArrayList<ItemStack> items = table.getRandomItems(params);
                Random rand1 = new Random();
                ItemStack itemStack = items.get(rand1.nextInt(items.size()));

                ItemEntity itemEntity = new ItemEntity(level, newGlobalPos.pos().getX() + 0.5, newGlobalPos.pos().getY() + 0.5, newGlobalPos.pos().getZ() + 0.5, itemStack);
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
            }
        }
        //Animal Spawn
        if (totemBlockEntity.totem_favour >= 6) {
            ServerLevel serverLevel = (ServerLevel) level;
            for (int i = 0; i < Config.ANIMAL_REWARDS.getAsInt(); i++) {
                EntityType<?> entityType = Util.getRandom(ANIMALS, level.random);
                entityType.spawn(serverLevel, newGlobalPos.pos(), MobSpawnType.EVENT);
            }
        }
        if (totemBlockEntity.totem_favour >= 12) {
            ServerLevel serverLevel = (ServerLevel) level;
            for (int i = 0; i < Config.ANIMAL_REWARDS.getAsInt(); i++) {
                EntityType<?> entityType = Util.getRandom(ANIMALS, level.random);
                entityType.spawn(serverLevel, newGlobalPos.pos(), MobSpawnType.EVENT);
            }
        }
        //Special mob drops
        if (totemBlockEntity.totem_favour >= 8) {
            for (int i = 0; i < totemBlockEntity.players.size(); i++) {
                ItemStack itemStack = new ItemStack(Util.getRandom(SPECIAL_REWARDS, level.random));
                ItemEntity itemEntity = new ItemEntity(level, newGlobalPos.pos().getX() + 0.5, newGlobalPos.pos().getY() + 0.5, newGlobalPos.pos().getZ() + 0.5, itemStack);
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
            }
        }
        totemBlockEntity.settles = List.copyOf(updateGlobalPos);
        totemBlockEntity.players.clear();
    }

    public static void dropTravelReward(Level level, Player player, GlobalPos globalPos, GlobalPos totemPos) {
        if (player.getServer() == null) return;
        ServerLevel serverLevel = player.getServer().getLevel(globalPos.dimension());
        if (serverLevel == null) return;
        Holder<Biome> biome = serverLevel.getBiome(globalPos.pos());
        Holder<Structure> structure = findStructure(serverLevel, globalPos.pos());
        List<ResourceKey<LootTable>> keys = new ArrayList<>();

        //Spawn Chest
        if (biome.is(Tags.Biomes.IS_FOREST) || biome.is(Tags.Biomes.IS_TAIGA) || biome.is(Tags.Biomes.IS_BIRCH_FOREST) || biome.is(Tags.Biomes.IS_FLOWER_FOREST)
                || biome.is(Tags.Biomes.IS_OLD_GROWTH) || biome.is(Tags.Biomes.IS_FOREST)) keys.add(BuiltInLootTables.SPAWN_BONUS_CHEST);

        //END_CITY_TREASURE
        if (biome.is(Tags.Biomes.IS_END) || biome.is(Tags.Biomes.IS_OUTER_END_ISLAND)) keys.add(BuiltInLootTables.END_CITY_TREASURE);
        //SIMPLE_DUNGEON
        if (biome.is(Tags.Biomes.IS_UNDERGROUND) || biome.is(Tags.Biomes.IS_CAVE)) {
            keys.add(BuiltInLootTables.SIMPLE_DUNGEON);
            keys.add(BuiltInLootTables.ANCIENT_CITY);
            keys.add(BuiltInLootTables.ABANDONED_MINESHAFT);
            keys.add(BuiltInLootTables.TRIAL_CHAMBERS_CORRIDOR_POT);
            keys.add(BuiltInLootTables.PANDA_SNEEZE);
            keys.add(BuiltInLootTables.STRONGHOLD_LIBRARY);
            keys.add(BuiltInLootTables.STRONGHOLD_CORRIDOR);
            keys.add(BuiltInLootTables.STRONGHOLD_CROSSING);
        }
        //Village House Loot
        if (biome.is(Tags.Biomes.IS_DESERT)) keys.add(BuiltInLootTables.VILLAGE_DESERT_HOUSE);
        if (biome.is(Tags.Biomes.IS_PLAINS)) keys.add(BuiltInLootTables.VILLAGE_PLAINS_HOUSE);
        if (biome.is(Tags.Biomes.IS_SNOWY)) keys.add(BuiltInLootTables.VILLAGE_SNOWY_HOUSE);
        if (biome.is(Tags.Biomes.IS_TAIGA)) keys.add(BuiltInLootTables.VILLAGE_TAIGA_HOUSE);
        if (biome.is(Tags.Biomes.IS_SAVANNA)) keys.add(BuiltInLootTables.VILLAGE_SAVANNA_HOUSE);
        //Nether Bridge
        if (biome.is(Tags.Biomes.IS_NETHER)) {
            keys.add(BuiltInLootTables.NETHER_BRIDGE);
            keys.add(BuiltInLootTables.BASTION_HOGLIN_STABLE);
            keys.add(BuiltInLootTables.BASTION_OTHER);
            keys.add(BuiltInLootTables.BASTION_BRIDGE);
            keys.add(BuiltInLootTables.BASTION_TREASURE);
            keys.add(BuiltInLootTables.RUINED_PORTAL);
            keys.add(BuiltInLootTables.RUINED_PORTAL);
            keys.add(BuiltInLootTables.PIGLIN_BARTERING);
            keys.add(BuiltInLootTables.PIGLIN_BARTERING);
            keys.add(BuiltInLootTables.RUINED_PORTAL);
            keys.add(BuiltInLootTables.RUINED_PORTAL);
            keys.add(BuiltInLootTables.PIGLIN_BARTERING);
            keys.add(BuiltInLootTables.PIGLIN_BARTERING);
        }
        //Pyramid
        if (biome.is(Tags.Biomes.IS_DESERT)) {
            keys.add(BuiltInLootTables.DESERT_PYRAMID);
            keys.add(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY);
            keys.add(BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY);
        }
        //Jungle Temple
        if (biome.is(Tags.Biomes.IS_JUNGLE) || biome.is(Tags.Biomes.IS_JUNGLE_TREE)) {
            keys.add(BuiltInLootTables.JUNGLE_TEMPLE);
            keys.add(BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER);
        }
        //Pillager
        if (biome.is(Tags.Biomes.IS_MOUNTAIN) || biome.is(Tags.Biomes.IS_MOUNTAIN_PEAK) || biome.is(Tags.Biomes.IS_MOUNTAIN_SLOPE)) keys.add(BuiltInLootTables.PILLAGER_OUTPOST);
        //IGLOO
        if (biome.is(Tags.Biomes.IS_SNOWY) || biome.is(Tags.Biomes.IS_SNOWY_PLAINS)) keys.add(BuiltInLootTables.IGLOO_CHEST);
        //Woodland Mansion
        if (biome.is(BiomeTags.HAS_WOODLAND_MANSION)) keys.add(BuiltInLootTables.WOODLAND_MANSION);
        //Watery
        if (biome.is(Tags.Biomes.IS_BEACH) || biome.is(Tags.Biomes.IS_STONY_SHORES)
                || biome.is(Tags.Biomes.IS_RIVER)
                || biome.is(Tags.Biomes.IS_OCEAN) || biome.is(Tags.Biomes.IS_SHALLOW_OCEAN) || biome.is(Tags.Biomes.IS_DEEP_OCEAN)
                || biome.is(Tags.Biomes.IS_AQUATIC) || biome.is(Tags.Biomes.IS_AQUATIC_ICY)
                || biome.is(Tags.Biomes.IS_SWAMP) || biome.is(Tags.Biomes.IS_WET)) {
            keys.add(BuiltInLootTables.UNDERWATER_RUIN_BIG);
            keys.add(BuiltInLootTables.UNDERWATER_RUIN_SMALL);
            keys.add(BuiltInLootTables.BURIED_TREASURE);
            keys.add(BuiltInLootTables.SHIPWRECK_SUPPLY);
            keys.add(BuiltInLootTables.SHIPWRECK_TREASURE);
            keys.add(BuiltInLootTables.SHIPWRECK_MAP);
            keys.add(BuiltInLootTables.FISHING);
            keys.add(BuiltInLootTables.OCEAN_RUIN_WARM_ARCHAEOLOGY);
            keys.add(BuiltInLootTables.OCEAN_RUIN_COLD_ARCHAEOLOGY);
        }
        //Structure Logic
        if (structure != null) {
            //Village
            if (structure.is(StructureTags.VILLAGE)) {
                keys.add(BuiltInLootTables.VILLAGE_TEMPLE);
                keys.add(BuiltInLootTables.VILLAGE_ARMORER);
                keys.add(BuiltInLootTables.VILLAGE_BUTCHER);
                keys.add(BuiltInLootTables.VILLAGE_CARTOGRAPHER);
                keys.add(BuiltInLootTables.VILLAGE_FISHER);
                keys.add(BuiltInLootTables.VILLAGE_FLETCHER);
                keys.add(BuiltInLootTables.VILLAGE_MASON);
                keys.add(BuiltInLootTables.VILLAGE_SHEPHERD);
                keys.add(BuiltInLootTables.VILLAGE_TANNERY);
                keys.add(BuiltInLootTables.VILLAGE_TOOLSMITH);
                keys.add(BuiltInLootTables.VILLAGE_WEAPONSMITH);
                keys.add(BuiltInLootTables.CAT_MORNING_GIFT);
                keys.add(BuiltInLootTables.ARMORER_GIFT);
                keys.add(BuiltInLootTables.BUTCHER_GIFT);
                keys.add(BuiltInLootTables.CLERIC_GIFT);
                keys.add(BuiltInLootTables.FARMER_GIFT);
                keys.add(BuiltInLootTables.CARTOGRAPHER_GIFT);
                keys.add(BuiltInLootTables.FISHERMAN_GIFT);
                keys.add(BuiltInLootTables.FLETCHER_GIFT);
                keys.add(BuiltInLootTables.LEATHERWORKER_GIFT);
                keys.add(BuiltInLootTables.LIBRARIAN_GIFT);
                keys.add(BuiltInLootTables.MASON_GIFT);
                keys.add(BuiltInLootTables.SHEPHERD_GIFT);
                keys.add(BuiltInLootTables.TOOLSMITH_GIFT);
                keys.add(BuiltInLootTables.WEAPONSMITH_GIFT);
            }
            //Mineshaft
            if (structure.is(StructureTags.MINESHAFT)) keys.add(BuiltInLootTables.ABANDONED_MINESHAFT);
            //Fortress
            if (structure.is(BuiltinStructures.FORTRESS)) {
                keys.add(BuiltInLootTables.NETHER_BRIDGE);
                keys.add(BuiltInLootTables.NETHER_BRIDGE);
            }
            //Stronghold
            if (structure.is(BuiltinStructures.STRONGHOLD)) {
                keys.add(BuiltInLootTables.STRONGHOLD_LIBRARY);
                keys.add(BuiltInLootTables.STRONGHOLD_CORRIDOR);
                keys.add(BuiltInLootTables.STRONGHOLD_CROSSING);
            }
            //Pillager Outpost
            if (structure.is(BuiltinStructures.PILLAGER_OUTPOST)) {
                keys.add(BuiltInLootTables.PILLAGER_OUTPOST);
            }
            //Bastion
            if (structure.is(BuiltinStructures.BASTION_REMNANT)) {
                keys.add(BuiltInLootTables.BASTION_TREASURE);
                keys.add(BuiltInLootTables.BASTION_TREASURE);
                keys.add(BuiltInLootTables.BASTION_BRIDGE);
                keys.add(BuiltInLootTables.BASTION_BRIDGE);
                keys.add(BuiltInLootTables.BASTION_OTHER);
                keys.add(BuiltInLootTables.BASTION_OTHER);
                keys.add(BuiltInLootTables.BASTION_HOGLIN_STABLE);
                keys.add(BuiltInLootTables.BASTION_HOGLIN_STABLE);
            }
            //Ancient City
            if (structure.is(BuiltinStructures.ANCIENT_CITY)) {
                keys.add(BuiltInLootTables.ANCIENT_CITY);
                keys.add(BuiltInLootTables.ANCIENT_CITY_ICE_BOX);
            }
            //Trial Chamber
            if (structure.is(BuiltinStructures.TRIAL_CHAMBERS)) {
                keys.add(BuiltInLootTables.TRIAL_CHAMBERS_CORRIDOR_POT);
                keys.add(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_COMMON);
            }
            //Trails
            if (structure.is(BuiltinStructures.TRAIL_RUINS)) {
                keys.add(BuiltInLootTables.SNIFFER_DIGGING);
                keys.add(BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_RARE);
                keys.add(BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_COMMON);
            }
        }
        keys.add(LootTables.SETTLE_REWARD);


        //Fishing Table
        Random rand = new Random();
        ResourceKey<LootTable> key = keys.get(rand.nextInt(keys.size()));

        LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(key);

        LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.FISHING);

        ObjectArrayList<ItemStack> items = table.getRandomItems(params);
        Random rand1 = new Random();
        ItemStack itemStack = items.get(rand1.nextInt(items.size()));

        ItemEntity itemEntity = new ItemEntity(level, totemPos.pos().getX() + 0.5, totemPos.pos().getY() + 0.5, totemPos.pos().getZ() + 0.5, itemStack);
        itemEntity.setDefaultPickUpDelay();
        level.addFreshEntity(itemEntity);
    }

    private static Holder<Structure> findStructure(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) return null;
        StructureManager manager = level.structureManager();
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);

        for (Structure structure : manager.getAllStructuresAt(pos).keySet()) {
            StructureStart start = manager.getStructureAt(pos, structure);
            if (start.isValid()) {
                return registry.wrapAsHolder(structure);
            }
        }
        return null;
    }

    private static void tickBoost(ServerLevel level, BlockPos center, int radius, float chance) {
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {

            if (pos.equals(center)) continue;
            if (level.random.nextFloat() > chance) continue;

            BlockState state = level.getBlockState(pos);
            if (!state.isRandomlyTicking()) continue;
            if (state.getBlock() instanceof TotemBlock) continue;

            state.randomTick(level, pos, level.random);
        }
    }
}
