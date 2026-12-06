package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/** Registry of every god's ten altar levels. */
public final class GodProgression {
   public static final int VOW_LEVEL = 8;
   public static final int MAX_LEVEL = 10;
   private static final Map<God, List<BlessingEntry>> LEVELS = new EnumMap<>(God.class);

   private GodProgression() {
   }

   public static void init() {
      LEVELS.clear();
      HephaestusProgression.register();
      AthenaProgression.register();
      DemeterProgression.register();
      HermesProgression.register();
      ZeusProgression.register();
      DionysusProgression.register();
      PoseidonProgression.register();
      HadesProgression.register();
      for (God god : God.values()) {
         if (levels(god).size() != MAX_LEVEL) {
            throw new IllegalStateException(god.displayName + " has " + levels(god).size() + " altar levels; expected " + MAX_LEVEL);
         }
      }
   }

   static void add(BlessingEntry entry) {
      LEVELS.computeIfAbsent(entry.god, g -> new ArrayList<>()).add(entry);
   }

   public static List<BlessingEntry> levels(God god) {
      return LEVELS.getOrDefault(god, List.of());
   }

   public static BlessingEntry byLevel(God god, int level) {
      for (BlessingEntry entry : levels(god)) {
         if (entry.level == level) {
            return entry;
         }
      }

      return null;
   }

   /** Null when the level may be offered; otherwise the reason it may not. */
   public static String blockedReason(GodPlayerData data, BlessingEntry entry) {
      int current = data.getLevel(entry.god);
      if (entry.level > current + 1) {
         return "Complete level " + (current + 1) + " first.";
      }

      if (entry.level > VOW_LEVEL && !data.hasVow(entry.god)) {
         return "Take " + entry.god.displayName + "'s Vow (Vows button) to continue past level " + VOW_LEVEL + ".";
      }

      return null;
   }

   static void giveItems(ServerPlayerEntity player, Item item, int count) {
      while (count > 0) {
         int size = Math.min(count, item.getMaxCount());
         ItemStack stack = new ItemStack(item, size);
         if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
         }

         count -= size;
      }
   }

   /** True the first time this level has ever been completed (survives vow-switch resets). */
   static boolean firstEver(GodPlayerData data, God god, int level) {
      return !data.everCompleted.contains(god.id + ":" + level);
   }
}
