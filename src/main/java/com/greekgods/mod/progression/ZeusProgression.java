package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.item.Items;

public final class ZeusProgression {
   private static final God G = God.ZEUS;
   public static final String STORM_SENSE_FLAG = "zeus:storm_sense";
   public static final String STORM_SHIELD_FLAG = "zeus:storm_shield";

   private ZeusProgression() {
   }

   static void register() {
      GodProgression.add(BlessingEntry.builder(G, 1, "herald", "Herald of the Sky")
         .require(ModItems.MONSTER_ESSENCE, 16).require(Items.BONE, 16).require(Items.ROTTEN_FLESH, 16).require(Items.EMERALD, 8)
         .standardXp().passive("zeus:herald", "Herald of the Sky", "+0.5 attack damage.").build());
      GodProgression.add(BlessingEntry.builder(G, 2, "storm_sense", "Storm Sense")
         .require(ModItems.MONSTER_ESSENCE, 24).require(Items.BONE, 32).require(Items.ROTTEN_FLESH, 32).require(Items.EMERALD, 16)
         .standardXp().passive(STORM_SENSE_FLAG, "Storm Sense", "+15% melee damage while it rains on you.").build());
      GodProgression.add(BlessingEntry.builder(G, 3, "grounded", "Grounded")
         .require(ModItems.MONSTER_ESSENCE, 32).require(Items.BLAZE_ROD, 4).require(Items.LIGHTNING_ROD, 4).require(Items.EMERALD, 16)
         .standardXp().passive("zeus:grounded", "Grounded", "lightning can't hurt you.").repeatGift(Items.GUNPOWDER, 8, "Gunpowder").build());
      GodProgression.add(BlessingEntry.builder(G, 4, "charged_arrows", "Charged Arrows")
         .require(ModItems.MONSTER_ESSENCE, 40).require(Items.BLAZE_ROD, 8).require(Items.ARROW, 32).require(Items.EMERALD, 24)
         .standardXp().passive("zeus:charged_arrows", "Charged Arrows", "arrows that hit under open sky sometimes call down lightning.").build());
      GodProgression.add(BlessingEntry.builder(G, 5, "vigor", "Vigor")
         .require(ModItems.MONSTER_ESSENCE, 48).require(Items.GUNPOWDER, 16).require(Items.STRING, 16).require(Items.EMERALD, 32)
         .standardXp().passive("zeus:vigor", "Vigor", "+10% attack speed.").build());
      GodProgression.add(BlessingEntry.builder(G, 6, "static_charge", "Static Charge")
         .require(ModItems.MONSTER_ESSENCE, 56).require(Items.BLAZE_ROD, 8).require(Items.NAUTILUS_SHELL, 1).require(Items.EMERALD, 48)
         .standardXp().power(Powers.STATIC_CHARGE).repeatGift(Items.BLAZE_ROD, 2, "Blaze Rods").build());
      GodProgression.add(BlessingEntry.builder(G, 7, "storm_shield", "Storm Shield")
         .require(ModItems.MONSTER_ESSENCE, 64).require(Items.BLAZE_ROD, 16).require(Items.BONE, 64).require(Items.EMERALD, 64)
         .standardXp().passive(STORM_SHIELD_FLAG, "Storm Shield", "monsters deal 15% less damage to you while it rains on you.").repeatGift(Items.ARROW, 32, "Arrows").repeatGift(Items.BLAZE_ROD, 2, "Blaze Rods").build());
      GodProgression.add(BlessingEntry.builder(G, 8, "zeus_vow", "Zeus' Vow")
         .require(ModItems.MONSTER_ESSENCE, 80).require(Items.BLAZE_ROD, 16).require(Items.NAUTILUS_SHELL, 2).require(Items.EMERALD, 64).require(ModItems.ICHOR, 4)
         .standardXp().power(Powers.CHAIN_LIGHTNING).build());
      GodProgression.add(BlessingEntry.builder(G, 9, "zeus_divine_equipment", "Divine Equipment")
         .require(ModItems.MONSTER_ESSENCE, 96).require(Items.BLAZE_ROD, 24).require(Items.GUNPOWDER, 32).require(Items.DIAMOND, 16).require(ModItems.ICHOR, 4)
         .standardXp()
         .divineShards(ModItems.DIVINE_SHARD_ZEUS, 5,
            "Smithing Table: Ichor Forging Template + bronze armor piece / lightning rod + Divine Shard of Zeus. Each piece has a 5% chance to shock whoever hits you. Full set (Stormborn): every attacker is shocked and Charged; in rain you get Speed II and Strength; the Thunderbolt recharges twice as fast. Thunderbolt: Ichor Forging Template + Lightning Rod + Divine Shard of Zeus. Right-click hurls a very fast lightning bolt (12 damage, arcs to 3 nearby monsters); it never leaves your hand and recharges in 2 s.")
         .build());
      GodProgression.add(BlessingEntry.builder(G, 10, "zeus_final_ascension", "Final Ascension")
         .require(ModItems.MONSTER_ESSENCE, 128).require(Items.BLAZE_ROD, 32).require(Items.NAUTILUS_SHELL, 4)
         .showAny("Any mob head (kept)", 1, Items.SKELETON_SKULL, Items.WITHER_SKELETON_SKULL, Items.ZOMBIE_HEAD, Items.CREEPER_HEAD, Items.PIGLIN_HEAD, Items.DRAGON_HEAD, Items.PLAYER_HEAD)
         .require(Items.EMERALD, 64).require(ModItems.ICHOR, 8)
         .standardXp().power(Powers.WRATH_OF_OLYMPUS).nectar().build());
   }
}
