package com.greekgods.mod.enchant;

import com.greekgods.mod.god.God;
import com.greekgods.mod.progression.GodPlayerData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/**
 * The enchantment set. Every enchantment is available; Athena levels raise the rank cap and how many enchantments an
 * item can hold. The tier only orders the list in the Monster Book. Descriptions intentionally avoid exact numbers (they appear in the Monster Book and tooltips).
 */
public final class AthenaEnchanting {
   public static final String MASTERY_FLAG = "athena:mastery";

   public record Info(RegistryKey<Enchantment> key, String name, int tier, String appliesTo, String description) {
   }

   public static final Map<RegistryKey<Enchantment>, Info> ALL = new LinkedHashMap<>();

   public static final RegistryKey<Enchantment> UNBREAKING = add("minecraft", "unbreaking", "Unbreaking", 1, "Anything with durability",
      "Equipment can no longer be destroyed: at zero durability it becomes Broken (unusable) until repaired. Each time it would lose durability it has a chance to regain it instead.");
   public static final RegistryKey<Enchantment> EFFICIENCY = add("minecraft", "efficiency", "Momentum", 1, "Tools",
      "Mines faster. Breaking a block sometimes starts a short burst of much faster mining (a chime plays). Bursts can't come back to back.");
   public static final RegistryKey<Enchantment> PROJECTILE_PROTECTION = add("minecraft", "projectile_protection", "Projectile Protection", 1, "Armor",
      "Reduces damage from projectiles. Only your highest level counts.");
   public static final RegistryKey<Enchantment> BLAST_PROTECTION = add("minecraft", "blast_protection", "Blast Protection", 1, "Armor",
      "Reduces damage and knockback taken from explosions.");
   public static final RegistryKey<Enchantment> FIRE_PROTECTION = add("minecraft", "fire_protection", "Fire Protection", 1, "Armor",
      "Reduces damage taken from fire and lava, and shortens how long you keep burning.");
   public static final RegistryKey<Enchantment> CRITICAL_CHANCE = add("greekgods", "critical_chance", "Critical Chance", 2, "Swords, axes, spears",
      "Each hit has a chance to be a critical hit for triple damage.");
   public static final RegistryKey<Enchantment> KNOCKBACK = add("minecraft", "knockback", "Wall Slam", 2, "Swords, axes, spears, bows",
      "Launches enemies, and ones that hit a wall take extra damage that ignores armor. The same enemy can only be slammed every few seconds.");
   public static final RegistryKey<Enchantment> SMITE = add("minecraft", "smite", "Smite", 2, "Swords, axes, spears",
      "Deals extra damage to undead and weakens their attacks for a few seconds.");
   public static final RegistryKey<Enchantment> SWEEPING_EDGE = add("minecraft", "sweeping_edge", "Sweeping Edge", 2, "Swords",
      "Sweeping attacks deal more damage, reach farther and hit more enemies.");
   public static final RegistryKey<Enchantment> BULWARK = add("greekgods", "bulwark", "Bulwark", 2, "Shields",
      "Reduces any damage that still gets through while you are actively blocking.");
   public static final RegistryKey<Enchantment> POWER = add("minecraft", "power", "Power / Perfect Shot", 3, "Bows",
      "A tick sounds the moment the bow is fully drawn: release right after it for a Perfect Shot with a large damage bonus. Holding longer (up to 3 s) gives a stronger normal shot. Bows only.");
   public static final RegistryKey<Enchantment> SPLIT_SHOT = add("greekgods", "split_shot", "Split Shot", 3, "Bows, crossbows",
      "Fires extra arrows in a spread for the cost of one: 3 arrows at rank I, 5 at rank II. Only the middle arrow can be picked up.");
   public static final RegistryKey<Enchantment> PIERCING = add("minecraft", "piercing", "Piercing", 3, "Crossbows",
      "Arrows pass through every enemy in their path and deal more damage to each one after the first.");
   public static final RegistryKey<Enchantment> QUICK_CHARGE = add("minecraft", "quick_charge", "Quick Charge", 3, "Crossbows",
      "");
   public static final RegistryKey<Enchantment> DEFLECTION = add("greekgods", "deflection", "Deflection", 3, "Shields",
      "Blocked projectiles have a chance to be reflected back at whoever fired them, keeping their damage.");
   public static final RegistryKey<Enchantment> AFTERBURN = add("greekgods", "afterburn", "Afterburn", 4, "Swords, axes, spears, bows, crossbows",
      "Melee hits and arrows set enemies on fire and build heat. Keep hitting the same enemy for a burst of fire damage. Replaces Fire Aspect and Flame.");
   public static final RegistryKey<Enchantment> AMPHIBIOUS = add("greekgods", "amphibious", "Amphibious", 4, "Helmets",
      "Combines Respiration and Aqua Affinity: breathe longer, swim faster and mine underwater at close to land speed.");
   public static final RegistryKey<Enchantment> SWIFT_SNEAK = add("minecraft", "swift_sneak", "Swift Sneak", 4, "Leggings",
      "");
   public static final RegistryKey<Enchantment> LOYALTY = add("minecraft", "loyalty", "Loyalty", 5, "Tridents, spears",
      "The trident returns after being thrown, and its next throw deals bonus damage.");
   public static final RegistryKey<Enchantment> RIPTIDE = add("minecraft", "riptide", "Riptide", 5, "Tridents, spears, boots",
      "Trident: launches you through water or rain. Boots: double jump while it is raining on you (press jump in mid-air).");
   public static final RegistryKey<Enchantment> CHANNELING = add("minecraft", "channeling", "Channeling", 5, "Tridents, spears",
      "");
   public static final RegistryKey<Enchantment> ANGLER = add("greekgods", "angler", "Angler", 6, "Fishing rods",
      "Every catch has a chance to give another catch, which can chain. Replaces Lure.");
   public static final RegistryKey<Enchantment> LUCK_OF_THE_SEA = add("minecraft", "luck_of_the_sea", "Luck of the Sea", 6, "Fishing rods",
      "More treasure, and a chance for bonus treasure such as stacks of Diamonds and Emeralds.");
   public static final RegistryKey<Enchantment> PLUNDER = add("greekgods", "plunder", "Plunder", 6, "Weapons and tools",
      "Combines Looting and Fortune: more useful drops from mobs and from blocks such as ores and crops.");
   public static final RegistryKey<Enchantment> SILK_TOUCH = add("minecraft", "silk_touch", "Silk Touch", 6, "Tools",
      "");

