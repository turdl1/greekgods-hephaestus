package com.greekgods.mod.powers;

import com.greekgods.mod.network.ModNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.PersistentState;

/**
 * Demeter's Cycle of Seasons. The season belongs to the whole world: casting the power moves it on to the next one,
 * which then lasts three days. {@link #ACTIVE} is read by the biome mixins on both sides (the client sets it from the
 * season packet).
 */
public final class Seasons {
   public static final int NONE = -1;
   public static final int SPRING = 0;
   public static final int SUMMER = 1;
   public static final int AUTUMN = 2;
   public static final int WINTER = 3;
   public static final String[] NAMES = {"Spring", "Summer", "Autumn", "Winter"};
   public static final Formatting[] COLORS = {Formatting.GREEN, Formatting.YELLOW, Formatting.GOLD, Formatting.AQUA};
   public static final long LENGTH = 3L * Powers.DAY;
   private static final String STATE_ID = "greekgods_seasons";
   /** The season the biome mixins should use on this side. */
   public static volatile int ACTIVE = NONE;
   private static int lastSent = Integer.MIN_VALUE;

   private Seasons() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         State state = state(server);
         ServerWorld overworld = server.getOverworld();
         if (state.season != NONE && overworld.getTime() >= state.endsAt) {
            state.season = NONE;
            state.markDirty();
         }

         ACTIVE = state.season;
         if (state.season != lastSent) {
            lastSent = state.season;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
               ModNetworking.sendSeason(player);
            }
         }

         if (state.season == WINTER && server.getTicks() % 40 == 0) {
            winterBite(server);
         }
      });
      ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ModNetworking.sendSeason(handler.getPlayer()));
      ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
         ACTIVE = NONE;
         lastSent = Integer.MIN_VALUE;
      });
   }

   public static int current(MinecraftServer server) {
      return server == null ? NONE : state(server).season;
   }

   public static int ticksLeft(MinecraftServer server) {
      State state = state(server);
      return state.season == NONE ? 0 : (int)Math.max(0L, state.endsAt - server.getOverworld().getTime());
   }

   public static boolean is(ServerWorld world, int season) {
      return current(world.getServer()) == season;
   }

   /** Cycle of Seasons: moves the world on to the next season. */
   public static boolean cycle(ServerPlayerEntity player) {
      MinecraftServer server = player.getServer();
      State state = state(server);
      state.season = state.season == NONE ? SPRING : (state.season + 1) % 4;
      state.endsAt = server.getOverworld().getTime() + LENGTH;
      state.markDirty();
      ServerWorld world = player.getServerWorld();
      world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getBodyY(0.6), player.getZ(), 30, 1.5, 0.8, 1.5, 0.0);
      world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 1.0F, 0.8F);
      server.getPlayerManager().broadcast(Text.literal(NAMES[state.season] + " has come.").formatted(COLORS[state.season]), false);
      ACTIVE = state.season;
      lastSent = state.season;
      for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
         ModNetworking.sendSeason(other);
      }

      return true;
   }

   /** Winter: hostiles near players who wield the seasons take frost damage and are slowed. */
   private static void winterBite(MinecraftServer server) {
      for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
         if (!Powers.has(com.greekgods.mod.util.PlayerProgressionSync.get(player), Powers.CYCLE_OF_SEASONS)) {
            continue;
         }

         ServerWorld world = player.getServerWorld();
         for (LivingEntity target : ActivePowers.hostilesAround(player, 12.0)) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0), player);
            target.setFrozenTicks(Math.max(target.getFrozenTicks(), target.getMinFreezeDamageTicks()));
            target.damage(world, world.getDamageSources().freeze(), 1.0F);
            world.spawnParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getBodyY(0.6), target.getZ(), 4, 0.3, 0.4, 0.3, 0.0);
         }
      }
   }

   private static State state(MinecraftServer server) {
      return server.getOverworld().getPersistentStateManager().getOrCreate(State.TYPE, STATE_ID);
   }

   public static class State extends PersistentState {
      public static final Type<State> TYPE = new Type<>(State::new, (nbt, registries) -> {
         State state = new State();
         state.season = nbt.contains("season") ? nbt.getInt("season") : NONE;
         state.endsAt = nbt.getLong("endsAt");
         return state;
      }, null);
      int season = NONE;
      long endsAt;

      @Override
      public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
         nbt.putInt("season", this.season);
         nbt.putLong("endsAt", this.endsAt);
         return nbt;
      }
   }
}
