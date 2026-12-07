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
   /** Demeter's Winter lasts three minutes. */
   public static final long LENGTH = 3L * 60L * 20L;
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
         // Only Winter remains (1.2 worlds may still be in another season, or in a three-day Winter).
         if (state.season != NONE && (overworld.getTime() >= state.endsAt || state.season != WINTER || state.endsAt - overworld.getTime() > LENGTH)) {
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

         if (state.season == WINTER && server.getTicks() % 5 == 0) {
            winterTouch(server);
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

   /** Demeter's Winter (Level 10): brings winter to the Overworld for a few minutes. */
   public static boolean cycle(ServerPlayerEntity player) {
      if (player.getWorld().getRegistryKey() != net.minecraft.world.World.OVERWORLD) {
         ActivePowers.fail(player, "Winter only comes to the Overworld.");
         return false;
      }

      MinecraftServer server = player.getServer();
      State state = state(server);
      state.season = WINTER;
      state.endsAt = server.getOverworld().getTime() + LENGTH;
      state.markDirty();
      ServerWorld world = player.getServerWorld();
      world.spawnParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getBodyY(0.6), player.getZ(), 60, 1.5, 0.8, 1.5, 0.02);
      world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 1.0F, 0.8F);
      server.getPlayerManager().broadcast(Text.literal(NAMES[state.season] + " has come.").formatted(COLORS[state.season]), false);
      ACTIVE = state.season;
      lastSent = state.season;
      for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
         ModNetworking.sendSeason(other);
      }

      return true;
   }

   /** True while Winter is active and this player (sworn to Demeter, in the Overworld) chills what they touch. */
   public static boolean chills(ServerPlayerEntity player) {
      return ACTIVE == WINTER
         && player.getWorld().getRegistryKey() == net.minecraft.world.World.OVERWORLD
         && sworn(com.greekgods.mod.util.PlayerProgressionSync.get(player));
   }

   /** Winter is Demeter's vow-bound power: it needs the flag and the vow. */
   public static boolean sworn(com.greekgods.mod.progression.GodPlayerData data) {
      return Powers.has(data, Powers.CYCLE_OF_SEASONS) && data.activeVow == com.greekgods.mod.god.God.DEMETER;
   }

   /** Chills a mob: slowed and frosted over, without freeze damage. */
   public static void chill(ServerWorld world, LivingEntity target) {
      target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
      world.spawnParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getBodyY(0.6), target.getZ(), 8, 0.3, 0.4, 0.3, 0.0);
   }

   /** Winter: mobs touching a Demeter-sworn player are chilled. Mobs elsewhere are left alone. */
   private static void winterTouch(MinecraftServer server) {
      for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
         if (!chills(player)) {
            continue;
         }

         ServerWorld world = player.getServerWorld();
         for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(0.6),
            e -> e != player && e.isAlive() && !(e instanceof net.minecraft.entity.player.PlayerEntity) && !e.hasStatusEffect(StatusEffects.SLOWNESS))) {
            chill(world, target);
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
