package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.item.Items;

public final class PoseidonProgression {
   private static final God G = God.POSEIDON;

   private PoseidonProgression() {
   }

   static void register() {
      GodProgression.add(BlessingEntry.builder(G, 1, "sea_legs", "Sea Legs")
         .require(Items.COD, 8).require(Items.SALMON, 4).require(Items.KELP, 16).require(Items.EMERALD, 8)
         .standardXp().passive("poseidon:sea_legs", "Sea Legs", "you swim a little faster.").build());
      GodProgression.add(BlessingEntry.builder(G, 2, "gills", "Gills")
         .require(Items.GLOW_BERRIES, 4).require(Items.GLOW_INK_SAC, 2).require(Items.EMERALD, 16)
         .standardXp().passive("poseidon:gills", "Gills", "you hold your breath longer.").build());
      GodProgression.add(BlessingEntry.builder(G, 3, "night_diver", "Night Diver")
         .require(Items.RESIN_CLUMP, 4).require(Items.SEA_PICKLE, 8).require(Items.EMERALD, 24)
         .standardXp().passive("poseidon:night_diver", "Night Diver", "you see clearly underwater.").repeatGift(Items.COOKED_COD, 8, "Cooked Cod").build());
      GodProgression.add(BlessingEntry.builder(G, 4, "angler", "Angler")
         .require(Items.GLOW_BERRIES, 6).require(Items.SCULK, 4).require(Items.EXPERIENCE_BOTTLE, 1).require(Items.EMERALD, 32)
         .standardXp().passive("poseidon:angler", "Angler", "+1 Luck, for better fishing.").build());
      GodProgression.add(BlessingEntry.builder(G, 5, "depth_walker", "Depth Walker")
         .require(Items.NAUTILUS_SHELL, 4).require(Items.PRISMARINE_SHARD, 2).require(Items.EMERALD, 40)
         .standardXp().passive("poseidon:depth_walker", "Depth Walker", "you move much faster through water.").build());
      GodProgression.add(BlessingEntry.builder(G, 6, "oceans_blessing", "Ocean's Blessing")
         .require(Items.NAUTILUS_SHELL, 4).require(Items.PRISMARINE_CRYSTALS, 1).require(Items.GLOW_INK_SAC, 4).require(Items.EMERALD, 48)
         .standardXp().power(Powers.OCEANS_BLESSING).repeatGift(Items.NAUTILUS_SHELL, 1, "Nautilus Shell").build());
      GodProgression.add(BlessingEntry.builder(G, 7, "seafarer", "Seafarer")
         .require(Items.NAUTILUS_SHELL, 8).require(Items.SCULK, 16).require(Items.PRISMARINE_SHARD, 2).require(Items.EMERALD, 64)
         .standardXp().passive("poseidon:seafarer", "Seafarer", "underwater you never run out of air and mine at full speed.").repeatGift(Items.PRISMARINE_SHARD, 2, "Prismarine Shards").repeatGift(Items.GLOW_BERRIES, 4, "Glow Berries").build());
      GodProgression.add(BlessingEntry.builder(G, 8, "poseidon_vow", "Poseidon's Vow")
         .require(Items.NAUTILUS_SHELL, 8).require(Items.PRISMARINE_CRYSTALS, 1).require(Items.GLOW_INK_SAC, 4).require(Items.EMERALD, 64).require(ModItems.ICHOR, 4)
         .standardXp().power(Powers.TIDAL_SURGE).build());
      GodProgression.add(BlessingEntry.builder(G, 9, "poseidon_divine_equipment", "Divine Equipment")
         .require(Items.NAUTILUS_SHELL, 12).require(Items.PRISMARINE_SHARD, 2).require(Items.SCULK, 16).require(Items.DIAMOND, 16).require(Items.EMERALD, 80).require(ModItems.ICHOR, 4)
         .standardXp()
         .divineShards(ModItems.DIVINE_SHARD_POSEIDON, 5,
            "Smithing Table: Ichor Forging Template + diamond armor piece / Trident + Divine Shard of Poseidon. Each piece makes you swim faster. Full set (Tideborn): a wave hurls back whoever hits you up close; in water or rain you get Dolphin's Grace, Regeneration and Resistance. The Divine Trident hits harder when thrown.")
         .build());
      GodProgression.add(BlessingEntry.builder(G, 10, "poseidon_final_ascension", "Final Ascension")
         .require(Items.HEART_OF_THE_SEA, 1).require(Items.NAUTILUS_SHELL, 16).require(Items.GLOW_INK_SAC, 6).require(Items.EMERALD, 128).require(ModItems.ICHOR, 8)
         .standardXp().power(Powers.DEEP_DOMAIN).nectar().build());
   }
}
