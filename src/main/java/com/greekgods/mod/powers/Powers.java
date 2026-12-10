package com.greekgods.mod.powers;

import com.greekgods.mod.god.God;
import com.greekgods.mod.progression.GodPlayerData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every named god power: the flag that unlocks it, whether it is used with a button/key, its cooldown and the
 * one-line description shown in the altar, the inventory and the Monster Book.
 */
public final class Powers {
   public static final long DAY = 24000L;
   public static final Map<String, Power> ALL = new LinkedHashMap<>();

   public record Power(String id, God god, int level, String name, String flag, boolean active, boolean vow, long cooldownTicks, String description) {
      public boolean hasCooldown() {
         return this.cooldownTicks > 0L;
      }
   }

   // ---- Hephaestus
   public static final Power FIRE_TRANSFER = add("fire_transfer", God.HEPHAESTUS, 6, "Fire Transfer", "power:fire_transfer", false, false, 0,
      "While you are on fire, your next melee hit moves the flames to the target for extra fire damage.");
   public static final Power FORGEHEART = add("forgeheart", God.HEPHAESTUS, 8, "Forgeheart", "power:forgeheart", true, true, DAY,
      "A flame burst burns nearby hostile mobs. For 15 s you have Fire Resistance and Strength, and your hits ignite.");
   public static final Power WRATH_OF_THE_FORGE = add("wrath_of_the_forge", God.HEPHAESTUS, 10, "Wrath of the Forge", "power:wrath_of_the_forge", false, false, 0,
      "When a single hit takes more than 8 hearts, you erupt in flame and deal the same damage back.");
   // ---- Athena
   public static final Power OWL_SIGHT = add("owl_sight", God.ATHENA, 6, "Owl's Sight", "athena:owl_sight", false, false, 0,
      "While sneaking, hostile mobs within 16 blocks glow.");
   public static final Power AEGIS_STANCE = add("aegis_stance", God.ATHENA, 8, "Aegis Stance", "athena:vow_power", true, true, DAY,
      "For 10 s: Resistance II, projectiles bounce off you, and hostile mobs within 16 blocks glow and are weakened.");
   public static final Power WISDOM_OF_WAR = add("wisdom_of_war", God.ATHENA, 10, "Wisdom of War", "athena:wisdom_of_war", false, false, 0,
      "Every 4th hit in a row on the same target is a critical hit, and you take 10% less damage.");
   // ---- Demeter
   public static final Power HARVEST_BLESSING = add("harvest_blessing", God.DEMETER, 6, "Harvest Blessing", "demeter:harvest_blessing", false, false, 0,
      "Harvesting grown crops sometimes grants an absorption heart.");
   public static final Power FROST_WAVE = add("frost_wave", God.DEMETER, 8, "Frost Wave", "demeter:frost_vow", true, true, DAY,
      "A wave of frost hurts and freezes hostile mobs within 10 blocks, puts out fires and freezes surface water.");
   public static final Power CYCLE_OF_SEASONS = add("cycle_of_seasons", God.DEMETER, 10, "Winter", "demeter:seasons", true, false, 6000,
      "While sworn to Demeter: bring Winter to the Overworld for 3 minutes. Snow falls instead of rain, and mobs that touch you or that you hit are chilled.");
   // ---- Hermes
   public static final Power DOUBLE_JUMP = add("double_jump", God.HERMES, 6, "Double Jump", "hermes:double_jump", false, false, 0,
      "Jump again in mid-air.");
   public static final Power WINDSTEP = add("windstep", God.HERMES, 8, "Windstep", "hermes:windstep", true, true, DAY,
      "For 30 s you run much faster and jump a little higher.");
   public static final Power WALL_RUN = add("wall_run", God.HERMES, 10, "Wall Run", "hermes:ascension", false, false, 0,
      "Sprint-jump along a wall to run on it; press jump to kick off (your double jump stays ready) or look away to drop off. Starting a wall run recharges your double jump and air dash. You also take far less fall damage, can dash in mid-air with the sprint key, "
         + "build speed from wall runs and quick jumps, and get a burst of speed when you change direction.");
   // ---- Zeus
   public static final Power STATIC_CHARGE = add("static_charge", God.ZEUS, 6, "Static Charge", "zeus:static_charge", false, false, 0,
      "Hits can charge an enemy. Striking a charged enemy releases a burst that hurts nearby hostile mobs and can charge them too.");
   public static final Power CHAIN_LIGHTNING = add("chain_lightning", God.ZEUS, 8, "Chain Lightning", "zeus:chain_lightning", false, true, 0,
      "Your attacks send lightning from the target to every hostile mob within 4 blocks.");
   public static final Power WRATH_OF_OLYMPUS = add("wrath_of_olympus", God.ZEUS, 10, "Wrath of Olympus", "zeus:wrath", true, false, 6000,
      "Call down lightning where you are looking. It leaps between nearby hostile mobs.");
   // ---- Dionysus
   public static final Power ALCHEMICAL_AFFINITY = add("alchemical_affinity", God.DIONYSUS, 6, "Alchemical Affinity", "dionysus:affinity", false, false, 0,
      "Dionysus watches over your brewing.");
   public static final Power INTOXICATION = add("intoxication", God.DIONYSUS, 8, "Intoxication", "dionysus:intoxication", true, true, DAY,
      "For 20 s you gain Strength and Resistance, and hostile mobs around you are struck by random ailments.");
   public static final Power DIVINE_REVELRY = add("divine_revelry", God.DIONYSUS, 10, "Divine Revelry", "dionysus:revelry", false, false, 0,
      "The first potion you drink each day is twice as strong (beneficial effects only).");
   // ---- Poseidon
   public static final Power OCEANS_BLESSING = add("oceans_blessing", God.POSEIDON, 6, "Ocean's Blessing", "poseidon:blessing", false, false, 0,
      "Breathe longer underwater, swim faster and fish with more luck.");
   public static final Power TIDAL_SURGE = add("tidal_surge", God.POSEIDON, 8, "Tidal Surge", "poseidon:tidal_surge", true, true, DAY,
      "Send a wave forward that damages and pushes back hostile mobs and puts out fire. In water it carries you forward too.");
   public static final Power DEEP_DOMAIN = add("deep_domain", God.POSEIDON, 10, "Deep Domain", "poseidon:deep_domain", false, false, 0,
      "Underwater, or more than 100 blocks from your spawn point, you move faster and have an extra golden heart that regenerates. Entering water grants a blue heart.");
   // ---- Hades
   public static final Power SOUL_HARVEST = add("soul_harvest", God.HADES, 6, "Soul Harvest", "hades:soul_harvest", false, false, 0,
      "Killed hostile mobs sometimes release souls that heal you. Stronger mobs release more.");
   public static final Power DEATHS_BARGAIN = add("deaths_bargain", God.HADES, 8, "Death's Bargain", "hades:deaths_bargain", false, true, 2 * DAY,
      "When you would die, you survive with half health instead. Recharges after two days.");
   public static final Power SHADOW_STEP = add("shadow_step", God.HADES, 10, "Shadow Step", "hades:shadow_step", true, false, 1800,
      "Become an invisible, fast shadow for 8 s. Mobs lose track of you. Attacking ends it.");

