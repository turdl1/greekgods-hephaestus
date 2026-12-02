package com.greekgods.mod.progression;

import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.god.God;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.item.Items;

public final class AthenaProgression {
   private static final God G = God.ATHENA;

   private AthenaProgression() {
   }

   private static String tierLine(int tier) {
      return "Unlocks enchantments: " + AthenaEnchanting.namesForTier(tier);
   }

   static void register() {
      GodProgression.add(
         BlessingEntry.builder(G, 1, "owls_insight", "Owl's Insight")
            .require(Items.LAPIS_LAZULI, 16)
            .require(Items.BOOK, 8)
            .require(Items.EMERALD, 8)
            .require(ModItems.MONSTER_ESSENCE, 4)
            .xp(50)
            .repeatXp(15)
            .flags(AthenaEnchanting.tierFlag(1))
            .describeReward("The Enchanting Table and Anvil work with Athena's enchantments for you")
            .describeReward(tierLine(1))
            .describePower(
               "Athena replaces vanilla enchanting. The Enchanting Table only offers enchantments you have unlocked, and the Anvil has no 'Too Expensive' limit or prior-work penalty. There is no limit to how many enchantments an item can hold."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 2, "tactics", "Tactics")
            .require(Items.SHIELD, 1)
            .require(Items.LAPIS_LAZULI, 32)
            .require(Items.IRON_INGOT, 16)
            .require(Items.EMERALD, 16)
            .require(ModItems.MONSTER_ESSENCE, 8)
            .xp(90)
            .repeatXp(20)
            .flags(AthenaEnchanting.tierFlag(2))
            .describeReward(tierLine(2))
            .describeReward("Grants XP")
            .describePower("Melee and shield enchantments: crits, wall slams, undead slaying, wider sweeps and stronger blocking.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 3, "marksmanship", "Marksmanship")
            .require(Items.BOW, 1)
            .require(Items.CROSSBOW, 1)
            .require(Items.ARROW, 64)
            .require(Items.LAPIS_LAZULI, 32)
            .require(ModItems.BRONZE_INGOT, 16)
            .require(Items.EMERALD, 24)
            .require(ModItems.MONSTER_ESSENCE, 12)
            .xp(140)
            .repeatXp(25)
            .flags(AthenaEnchanting.tierFlag(3))
            .describeReward(tierLine(3))
            .describeReward("Grants XP")
            .describePower("Ranged enchantments. Power bows reward releasing exactly at the 1.5 second mark (a tick sound plays) with a Perfect Shot.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 4, "the_aegis", "The Aegis")
            .require(ModItems.STEEL_INGOT, 24)
            .require(Items.LAPIS_LAZULI, 32)
            .require(Items.EMERALD, 32)
            .require(ModItems.MONSTER_ESSENCE, 16)
            .xp(160)
            .repeatXp(30)
            .flags(AthenaEnchanting.tierFlag(4), "athena:aegis_recipe")
            .describeReward("Unlocks crafting the Aegis shield")
            .describeReward(tierLine(4))
            .describePower(
               "Aegis: craft 6 Steel Ingots, 1 Shield and 1 Refined Diamond. Triple shield durability and 15% built-in Bulwark (extra damage reduction while blocking)."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 5, "spear_of_athena", "Spear of Athena")
            .require(ModItems.STEEL_INGOT, 16)
            .require(ModItems.REFINED_DIAMOND, 8)
            .require(Items.TRIDENT, 1)
            .require(Items.EMERALD, 40)
            .require(ModItems.MONSTER_ESSENCE, 16)
            .xp(200)
            .repeatXp(35)
            .flags(AthenaEnchanting.tierFlag(5), "athena:spear_recipe")
            .describeReward("Unlocks crafting the Spear of Athena")
            .describeReward(tierLine(5))
            .describePower(
               "Spear of Athena: craft 2 Steel Ingots, 1 Refined Diamond and 2 Sticks. 9 damage, +1 block reach, and it can be thrown like a trident (it takes trident enchantments)."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 6, "owls_sight", "Owl's Sight")
            .require(Items.LAPIS_LAZULI, 64)
            .require(Items.BOOK, 32)
            .require(Items.EMERALD, 48)
            .require(ModItems.MONSTER_ESSENCE, 20)
            .xp(260)
            .repeatXp(40)
            .flags(AthenaEnchanting.tierFlag(6), "athena:owl_sight")
            .describeReward("Owl's Sight power (permanent)")
            .describeReward(tierLine(6))
            .describePower("Owl's Sight (passive): while you sneak, hostile mobs within 16 blocks glow so you can see them through walls.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 7, "mastery", "Mastery")
            .require(Items.DIAMOND, 16)
            .require(ModItems.STEEL_INGOT, 32)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .xp(320)
            .repeatXp(45)
            .flags(AthenaEnchanting.MASTERY_FLAG)
            .describeReward("Enchantment ranks IV and V become available")
            .describeReward("Anvil enchanting costs are halved")
            .describePower("Without Mastery, the Enchanting Table and Anvil cap every enchantment at rank III.")
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 8, "athena_vow", "Athena's Vow")
            .require(ModItems.STEEL_INGOT, 32)
            .require(ModItems.REFINED_DIAMOND, 16)
            .require(Items.LAPIS_LAZULI, 64)
            .require(Items.EMERALD, 64)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .require(ModItems.ICHOR, 4)
            .xp(420)
            .repeatXp(50)
            .flags("athena:vow_power")
            .describeReward("Makes Athena's Vow available (take it with the Vows button)")
            .describeReward("While sworn: +2 max hearts and the Aegis Stance power")
            .describePower(
               "Aegis Stance (Vow Power, 120 s cooldown): for 10 s you have Resistance II, projectiles that hit you are reflected, and hostile mobs within 16 blocks glow and are weakened. An Aegis held by a sworn player also slows attackers it blocks."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 9, "athena_divine_equipment", "Divine Equipment")
            .require(ModItems.METAL_GEAR.get(com.greekgods.mod.equipment.MaterialSystem.Material.STEEL).get("helmet"), 1)
            .require(ModItems.METAL_GEAR.get(com.greekgods.mod.equipment.MaterialSystem.Material.STEEL).get("chestplate"), 1)
            .require(ModItems.METAL_GEAR.get(com.greekgods.mod.equipment.MaterialSystem.Material.STEEL).get("leggings"), 1)
            .require(ModItems.METAL_GEAR.get(com.greekgods.mod.equipment.MaterialSystem.Material.STEEL).get("boots"), 1)
            .require(Items.DIAMOND, 16)
            .require(Items.EMERALD, 80)
            .require(ModItems.MONSTER_ESSENCE, 24)
            .require(ModItems.ICHOR, 4)
            .xp(520)
            .repeatXp(60)
            .flags("divine_shard_athena:unlocked")
            .onFirstComplete((player, data) -> GodProgression.giveItems(player, ModItems.DIVINE_SHARD_ATHENA, GodProgression.firstEver(data, G, 9) ? 6 : 1))
            .onRepeat((player, data) -> GodProgression.giveItems(player, ModItems.DIVINE_SHARD_ATHENA, 1))
            .describeReward("6 Divine Shards of Athena (4 armor, Divine Spear, Divine Aegis); repeats give 1 more")
            .describeReward("Grants XP")
            .describePower(
               "Smithing Table: Ichor Forging Template + steel armor piece / Spear of Athena / Aegis + Divine Shard of Athena. Each Athena Divine armor piece cuts projectile damage by 5%. Full set (Last Stand): below 40% health you gain Resistance II and 4 absorption hearts for 8 s (60 s cooldown)."
            )
            .build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 10, "athena_final_ascension", "Final Ascension")
            .require(ModItems.REFINED_DIAMOND, 32)
            .require(ModItems.STEEL_INGOT, 32)
            .require(Items.LAPIS_LAZULI, 64)
            .require(Items.EMERALD, 128)
            .require(ModItems.MONSTER_ESSENCE, 40)
            .require(ModItems.ICHOR, 8)
            .xp(1000)
            .repeatXp(100)
            .flags("athena:wisdom_of_war")
            .onFirstComplete((player, data) -> {
               if (GodProgression.firstEver(data, G, 10)) {
                  GodProgression.giveItems(player, ModItems.NECTAR, 1);
               }
            })
            .describeReward("Wisdom of War power")
            .describeReward("1 Nectar (first time only): drink it for +1 permanent heart")
            .describeReward("Large XP reward")
            .describePower(
               "Wisdom of War (passive): every 4th consecutive melee hit on the same target is a guaranteed 3x critical, and all damage you take is reduced by 10%."
            )
            .build()
      );
   }
}
