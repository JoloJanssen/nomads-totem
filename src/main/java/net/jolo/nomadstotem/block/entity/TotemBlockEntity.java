package net.jolo.nomadstotem.block.entity;

import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.data.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TotemBlockEntity extends BlockEntity {
    public List<GlobalPos> settles = new ArrayList<>();
    public final List<UUID> players = new ArrayList<>();
    public int totem_wrath = 0;
    public int max_totem_wrath = 0;
    public double totem_favour = 0;
    public double totem_taint = 0;
    private static final int INTERVAL = 100;
    private static final int BASE_RADIUS = 8;

    public TotemBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.TOTEM_BE.get(), pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TotemBlockEntity be) {
        // Stagger by position so multiple blocks don't all fire on the same tick
        if (Math.floorMod(level.getGameTime() + pos.hashCode(), INTERVAL) != 0) return;
        double radius = BASE_RADIUS;
        if (be.totem_favour >= 10) radius = radius*2;
        if (be.totem_favour >= 3) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 310, 0, true, true));
            }
        }
        //Growing Aura on totem_favour >= 5 (see random ticking)
        if (be.totem_favour >= 7) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 310, 0, true, true));
            }
        }
        if (be.totem_favour >= 9) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 310, 0, true, true));
            }
        }
        if (be.totem_favour >= 11) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 310, 0, true, true));
            }
        }
        if (be.totem_favour >= 13) {
            AABB area = new AABB(pos).inflate(radius);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 310, 1, true, true));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("totem_wrath", totem_wrath);
        tag.putInt("max_totem_wrath", max_totem_wrath);
        tag.putDouble("totem_favour", totem_favour);
        tag.putDouble("totem_taint", totem_taint);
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
        totem_taint = tag.getDouble("totem_taint");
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
        this.totem_taint = input.getOrDefault(ModDataComponents.TOTEM_TAINT.get(), 0).doubleValue();
        this.settles = input.getOrDefault(ModDataComponents.SETTLES.get(), settles);
        List<UUID> stored = input.getOrDefault(ModDataComponents.PLAYERS.get(), players);
        if (stored != null) {
            this.players.clear();
            this.players.addAll(stored);
        }
    }

    //Data from blockstate to itemstack
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.TOTEM_WRATH.get(), this.totem_wrath);
        components.set(ModDataComponents.MAX_TOTEM_WRATH.get(), this.max_totem_wrath);
        components.set(ModDataComponents.TOTEM_FAVOUR.get(), this.totem_favour);
        components.set(ModDataComponents.TOTEM_TAINT.get(), this.totem_taint);
        components.set(ModDataComponents.SETTLES.get(), this.settles);
        components.set(ModDataComponents.PLAYERS.get(), List.copyOf(this.players));
    }
}
