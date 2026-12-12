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

public class TotemBlockEntity extends BlockEntity {
    public List<GlobalPos> settles = new ArrayList<>();
    public final List<UUID> players = new ArrayList<>();
    public int totem_wrath = 0;
    public int max_totem_wrath = 0;
    public double totem_favour = 0;
    public double totem_taint_overworld = 0;
    public double totem_taint_nether = 0;
    public double totem_taint_end = 0;
    public double totem_taint_other = 0;
    public boolean totem_upgrade_diamond = false;
    public boolean totem_upgrade_netherite = false;
    public boolean totem_upgrade_elytra = false;
    private static final int INTERVAL = 100;
    private static final int BASE_RADIUS = 8;

    public TotemBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.TOTEM_BE.get(), pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TotemBlockEntity be) {
        //Do every Tick
        if (!level.isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) level;
            be.tickNightSkip(serverLevel);
        }
        double effectiveTotem_wrath = (double) be.totem_wrath / be.players.size();
        double totem_taint;
        if (level.dimension() == Level.OVERWORLD) totem_taint = be.totem_taint_overworld * 30;
        else if (level.dimension() == Level.NETHER) totem_taint = be.totem_taint_nether * 30;
        else if (level.dimension() == Level.END) totem_taint = be.totem_taint_end * 30;
        else totem_taint = be.totem_taint_other * 30;

        effectiveTotem_wrath = effectiveTotem_wrath + totem_taint;

        double radius = BASE_RADIUS;
        //No Sprinting
        if (effectiveTotem_wrath >= 120) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                if (player.isSprinting()) {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2, 0, true, false));
                    player.displayClientMessage(Component.literal("§cThe spirits prevented your sprint"), true);
                }
            }
        }
        // Stagger by position so multiple blocks don't all fire on the same tick
        if (Math.floorMod(level.getGameTime() + pos.hashCode(), INTERVAL) != 0) return;
        if (be.players.isEmpty()) return;
        //Wrath >= 60 == Nothing (free-pass)
        //Vex Spawn (2x)
        if (effectiveTotem_wrath >= 240) {
            ServerLevel serverLevel = (ServerLevel) level;
            Random random = new Random();
            if (random.nextFloat()<=0.05) {
                EntityType.VEX.spawn(serverLevel,pos,MobSpawnType.EVENT);
                EntityType.VEX.spawn(serverLevel,pos,MobSpawnType.EVENT);
            }
        }
        //Day skip
        if (effectiveTotem_wrath >= 300) {
            if (!level.isClientSide()) {
                ServerLevel serverLevel = (ServerLevel) level;
                be.startNightSkip(serverLevel);
            }
        }
        //Wither Aura
        if (effectiveTotem_wrath >= 360) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                player.addEffect(new MobEffectInstance(MobEffects.WITHER, 310, 1, true, true));
            }
        }
        //No Positive Aura
        if (effectiveTotem_wrath >= 180) {
            radius = radius *2;
        }

        //Favour Effects
        if (be.totem_favour >= 10) radius = radius*2;
        if (be.totem_favour >= 3) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                if (player.getData(ModDataAttatchments.PLAYER_WRATH) >= 20) continue;
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 310, 0, true, true));
            }
        }
        //Growing Aura on totem_favour >= 5 (see random ticking)
        if (be.totem_favour >= 7) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                if (player.getData(ModDataAttatchments.PLAYER_WRATH) >= 20) continue;
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 310, 0, true, true));
            }
        }
        if (be.totem_favour >= 9) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                if (player.getData(ModDataAttatchments.PLAYER_WRATH) >= 20) continue;
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 310, 0, true, true));
            }
        }
        if (be.totem_favour >= 11) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                if (player.getData(ModDataAttatchments.PLAYER_WRATH) >= 20) continue;
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 310, 0, true, true));
            }
        }
        if (be.totem_favour >= 13) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                if (player.getData(ModDataAttatchments.PLAYER_WRATH) >= 20) continue;
                player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 310, 1, true, true));
            }
        }
        if (be.totem_upgrade_diamond) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                if (player.getData(ModDataAttatchments.PLAYER_WRATH) >= 20) continue;
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 310, 1, true, true));
            }
        }
        if (be.totem_upgrade_netherite) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                if (player.getData(ModDataAttatchments.PLAYER_WRATH) >= 20) continue;
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 310, 0, true, true));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("totem_wrath", totem_wrath);
        tag.putInt("max_totem_wrath", max_totem_wrath);
        tag.putDouble("totem_favour", totem_favour);
        tag.putDouble("totem_taint_overworld", totem_taint_overworld);
        tag.putDouble("totem_taint_nether", totem_taint_nether);
        tag.putDouble("totem_taint_end", totem_taint_end);
        tag.putDouble("totem_taint_other", totem_taint_other);
        tag.putBoolean("totem_upgrade_diamond", totem_upgrade_diamond);
        tag.putBoolean("totem_upgrade_netherite", totem_upgrade_netherite);
        tag.putBoolean("totem_upgrade_netherite", totem_upgrade_elytra);
        GlobalPos.CODEC.listOf()
                .encodeStart(NbtOps.INSTANCE, this.settles)
                .ifSuccess(nbt -> tag.put("settles", nbt));
        UUIDUtil.CODEC.listOf()
                .encodeStart(NbtOps.INSTANCE, this.players)
                .ifSuccess(nbt -> tag.put("players", nbt))
                .ifError(err -> NomadsTotem.LOGGER.error("Failed to save players: {}", err.message()));

    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        totem_wrath = tag.getInt("totem_wrath");
        max_totem_wrath = tag.getInt("max_totem_wrath");
        totem_favour = tag.getDouble("totem_favour");
        totem_taint_overworld = tag.getDouble("totem_taint_overworld");
        totem_taint_nether = tag.getDouble("totem_taint_nether");
        totem_taint_end = tag.getDouble("totem_taint_end");
        totem_taint_other = tag.getDouble("totem_taint_other");
        totem_upgrade_diamond = tag.getBoolean("totem_upgrade_diamond");
        totem_upgrade_netherite = tag.getBoolean("totem_upgrade_netherite");
        totem_upgrade_elytra = tag.getBoolean("totem_upgrade_elytra");
        GlobalPos.CODEC.listOf()
                .parse(NbtOps.INSTANCE, tag.get("settles"))
                .ifSuccess(list -> this.settles = new ArrayList<>(list));
        players.clear();
        UUIDUtil.CODEC.listOf()
                .parse(NbtOps.INSTANCE, tag.get("players"))
                .ifSuccess(players::addAll)
                .ifError(err -> NomadsTotem.LOGGER.error("Failed to load players: {}", err.message()));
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
        this.totem_wrath = input.getOrDefault(ModDataComponents.TOTEM_WRATH.get(), 0);
        this.max_totem_wrath = input.getOrDefault(ModDataComponents.MAX_TOTEM_WRATH.get(), 0);
        this.totem_favour = input.getOrDefault(ModDataComponents.TOTEM_FAVOUR.get(), 0).doubleValue();
        this.totem_taint_overworld = input.getOrDefault(ModDataComponents.TOTEM_TAINT_OVERWORLD.get(), 0).doubleValue();
        this.totem_taint_nether = input.getOrDefault(ModDataComponents.TOTEM_TAINT_NETHER.get(), 0).doubleValue();
        this.totem_taint_end = input.getOrDefault(ModDataComponents.TOTEM_TAINT_END.get(), 0).doubleValue();
        this.totem_taint_other = input.getOrDefault(ModDataComponents.TOTEM_TAINT_OTHER.get(), 0).doubleValue();
        this.totem_upgrade_diamond = input.getOrDefault(ModDataComponents.TOTEM_UPGRADE_DIAMOND.get(),false);
        this.totem_upgrade_netherite = input.getOrDefault(ModDataComponents.TOTEM_UPGRADE_NETHERITE.get(),false);
        this.totem_upgrade_elytra = input.getOrDefault(ModDataComponents.TOTEM_UPGRADE_ELYTRA.get(),false);
        this.settles = input.getOrDefault(ModDataComponents.SETTLES.get(), settles);
        List<UUID> stored = input.getOrDefault(ModDataComponents.PLAYERS.get(), players);
        this.players.clear();
        this.players.addAll(stored);
    }

    //Data from blockstate to itemstack
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.TOTEM_WRATH.get(), this.totem_wrath);
        components.set(ModDataComponents.MAX_TOTEM_WRATH.get(), this.max_totem_wrath);
        components.set(ModDataComponents.TOTEM_FAVOUR.get(), this.totem_favour);
        components.set(ModDataComponents.TOTEM_TAINT_OVERWORLD.get(), this.totem_taint_overworld);
        components.set(ModDataComponents.TOTEM_TAINT_NETHER.get(), this.totem_taint_nether);
        components.set(ModDataComponents.TOTEM_TAINT_END.get(), this.totem_taint_end);
        components.set(ModDataComponents.TOTEM_TAINT_OTHER.get(), this.totem_taint_other);
        components.set(ModDataComponents.TOTEM_UPGRADE_DIAMOND.get(), this.totem_upgrade_diamond);
        components.set(ModDataComponents.TOTEM_UPGRADE_NETHERITE.get(), this.totem_upgrade_netherite);
        components.set(ModDataComponents.TOTEM_UPGRADE_ELYTRA.get(), this.totem_upgrade_elytra);
        components.set(ModDataComponents.SETTLES.get(), this.settles);
        components.set(ModDataComponents.PLAYERS.get(), List.copyOf(this.players));
    }

    private long skipTarget = -1L;
    private static final long SKIP_STEP = 100L;

    public void startNightSkip(ServerLevel level) {
        if (skipTarget >= 0) return;
        if (level.dimensionType().hasFixedTime()) return;

        long dayTime = level.getDayTime();
        long timeOfDay = dayTime % 24000L;
        if (timeOfDay < 13000L) {
            skipTarget = dayTime - timeOfDay + 13000L;
        }
    }
    private void tickNightSkip(ServerLevel level) {
        if (skipTarget < 0) return;

        long dayTime = level.getDayTime();
        if (dayTime >= skipTarget) {
            skipTarget = -1L;
            return;
        }

        long next = Math.min(dayTime + SKIP_STEP, skipTarget);
        level.setDayTime(next);

        //Update Time for Players
        level.getServer().getPlayerList().broadcastAll(
                new ClientboundSetTimePacket(
                        level.getGameTime(),
                        next,
                        level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)),
                level.dimension());
    }

}