   private Powers() {
   }

   private static Power add(String id, God god, int level, String name, String flag, boolean active, boolean vow, long cooldown, String description) {
      Power power = new Power(id, god, level, name, flag, active, vow, cooldown, description);
      ALL.put(id, power);
      return power;
   }

   public static Power byId(String id) {
      return ALL.get(id);
   }

   /** True when the player has unlocked the power and (for vow powers) is sworn to its god. */
   public static boolean has(GodPlayerData data, Power power) {
      return data.hasFlag(power.flag()) && (!power.vow() || data.activeVow == power.god());
   }

   /** Same check against a flag set (client side). */
   public static boolean has(java.util.Set<String> flags, God activeVow, Power power) {
      return flags.contains(power.flag()) && (!power.vow() || activeVow == power.god());
   }

   public static List<Power> forGod(God god) {
      List<Power> list = new ArrayList<>();
      for (Power power : ALL.values()) {
         if (power.god() == god) {
            list.add(power);
         }
      }

      return list;
   }

   public static Power vowPower(God god) {
      for (Power power : ALL.values()) {
         if (power.god() == god && power.vow()) {
            return power;
         }
      }

      return null;
   }

   /** "2h 3m", "4m 10s", "12s". */
   public static String formatTicks(long ticks) {
      long seconds = Math.max(0L, (ticks + 19L) / 20L);
      if (seconds >= 3600L) {
         return seconds / 3600L + "h " + seconds % 3600L / 60L + "m";
      }

      return seconds >= 60L ? seconds / 60L + "m " + seconds % 60L + "s" : seconds + "s";
   }
}
