package com.greekgods.mod.util;

import com.greekgods.mod.network.ModNetworking;
import com.greekgods.mod.progression.BlessingRewardSystem;
import com.greekgods.mod.progression.GodPlayerData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

/** Stores every player's {@link GodPlayerData} in the overworld's saved data and keeps the client copy in sync. */
public final class PlayerProgressionSync {
   /** Unchanged from 0.2.0 so existing worlds keep their progress (the data itself is migrated on read). */
   private static final String STATE_ID = "greekgods_hephaestus_progression";
   private static final Map<UUID, GodPlayerData> CACHE = new HashMap<>();

   private PlayerProgressionSync() {
   }

   public static void registerServerEvents() {
      ServerLifecycleEvents.SERVER_STOPPED.register(server -> CACHE.clear());
      ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
         ServerPlayerEntity player = handler.getPlayer();
         GodPlayerData data = get(player);
         BlessingRewardSystem.syncHealthModifiers(player, data);
         ModNetworking.sync(player, data);
      });
      ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
         GodPlayerData data = get(newPlayer);
         BlessingRewardSystem.syncHealthModifiers(newPlayer, data);
         newPlayer.setHealth(newPlayer.getMaxHealth());
         ModNetworking.sync(newPlayer, data);
      });
   }

   public static GodPlayerData get(ServerPlayerEntity player) {
      return CACHE.computeIfAbsent(player.getUuid(), uuid -> load(player.getServer(), uuid));
   }

   /** Saves and re-sends the player's data to their client. */
   public static void markDirty(ServerPlayerEntity player) {
      save(player.getServer());
      ModNetworking.sync(player, get(player));
   }

   private static GodPlayerData load(MinecraftServer server, UUID uuid) {
      NbtCompound nbt = getState(server).playerData.get(uuid);
      return nbt != null ? GodPlayerData.readNbt(nbt) : new GodPlayerData();
   }

   private static void save(MinecraftServer server) {
      ProgressionState state = getState(server);
      for (Map.Entry<UUID, GodPlayerData> entry : CACHE.entrySet()) {
         state.playerData.put(entry.getKey(), entry.getValue().writeNbt());
      }

      state.markDirty();
   }

   private static ProgressionState getState(MinecraftServer server) {
      PersistentStateManager manager = server.getOverworld().getPersistentStateManager();
      return manager.getOrCreate(ProgressionState.TYPE, STATE_ID);
   }

   public static class ProgressionState extends PersistentState {
      public final Map<UUID, NbtCompound> playerData = new HashMap<>();
      public static final Type<ProgressionState> TYPE = new Type<>(ProgressionState::new, (nbt, registries) -> {
         ProgressionState state = new ProgressionState();
         for (String key : nbt.getKeys()) {
            state.playerData.put(UUID.fromString(key), nbt.getCompound(key));
         }

         return state;
      }, null);

      @Override
      public NbtCompound writeNbt(NbtCompound nbt, WrapperLookup registries) {
         for (Map.Entry<UUID, NbtCompound> entry : this.playerData.entrySet()) {
            nbt.put(entry.getKey().toString(), entry.getValue());
         }

         return nbt;
      }
   }
}
