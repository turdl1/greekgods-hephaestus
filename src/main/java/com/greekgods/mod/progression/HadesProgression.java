package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.registry.ModItems;
import net.minecraft.item.Items;

public final class HadesProgression {
   private static final God G = God.HADES;
   public static final String GOLD_TRIBUTE_FLAG = "hades:gold_tribute";

   private HadesProgression() {
   }

   static void register() {
      GodProgression.add(BlessingEntry.builder(G, 1, "nether_born", "Nether-Born")
         .require(Items.BONE, 16).require(Items.SOUL_SAND, 16).require(ModItems.MONSTER_ESSENCE, 8).require(Items.EMERALD, 8)
         .standardXp().passive("hades:nether_born", "Nether-Born", "fire burns you for half as long.").build());
      GodProgression.add(BlessingEntry.builder(G, 2, "gold_tribute", "Gold Tribute")
         .require(Items.GOLD_INGOT, 16).require(Items.BLACKSTONE, 16).require(ModItems.MONSTER_ESSENCE, 12).require(Items.EMERALD, 16)
         .standardXp().passive(GOLD_TRIBUTE_FLAG, "Gold Tribute", "piglins treat you as if you wore gold.").build());
      GodProgression.add(BlessingEntry.builder(G, 3, "soul_walker", "Soul Walker")
         .require(Items.SOUL_SOIL, 32).require(Items.BASALT, 16).require(Items.MAGMA_CREAM, 8).require(ModItems.MONSTER_ESSENCE, 16).require(Items.EMERALD, 24)
         .standardXp().passive("hades:soul_walker", "Soul Walker", "you are faster on soul sand and soul soil.").repeatGift(Items.GOLD_INGOT, 4, "Gold Ingots").build());
      GodProgression.add(BlessingEntry.builder(G, 4, "deaths_door", "Death's Door")
         .require(Items.CRYING_OBSIDIAN, 4).require(Items.GHAST_TEAR, 2).require(Items.BONE_BLOCK, 16).require(ModItems.MONSTER_ESSENCE, 20).require(Items.EMERALD, 32)
         .standardXp().passive("hades:deaths_door", "Death's Door", "Resistance while you have 3 hearts or fewer.").build());
      GodProgression.add(BlessingEntry.builder(G, 5, "ashen_hide", "Ashen Hide")
         .require(Items.NETHER_BRICKS, 16).require(Items.BLAZE_ROD, 8).require(Items.NETHERITE_SCRAP, 2).require(ModItems.MONSTER_ESSENCE, 24).require(Items.EMERALD, 40)
         .standardXp().passive("hades:ashen_hide", "Ashen Hide", "+2 armor in the Nether.").build());
      GodProgression.add(BlessingEntry.builder(G, 6, "soul_harvest", "Soul Harvest")
         .require(Items.WITHER_SKELETON_SKULL, 1).require(Items.BONE, 32).require(ModItems.MONSTER_ESSENCE, 32).require(Items.EMERALD, 48)
         .standardXp().power(Powers.SOUL_HARVEST).repeatGift(Items.BONE_BLOCK, 8, "Bone Blocks").repeatGift(Items.GOLD_INGOT, 4, "Gold Ingots").build());
      GodProgression.add(BlessingEntry.builder(G, 7, "ferryman", "Ferryman's Toll")
         .require(Items.NETHERITE_SCRAP, 4).require(Items.SOUL_SOIL, 16).require(ModItems.MONSTER_ESSENCE, 32).require(Items.EMERALD, 64)
         .standardXp().passive("hades:ferryman", "Ferryman's Toll", "when you die you keep half your levels.").repeatGift(Items.NETHERITE_SCRAP, 1, "Netherite Scrap").build());
      GodProgression.add(BlessingEntry.builder(G, 8, "hades_vow", "Hades' Vow")
         .require(Items.TOTEM_OF_UNDYING, 1).require(Items.SOUL_SOIL, 16).require(ModItems.MONSTER_ESSENCE, 40).require(Items.EMERALD, 64).require(ModItems.ICHOR, 4)
         .standardXp().power(Powers.DEATHS_BARGAIN).build());
      GodProgression.add(BlessingEntry.builder(G, 9, "hades_divine_equipment", "Divine Equipment")
         .require(Items.WITHER_SKELETON_SKULL, 2).require(Items.NETHERITE_SCRAP, 4).require(Items.DIAMOND, 16).require(ModItems.MONSTER_ESSENCE, 48).require(Items.EMERALD, 80).require(ModItems.ICHOR, 4)
         .standardXp()
         .divineShards(ModItems.DIVINE_SHARD_HADES, 5,
            "Smithing Table: Ichor Forging Template + netherite armor piece / netherite sword + Divine Shard of Hades. The Helm of Darkness makes you invisible while sneaking. Each piece cuts fire damage by 10%. Full set (Lord of the Dead): whoever hits you withers and you drain a heart from them; undead stop hunting you. The Bident hits harder when thrown.")
         .build());
      GodProgression.add(BlessingEntry.builder(G, 10, "hades_final_ascension", "Final Ascension")
         .require(Items.NETHER_STAR, 1).require(Items.SOUL_SOIL, 16).require(ModItems.MONSTER_ESSENCE, 64).require(Items.EMERALD, 128).require(ModItems.ICHOR, 8)
         .standardXp().power(Powers.SHADOW_STEP).nectar().build());
   }
}
