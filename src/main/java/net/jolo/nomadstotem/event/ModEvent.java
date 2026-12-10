package net.jolo.nomadstotem.event;

import net.jolo.nomadstotem.NomadsTotem;
import net.jolo.nomadstotem.data.ModDataAttatchments;
import net.jolo.nomadstotem.util.MobTags;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

@EventBusSubscriber(modid = NomadsTotem.MOD_ID)
public class ModEvent {
    private static final int INTERVAL = 100;         // ticks between check (20 = once per second)
    private static final ResourceLocation BOOST_ID =
            ResourceLocation.fromNamespaceAndPath(NomadsTotem.MOD_ID, "aggro_boost");
    private static final double BOOST = 16.0;        // extra blocks of follow range
    private static final double SEARCH_RADIUS = 48;  // should be >= base range + BOOST
    private static final List<Holder<MobEffect>> EFFECTS = List.of(MobEffects.MOVEMENT_SLOWDOWN,
            MobEffects.WEAKNESS, MobEffects.POISON, MobEffects.UNLUCK, MobEffects.BAD_OMEN, MobEffects.BLINDNESS,
            MobEffects.DARKNESS, MobEffects.HUNGER, MobEffects.INFESTED, MobEffects.DIG_SLOWDOWN, MobEffects.OOZING,
            MobEffects.WIND_CHARGED);
    private static final double NEUTRAL_RADIUS = 24;
    private static final ResourceLocation HP_ID =
            ResourceLocation.fromNamespaceAndPath(NomadsTotem.MOD_ID, "hp_boost");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Staggering per player
        if ((player.tickCount + player.getId()) % INTERVAL != 0) return;
        if (player.gameMode.isCreative()) return;

        //Ran every INTERVAL ticks (1/24 default, 0.04167f) Add Wrath
        if (player.getRandom().nextDouble() < 0.5) {
            int wrath = player.getData(ModDataAttatchments.PLAYER_WRATH);
            wrath ++;
            player.setData(ModDataAttatchments.PLAYER_WRATH, wrath);
            player.awardRecipesByKey(List.of(ResourceLocation.fromNamespaceAndPath("nomadstotem", "totem_block")));
        }

        int player_wrath = player.getData(ModDataAttatchments.PLAYER_WRATH);
        //Wrath >= 20 -> No Aura effect (see aura apply code)
        //Wrath >= 40 -> Reduced mob drops (handled below)
        //Wrath >= 60 -> Increased agro range (handled below)

        //Random Effects (STILL EXPAND)
        if (player_wrath >= 80) {
            Holder<MobEffect> effect = EFFECTS.get(player.getRandom().nextInt(EFFECTS.size()));
            player.addEffect(new MobEffectInstance(effect, 200, 0));
        }
        //Max HP Nerf
        if (player_wrath >= 100) {
            AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp == null) return;
            double bonus = -4;

            AttributeModifier existing = maxHp.getModifier(HP_ID);
            if (existing == null || existing.amount() != bonus) {
                maxHp.addOrUpdateTransientModifier(new AttributeModifier(
                        HP_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        else {
            AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp == null) return;
            AttributeModifier existing = maxHp.getModifier(HP_ID);
            if (existing != null) maxHp.removeModifier(HP_ID);
        }
        //Wither
        if (player_wrath >= 120) {
            player.addEffect(new MobEffectInstance(MobEffects.WITHER, 310, 1, true, true));
            player.igniteForTicks(100);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.getData(ModDataAttatchments.PLAYER_WRATH) > 60 ) player.setData(ModDataAttatchments.PLAYER_WRATH, 60);
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (player.getData(ModDataAttatchments.PLAYER_WRATH) >= 40) {
            for (ItemEntity drop : event.getDrops()) {
                ItemStack stack = drop.getItem();
                stack.setCount(Math.max(1, stack.getCount() / 2));
            }
        }
    }

    @SubscribeEvent
    public static void onMobTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide) return;
        if ((mob.tickCount + mob.getId()) % 20 != 0) return;

        AttributeInstance range = mob.getAttribute(Attributes.FOLLOW_RANGE);
        if (range == null) return;

        boolean nearWrathfull = mob.level().getNearestPlayer(
                mob.getX(), mob.getY(), mob.getZ(), SEARCH_RADIUS,
                e -> e instanceof Player p
                        && !p.isSpectator() && !p.isCreative()
                        && p.getData(ModDataAttatchments.PLAYER_WRATH) >= 0
        ) != null;

        if (nearWrathfull) {
            if (!range.hasModifier(BOOST_ID)) {
                range.addTransientModifier(new AttributeModifier(
                        BOOST_ID, BOOST, AttributeModifier.Operation.ADD_VALUE));
            }
        } else if (range.hasModifier(BOOST_ID)) {
            range.removeModifier(BOOST_ID);
        }

        if (mob instanceof NeutralMob neutral
                && mob.getType().is(MobTags.AGGRO_NEUTRALS)
                && !(mob instanceof TamableAnimal pet && pet.isTame())
                && !(mob instanceof IronGolem golem && golem.isPlayerCreated())
                && mob.getTarget() == null) {

            Player victim = null;
            double bestSq = NEUTRAL_RADIUS * NEUTRAL_RADIUS;
            for (Player p : mob.level().players()) {
                if (p.isSpectator() || p.isCreative()) continue;
                if (p.getData(ModDataAttatchments.PLAYER_WRATH) < 0) continue;   // your check here
                double d = p.distanceToSqr(mob);
                if (d < bestSq && mob.hasLineOfSight(p) && mob.canAttack(p)) {
                    bestSq = d;
                    victim = p;
                }
            }

            if (victim != null) {
                mob.setTarget(victim);
                neutral.setPersistentAngerTarget(victim.getUUID());
                neutral.startPersistentAngerTimer();
            }
        }
    }
}
