package com.greekgods.mod.client;

import com.greekgods.mod.god.God;
import com.greekgods.mod.network.ModNetworking;
import com.greekgods.mod.powers.Powers;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** The local player's god data as last sent by the server. Cooldowns count down locally between syncs. */
public final class ClientGodData {
   private static final int[] LEVELS = new int[God.values().length];
   private static final Set<String> FLAGS = new HashSet<>();
   private static final Map<String, Long> READY_AT = new HashMap<>();
   private static God activeVow;
   private static long clientTicks;
   private static long vowChangeAt;
   private static int blueHearts;
   private static int season = -1;
   private static long seasonEndsAt;

   private ClientGodData() {
   }

   public static void apply(ModNetworking.GodSyncPayload payload) {
      for (int i = 0; i < LEVELS.length && i < payload.levels().length; i++) {
         LEVELS[i] = payload.levels()[i];
      }

      activeVow = payload.activeVow() < 0 ? null : God.byOrdinal(payload.activeVow());
      FLAGS.clear();
      FLAGS.addAll(payload.flags());
      READY_AT.clear();
      payload.cooldowns().forEach((id, ticks) -> READY_AT.put(id, clientTicks + ticks));
      vowChangeAt = clientTicks + payload.vowChangeIn();
      blueHearts = payload.blueHearts();
      com.greekgods.mod.market.MarketClientFlags.setMarketSense(FLAGS.contains(com.greekgods.mod.progression.HermesProgression.MARKET_SENSE_FLAG));
   }

   public static void applySeason(ModNetworking.SeasonPayload payload) {
      season = payload.season();
      seasonEndsAt = clientTicks + payload.ticksLeft();
   }

   public static void reset() {
      java.util.Arrays.fill(LEVELS, 0);
      FLAGS.clear();
      READY_AT.clear();
      activeVow = null;
      vowChangeAt = clientTicks;
      blueHearts = 0;
      season = -1;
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

   public static boolean has(Powers.Power power) {
      return Powers.has(FLAGS, activeVow, power);
   }

   public static long cooldownTicks(String power) {
      return Math.max(0L, READY_AT.getOrDefault(power, 0L) - clientTicks);
   }

   public static int vowChangeSeconds() {
      return (int)Math.max(0L, (vowChangeAt - clientTicks + 19L) / 20L);
   }

   public static int blueHearts() {
      return blueHearts;
   }

   public static int season() {
      return season;
   }

   public static long seasonTicksLeft() {
      return Math.max(0L, seasonEndsAt - clientTicks);
   }
}
