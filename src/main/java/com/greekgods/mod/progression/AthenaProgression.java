package com.greekgods.mod.progression;

import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.god.God;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.item.Items;

public final class AthenaProgression {
   private static final God G = God.ATHENA;

   private AthenaProgression() {
   }

   private static String tierLine(int level) {
      return AthenaEnchanting.capLine(level);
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
            .describeReward(tierLine(1))
            .describePower(
               "Every enchantment is available from the start. Your Athena level caps enchantment ranks (rank N needs level N) and how many enchantments one item can hold, in creative too. The Anvil has no 'Too Expensive' limit, but each enchantment already on an item makes adding more cost more."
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
            .describeReward(tierLine(2))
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
            .describeReward(tierLine(3))
            .repeatGift(Items.ARROW, 16, "Arrows").build()
      );
      GodProgression.add(
         BlessingEntry.builder(G, 4, "the_aegis", "The Aegis")
            .require(ModItems.STEEL_INGOT, 24)
            .require(Items.LAPIS_LAZULI, 32)
            .require(Items.EMERALD, 32)
            .require(ModItems.MONSTER_ESSENCE, 16)
            .xp(160)
            .repeatXp(30)
            .flags("athena:aegis_recipe")
            .describeReward("Unlocks crafting the Aegis shield")
            .describeReward(tierLine(4))
            .describePower(
               "Aegis: craft 6 Steel Ingots, 1 Shield and 1 Refined Diamond. Triple shield durability and less damage taken while blocking."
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
            .flags("athena:spear_recipe")
            .describeReward("Unlocks crafting the Spear of Athena")
            .describeReward(tierLine(5))
            .describePower(
               "Spear of Athena: craft 2 Steel Ingots, 1 Refined Diamond and 2 Sticks. 9 damage, +1 block reach, and it can be thrown (it takes trident enchantments)."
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
            .flags("athena:owl_sight")
            .describeReward("Owl's Sight (passive)")
            .describeReward(tierLine(6))
            .describePower("Owl's Sight (passive): " + com.greekgods.mod.powers.Powers.OWL_SIGHT.description())
            .repeatGift(Items.EXPERIENCE_BOTTLE, 4, "Bottles o' Enchanting").build()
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
            .describeReward(tierLine(7))
            .describeReward("Anvil enchanting costs are halved")
            .repeatGift(Items.LAPIS_LAZULI, 16, "Lapis Lazuli").repeatGift(Items.BOOK, 2, "Books").build()
      );
      GodProgression.add(BlessingEntry.builder(G, 8, "athena_vow", "Athena's Vow")
         .require(ModItems.STEEL_INGOT, 32).require(ModItems.REFINED_DIAMOND, 16).require(Items.LAPIS_LAZULI, 64).require(Items.EMERALD, 64).require(ModItems.MONSTER_ESSENCE, 24).require(ModItems.ICHOR, 4)
         .standardXp().power(com.greekgods.mod.powers.Powers.AEGIS_STANCE)
            .describePower("An Aegis held while sworn also slows attackers it blocks.")
         .build());
      GodProgression.add(
         BlessingEntry.builder(G, 9, "athena_divine_equipment", "Divine Equipment")
            .requireMatching(Items.ENCHANTED_BOOK, 2, "Enchanted Book with a rank III+ enchantment", AthenaProgression::highRankBook)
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
            .describePower(
               "Smithing Table: Ichor Forging Template + steel armor piece / Spear of Athena / Aegis + Divine Shard of Athena. Each piece cuts projectile damage by 5%. Full set: whoever hits you is Exposed (glows, is weakened, and takes 30% more damage from you for 5 s). Last Stand: below 40% health you gain Resistance II, Strength and 4 absorption hearts for 8 s and throw back nearby monsters (45 s cooldown)."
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
            .nectar()
            .describeReward("Wisdom of War power")
            .describeReward("Large XP reward")
            .describePower(
               "Wisdom of War (passive): " + com.greekgods.mod.powers.Powers.WISDOM_OF_WAR.description()
            )
            .build()
      );
   }

   static boolean highRankBook(net.minecraft.item.ItemStack stack) {
      net.minecraft.component.type.ItemEnchantmentsComponent enchantments = stack.get(net.minecraft.component.DataComponentTypes.STORED_ENCHANTMENTS);
      if (enchantments == null) {
         return false;
      }

      for (var entry : enchantments.getEnchantmentEntries()) {
         if (entry.getIntValue() >= 3) {
            return true;
         }
      }

      return false;
   }
}
