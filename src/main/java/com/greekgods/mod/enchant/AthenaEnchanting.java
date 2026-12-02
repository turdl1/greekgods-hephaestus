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
 * The 1.1 enchantment set. Each enchantment is unlocked by an Athena level ("tier"); ranks IV-V additionally need
 * Athena Level 7 (Mastery). Descriptions intentionally avoid exact numbers (they appear in the Monster Book and tooltips).
 */
public final class AthenaEnchanting {
   public static final String MASTERY_FLAG = "athena:mastery";
   public static final int MAX_RANK_WITHOUT_MASTERY = 3;

   public record Info(RegistryKey<Enchantment> key, String name, int tier, String appliesTo, String description) {
   }

   public static final Map<RegistryKey<Enchantment>, Info> ALL = new LinkedHashMap<>();

   public static final RegistryKey<Enchantment> UNBREAKING = add("minecraft", "unbreaking", "Unbreaking", 1, "Anything with durability",
      "Equipment can no longer be destroyed: at zero durability it becomes Broken (unusable) until repaired, and repairs cost no XP. Each time it would lose durability it has a chance to regain it instead.");
   public static final RegistryKey<Enchantment> EFFICIENCY = add("minecraft", "efficiency", "Efficiency / Momentum", 1, "Tools",
      "Mines faster. Breaking a block has a chance to trigger Momentum, a short burst of extra mining speed that refreshes but does not stack.");
   public static final RegistryKey<Enchantment> PROJECTILE_PROTECTION = add("minecraft", "projectile_protection", "Projectile Protection", 1, "Armor",
      "Reduces damage taken from arrows and other projectiles. The highest level you wear applies.");
   public static final RegistryKey<Enchantment> BLAST_PROTECTION = add("minecraft", "blast_protection", "Blast Protection", 1, "Armor",
      "Reduces damage and knockback taken from explosions.");
   public static final RegistryKey<Enchantment> FIRE_PROTECTION = add("minecraft", "fire_protection", "Fire Protection", 1, "Armor",
      "Reduces damage taken from fire and lava, and shortens how long you keep burning.");
   public static final RegistryKey<Enchantment> CRITICAL_CHANCE = add("greekgods", "critical_chance", "Critical Chance", 2, "Swords, axes, spears",
      "Each hit has a chance to become a critical hit dealing triple damage. Stacks with Steel's built-in critical chance. Adds no flat damage.");
   public static final RegistryKey<Enchantment> KNOCKBACK = add("minecraft", "knockback", "Knockback / Wall Slam", 2, "Swords, axes, spears, bows",
      "Launches enemies farther. If a launched enemy hits a solid wall, Wall Slam deals extra damage that ignores armor. Hitting the ground does not count.");
   public static final RegistryKey<Enchantment> SMITE = add("minecraft", "smite", "Smite", 2, "Swords, axes, spears",
      "Deals extra damage to undead and weakens their attacks for a few seconds.");
   public static final RegistryKey<Enchantment> SWEEPING_EDGE = add("minecraft", "sweeping_edge", "Sweeping Edge", 2, "Swords",
      "Sweeping attacks deal more damage, reach farther and can hit more enemies.");
   public static final RegistryKey<Enchantment> BULWARK = add("greekgods", "bulwark", "Bulwark", 2, "Shields",
      "Reduces any damage that still gets through while you are actively blocking.");
   public static final RegistryKey<Enchantment> POWER = add("minecraft", "power", "Power / Perfect Shot", 3, "Bows",
      "Increases arrow damage. A tick sounds at the 1.5 second draw mark: release right on it for a Perfect Shot with a large damage bonus. Holding longer (up to 3 s) gives a stronger normal shot instead.");
   public static final RegistryKey<Enchantment> SPLIT_SHOT = add("greekgods", "split_shot", "Split Shot", 3, "Bows, crossbows",
      "Fires several arrows in a slight spread while using only one arrow. Replaces Infinity.");
   public static final RegistryKey<Enchantment> PIERCING = add("minecraft", "piercing", "Piercing", 3, "Crossbows",
      "Arrows pass through every enemy in their path, dealing more damage to each enemy after the first. They stop at solid blocks.");
   public static final RegistryKey<Enchantment> QUICK_CHARGE = add("minecraft", "quick_charge", "Quick Charge", 3, "Crossbows",
      "Reloads the crossbow faster.");
   public static final RegistryKey<Enchantment> DEFLECTION = add("greekgods", "deflection", "Deflection", 3, "Shields",
      "Blocked projectiles have a chance to be reflected back at whoever fired them, keeping their damage.");
   public static final RegistryKey<Enchantment> AFTERBURN = add("greekgods", "afterburn", "Afterburn", 4, "Swords, axes, spears",
      "Hits set enemies on fire and build up heat. Keep hitting the same enemy to trigger a burst of fire damage; switching targets resets the heat. Fire-immune enemies are not affected.");
   public static final RegistryKey<Enchantment> AMPHIBIOUS = add("greekgods", "amphibious", "Amphibious", 4, "Helmets",
      "Combines Respiration and Aqua Affinity: breathe longer, swim faster and mine underwater at close to land speed.");
   public static final RegistryKey<Enchantment> SWIFT_SNEAK = add("minecraft", "swift_sneak", "Swift Sneak", 4, "Leggings",
      "Move faster while sneaking (unchanged from vanilla).");
   public static final RegistryKey<Enchantment> LOYALTY = add("minecraft", "loyalty", "Loyalty", 5, "Tridents, spears",
      "The trident returns after being thrown, and its next throw after returning deals bonus damage.");
   public static final RegistryKey<Enchantment> RIPTIDE = add("minecraft", "riptide", "Riptide", 5, "Tridents, spears, boots",
      "Trident: launches you through water or rain. Boots: double jump while it is raining on you (press jump in mid-air).");
   public static final RegistryKey<Enchantment> CHANNELING = add("minecraft", "channeling", "Channeling", 5, "Tridents, spears",
      "During thunderstorms a thrown trident calls lightning on the creature it hits (unchanged from vanilla).");
   public static final RegistryKey<Enchantment> ANGLER = add("greekgods", "angler", "Angler", 6, "Fishing rods",
      "Every catch has a chance to immediately produce another catch, which can chain again. Replaces Lure.");
   public static final RegistryKey<Enchantment> LUCK_OF_THE_SEA = add("minecraft", "luck_of_the_sea", "Luck of the Sea", 6, "Fishing rods",
      "Better treasure: a higher treasure chance and a chance for bonus treasure such as Diamonds and Emeralds in stacks. Junk is not improved and books stay single.");
   public static final RegistryKey<Enchantment> PLUNDER = add("greekgods", "plunder", "Plunder", 6, "Weapons and tools",
      "Combines Looting and Fortune: more useful drops from mobs and from blocks such as ores and crops.");
   public static final RegistryKey<Enchantment> SILK_TOUCH = add("minecraft", "silk_touch", "Silk Touch", 6, "Tools",
      "Mined blocks drop themselves (unchanged from vanilla).");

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

   public static String tierFlag(int tier) {
      return "athena:tier" + tier;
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

   public static boolean isUnlocked(GodPlayerData data, RegistryEntry<Enchantment> entry) {
      Info info = info(entry);
      return info != null && data.hasFlag(tierFlag(info.tier));
   }

   public static int maxRank(GodPlayerData data) {
      return data.hasFlag(MASTERY_FLAG) ? Integer.MAX_VALUE : MAX_RANK_WITHOUT_MASTERY;
   }

   public static boolean allowed(GodPlayerData data, RegistryEntry<Enchantment> entry, int level) {
      return isUnlocked(data, entry) && level <= maxRank(data);
   }

   public static int athenaLevel(GodPlayerData data) {
      return data.getLevel(God.ATHENA);
   }
}
