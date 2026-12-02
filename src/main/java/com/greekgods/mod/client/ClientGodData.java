package com.greekgods.mod.client;

import com.greekgods.mod.god.God;
import com.greekgods.mod.network.ModNetworking;
import java.util.HashSet;
import java.util.Set;

/** The local player's god data as last sent by the server. Cooldowns count down locally between syncs. */
public final class ClientGodData {
   private static final int[] LEVELS = new int[God.values().length];
   private static final Set<String> FLAGS = new HashSet<>();
   private static God activeVow;
   private static long clientTicks;
   private static long vowReadyAt;
   private static long frostReadyAt;
   private static long vowChangeAt;

   private ClientGodData() {
   }

   public static void apply(ModNetworking.GodSyncPayload payload) {
      for (int i = 0; i < LEVELS.length && i < payload.levels().length; i++) {
         LEVELS[i] = payload.levels()[i];
      }

      activeVow = payload.activeVow() < 0 ? null : God.byOrdinal(payload.activeVow());
      FLAGS.clear();
      FLAGS.addAll(payload.flags());
      vowReadyAt = clientTicks + payload.vowCooldown();
      frostReadyAt = clientTicks + payload.frostCooldown();
      vowChangeAt = clientTicks + payload.vowChangeIn();
   }

   public static void reset() {
      java.util.Arrays.fill(LEVELS, 0);
      FLAGS.clear();
      activeVow = null;
      vowReadyAt = frostReadyAt = vowChangeAt = clientTicks;
   }

   public static void tick() {
      clientTicks++;
   }

   public static int level(God god) {
      return LEVELS[god.ordinal()];
   }

   public static God activeVow() {
      return activeVow;
   }

   public static boolean hasFlag(String flag) {
      return FLAGS.contains(flag);
   }

   public static int vowCooldownSeconds() {
      return (int)Math.max(0L, (vowReadyAt - clientTicks + 19L) / 20L);
   }

   public static int frostCooldownSeconds() {
      return (int)Math.max(0L, (frostReadyAt - clientTicks + 19L) / 20L);
   }

   public static int vowChangeSeconds() {
      return (int)Math.max(0L, (vowChangeAt - clientTicks + 19L) / 20L);
   }
}
