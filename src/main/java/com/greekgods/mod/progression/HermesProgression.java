package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.registry.ModIdols;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.item.Items;

public final class HermesProgression {
   private static final God G = God.HERMES;
   public static final String SILVER_TONGUE_FLAG = "hermes:silver_tongue";
   public static final String MARKET_SENSE_FLAG = "hermes:market_sense";
   public static final String PATRON_FLAG = "hermes:patron";

   private HermesProgression() {
   }

   static void register() {
      GodProgression.add(BlessingEntry.builder(G, 1, "fleet_foot", "Fleet Foot")
         .require(Items.EMERALD, 16).require(Items.FEATHER, 16).require(Items.SUGAR, 16)
         .standardXp().passive("hermes:fleet_foot", "Fleet Foot", "you move 5% faster.").build());
      GodProgression.add(BlessingEntry.builder(G, 2, "silver_tongue", "Silver Tongue")
         .require(Items.EMERALD, 32).require(Items.PAPER, 16).require(Items.LEATHER, 8)
         .standardXp().passive(SILVER_TONGUE_FLAG, "Silver Tongue", "villager trades cost you less.").build());
      GodProgression.add(BlessingEntry.builder(G, 3, "light_step", "Light Step")
         .require(Items.EMERALD, 48).require(Items.RABBIT_HIDE, 16).require(Items.FEATHER, 16).require(Items.COMPASS, 1)
         .standardXp().passive("hermes:light_step", "Light Step", "you can fall 2 more blocks without taking damage.").repeatGift(Items.EMERALD, 8, "Emeralds").build());
      GodProgression.add(BlessingEntry.builder(G, 4, "market_sense", "Market Sense")
         .require(Items.EMERALD, 64).require(Items.GOLD_INGOT, 16).require(Items.BOOK, 8)
         .standardXp().passive(MARKET_SENSE_FLAG, "Market Sense", "villager markets pay you 25% more for what you sell.").build());
      GodProgression.add(BlessingEntry.builder(G, 5, "stride", "Sure Step")
         .require(Items.EMERALD, 80).require(Items.LEATHER, 32).require(Items.RABBIT_FOOT, 1)
         .standardXp().passive("hermes:stride", "Sure Step", "you move much faster while sneaking.").build());
      GodProgression.add(BlessingEntry.builder(G, 6, "double_jump", "Double Jump")
         .require(Items.EMERALD, 96).require(Items.FEATHER, 32).require(Items.PHANTOM_MEMBRANE, 4)
         .standardXp().power(Powers.DOUBLE_JUMP).repeatGift(Items.ENDER_PEARL, 2, "Ender Pearls").repeatGift(Items.FEATHER, 8, "Feathers").build());
      GodProgression.add(BlessingEntry.builder(G, 7, "patron_of_merchants", "Patron of Merchants")
         .requireAny("Any Idol", 1, ModIdols.all()).require(Items.EMERALD, 128).require(Items.ENDER_PEARL, 8)
         .standardXp().passive(PATRON_FLAG, "Patron of Merchants", "villagers gain twice the experience from trading with you.").repeatGift(Items.EMERALD, 24, "Emeralds").build());
      GodProgression.add(BlessingEntry.builder(G, 8, "hermes_vow", "Hermes' Vow")
         .require(Items.EMERALD, 128).require(Items.ENDER_PEARL, 16).require(Items.FEATHER, 32).require(ModItems.ICHOR, 4)
         .standardXp().power(Powers.WINDSTEP).build());
      GodProgression.add(BlessingEntry.builder(G, 9, "hermes_divine_equipment", "Divine Equipment")
         .requireAny("Any Idol", 1, ModIdols.all()).require(Items.EMERALD, 160).require(Items.DIAMOND, 16).require(ModItems.ICHOR, 4)
         .standardXp()
         .divineShards(ModItems.DIVINE_SHARD_HERMES, 4,
            "Smithing Table: Ichor Forging Template + electrum armor piece + Divine Shard of Hermes. Each piece makes you 3% faster. Full set (Talaria): no fall damage, and a 20% chance to dodge any attack completely (with a burst of speed).")
         .build());
      GodProgression.add(BlessingEntry.builder(G, 10, "hermes_final_ascension", "Final Ascension")
         .requireAny("Any Idol", 1, ModIdols.all()).require(Items.EMERALD, 256).require(Items.ENDER_PEARL, 16).require(ModItems.ICHOR, 8)
         .standardXp().power(Powers.WALL_RUN).nectar().build());
   }
}