   /** Vanilla enchantments that no longer exist in 1.1 (inert, unobtainable). */
   public static final List<String> REMOVED = List.of(
      "protection", "feather_falling", "respiration", "aqua_affinity", "thorns", "depth_strider", "frost_walker", "binding_curse", "soul_speed",
      "sharpness", "bane_of_arthropods", "fire_aspect", "looting", "fortune", "punch", "flame", "infinity", "lure", "multishot", "impaling",
      "mending", "vanishing_curse", "density", "breach", "wind_burst"
   );

   private AthenaEnchanting() {
   }

   private static RegistryKey<Enchantment> add(String ns, String path, String name, int tier, String appliesTo, String description) {
      RegistryKey<Enchantment> key = RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(ns, path));
      ALL.put(key, new Info(key, name, tier, appliesTo, description));
      return key;
   }

   /** Highest enchantment rank allowed at an Athena level: rank N needs level N. */
   public static int rankCap(int athenaLevel) {
      return Math.max(1, athenaLevel);
   }

   /** How many enchantments one item may hold at an Athena level (no limit with Mastery). */
   public static int countCap(int athenaLevel) {
      if (athenaLevel >= 7) {
         return Integer.MAX_VALUE;
      }

      return athenaLevel >= 6 ? 5 : athenaLevel >= 4 ? 4 : athenaLevel >= 2 ? 3 : 2;
   }

   public static String capLine(int athenaLevel) {
      int count = countCap(athenaLevel);
      return "Enchantment ranks up to " + roman(rankCap(athenaLevel)) + "; items hold " + (count == Integer.MAX_VALUE ? "any number of" : "up to " + count) + " enchantments";
   }

   public static String roman(int value) {
      return switch (value) {
         case 1 -> "I";
         case 2 -> "II";
         case 3 -> "III";
         case 4 -> "IV";
         case 5 -> "V";
         default -> Integer.toString(value);
      };
   }

   public static String namesForTier(int tier) {
      return ALL.values().stream().filter(info -> info.tier == tier).map(Info::name).collect(Collectors.joining(", "));
   }

   public static List<Info> forTier(int tier) {
      List<Info> list = new ArrayList<>();
      for (Info info : ALL.values()) {
         if (info.tier == tier) {
            list.add(info);
         }
      }

      return list;
   }

   public static Info info(RegistryEntry<Enchantment> entry) {
      return entry.getKey().map(ALL::get).orElse(null);
   }

   /** Every enchantment of the 1.1 set is available; removed vanilla ones are not. */
   public static boolean isUnlocked(GodPlayerData data, RegistryEntry<Enchantment> entry) {
      return info(entry) != null;
   }

   public static int maxRank(GodPlayerData data) {
      return rankCap(athenaLevel(data));
   }

   public static int maxCount(GodPlayerData data) {
      return countCap(athenaLevel(data));
   }

   public static boolean allowed(GodPlayerData data, RegistryEntry<Enchantment> entry, int level) {
      return isUnlocked(data, entry) && level <= maxRank(data);
   }

   public static int athenaLevel(GodPlayerData data) {
      return data.getLevel(God.ATHENA);
   }
}
