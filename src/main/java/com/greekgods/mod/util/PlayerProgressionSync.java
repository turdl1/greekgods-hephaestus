package com.greekgods.mod.util;

import com.greekgods.mod.progression.BlessingRewardSystem;
import com.greekgods.mod.progression.HephaestusPlayerData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.PersistentState.Type;

public final class PlayerProgressionSync {
   private static final String STATE_ID = "greekgods_hephaestus_progression";
   private static final Map<UUID, HephaestusPlayerData> CACHE = new HashMap<>();

   private PlayerProgressionSync() {
   }

   public static void registerServerEvents() {
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)var0 -> CACHE.clear());
      ServerEntityEvents.ENTITY_LOAD.register((Load)(var0, var1) -> {
         if (var0 instanceof ServerPlayerEntity var2) {
            HephaestusPlayerData var3 = get(var2);
            if (var3.hasHephaestusVow && var3.vowMaxHeartsGranted) {
               BlessingRewardSystem.grantMaxHearts(var2, 2);
            }

            if (var3.nectar > 0) {
               BlessingRewardSystem.grantNectar(var2, var3.nectar);
            }
         }
      });
   }

   public static HephaestusPlayerData get(ServerPlayerEntity var0) {
      return CACHE.computeIfAbsent(var0.getUuid(), var1 -> load(var0.getServer(), var1));
   }

   public static void markDirty(ServerPlayerEntity var0) {
      save(var0.getServer());
   }

   private static HephaestusPlayerData load(MinecraftServer var0, UUID var1) {
      PlayerProgressionSync.ProgressionState var2 = getState(var0);
      NbtCompound var3 = var2.playerData.get(var1);
      return var3 != null ? HephaestusPlayerData.readNbt(var3) : new HephaestusPlayerData();
   }

   private static void save(MinecraftServer var0) {
      PlayerProgressionSync.ProgressionState var1 = getState(var0);

      for (Entry var3 : CACHE.entrySet()) {
         var1.playerData.put((UUID)var3.getKey(), ((HephaestusPlayerData)var3.getValue()).writeNbt());
      }

      var1.markDirty();
   }

   private static PlayerProgressionSync.ProgressionState getState(MinecraftServer var0) {
      PersistentStateManager var1 = var0.getOverworld().getPersistentStateManager();
      return var1.getOrCreate(PlayerProgressionSync.ProgressionState.TYPE, "greekgods_hephaestus_progression");
   }

   public static class ProgressionState extends PersistentState {
      public final Map<UUID, NbtCompound> playerData = new HashMap<>();
      public static final Type<PlayerProgressionSync.ProgressionState> TYPE = new Type<>(PlayerProgressionSync.ProgressionState::new, (var0, var1) -> {
         PlayerProgressionSync.ProgressionState var2 = new PlayerProgressionSync.ProgressionState();

         for (String var4 : var0.getKeys()) {
            var2.playerData.put(UUID.fromString(var4), var0.getCompound(var4));
         }

         return var2;
      }, null);

      @Override
      public NbtCompound writeNbt(NbtCompound nbt, WrapperLookup registries) {
         for (Entry var4 : this.playerData.entrySet()) {
            nbt.put(((UUID)var4.getKey()).toString(), (NbtElement)var4.getValue());
         }

         return nbt;
      }
   }
}
