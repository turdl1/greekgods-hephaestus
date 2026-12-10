package com.greekgods.mod.progression;

import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.registry.ModItems;
import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class DionysusProgression {
   private static final God G = God.DIONYSUS;
   public static final String QUICK_BREW_FLAG = "dionysus:quick_brew";
   public static final String STYX_MASTERY_FLAG = "dionysus:styx_mastery";
   /** A potion that actually does something (not water, awkward, mundane or thick). */
   private static final Predicate<ItemStack> REAL = stack -> {
      PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
      return contents != null && contents.hasEffects();
   };

   private DionysusProgression() {
   }

   static void register() {
      GodProgression.add(BlessingEntry.builder(G, 1, "constitution", "Constitution")
         .require(Items.SWEET_BERRIES, 16).require(Items.GLASS_BOTTLE, 8).require(Items.NETHER_WART, 8).require(Items.EMERALD, 8)
         .standardXp().passive("dionysus:constitution", "Constitution", "you can't get Nausea.").build());
      GodProgression.add(BlessingEntry.builder(G, 2, "vintage", "Vintage")
         .requireMatching(Items.POTION, 2, "Any Potion with an effect", REAL).require(Items.NETHER_WART, 16).require(Items.SPIDER_EYE, 8).require(Items.EMERALD, 16)
         .standardXp().passive("dionysus:vintage", "Vintage", "beneficial potions you drink last 25% longer.").build());
      GodProgression.add(BlessingEntry.builder(G, 3, "iron_stomach", "Iron Stomach")
         .requireMatching(Items.POTION, 3, "Any Potion with an effect", REAL).require(Items.FERMENTED_SPIDER_EYE, 8).require(Items.SUGAR, 16).require(Items.EMERALD, 24)
         .standardXp().passive("dionysus:iron_stomach", "Iron Stomach", "you can't get Poison or Hunger.").repeatGift(Items.NETHER_WART, 8, "Nether Wart").repeatGift(Items.SUGAR, 8, "Sugar").build());
      GodProgression.add(BlessingEntry.builder(G, 4, "styx_mastery", "Styx Mastery")
         .requireMatching(Items.SPLASH_POTION, 2, "Any Splash Potion with an effect", REAL).require(Items.GUNPOWDER, 16).require(Items.BLAZE_POWDER, 8).require(Items.EMERALD, 32)
         .standardXp().passive(STYX_MASTERY_FLAG, "Styx Mastery", "poisons you put on weapons last 50% more hits.").build());
      GodProgression.add(BlessingEntry.builder(G, 5, "quick_brew", "Quick Brew")
         .requireMatching(Items.POTION, 3, "Any Potion with an effect", REAL).require(Items.GLOWSTONE_DUST, 16).require(Items.REDSTONE, 16).require(Items.GHAST_TEAR, 2).require(Items.EMERALD, 40)
         .standardXp().passive(QUICK_BREW_FLAG, "Quick Brew", "brewing stands you use brew twice as fast.").build());
      GodProgression.add(BlessingEntry.builder(G, 6, "alchemical_affinity", "Alchemical Affinity")
         .requireMatching(Items.POTION, 4, "Any Potion with an effect", REAL).require(Items.GHAST_TEAR, 2).require(Items.GOLDEN_CARROT, 16).require(Items.EMERALD, 48)
         .standardXp().power(Powers.ALCHEMICAL_AFFINITY).repeatGift(Items.GLISTERING_MELON_SLICE, 4, "Glistering Melon Slices").build());
      GodProgression.add(BlessingEntry.builder(G, 7, "bottomless_cup", "Bottomless Cup")
         .requireMatching(Items.LINGERING_POTION, 2, "Any Lingering Potion with an effect", REAL).require(Items.PHANTOM_MEMBRANE, 4).require(Items.BLAZE_POWDER, 16).require(Items.EMERALD, 64)
         .standardXp().passive("dionysus:bottomless_cup", "Bottomless Cup", "potions you drink sometimes refill.").repeatGift(Items.GHAST_TEAR, 1, "Ghast Tear").repeatGift(Items.BLAZE_POWDER, 4, "Blaze Powder").build());
      GodProgression.add(BlessingEntry.builder(G, 8, "dionysus_vow", "Dionysus' Vow")
         .requireMatching(Items.POTION, 4, "Any Potion with an effect", REAL).require(Items.GHAST_TEAR, 4).require(Items.GLISTERING_MELON_SLICE, 16).require(Items.EMERALD, 64).require(ModItems.ICHOR, 4)
         .standardXp().power(Powers.INTOXICATION).build());
      GodProgression.add(BlessingEntry.builder(G, 9, "dionysus_divine_equipment", "Divine Equipment")
         .requireMatching(Items.POTION, 3, "Any Potion with an effect", REAL).requireMatching(Items.SPLASH_POTION, 2, "Any Splash Potion with an effect", REAL)
         .require(Items.GHAST_TEAR, 8).require(Items.DIAMOND, 16).require(Items.EMERALD, 80).require(ModItems.ICHOR, 4)
         .standardXp()
         .divineShards(ModItems.DIVINE_SHARD_DIONYSUS, 4,
            "Smithing Table: Ichor Forging Template + golden armor piece + Divine Shard of Dionysus. Each piece makes beneficial potions last 5% longer. Full set (Maenad): whoever hits you is struck by a random ailment (Slowness, Weakness, Poison or Mining Fatigue), and every kill sends you into a frenzy (Strength, Speed and Regeneration for 8 s).")
         .build());
      GodProgression.add(BlessingEntry.builder(G, 10, "dionysus_final_ascension", "Final Ascension")
         .require(Items.DRAGON_BREATH, 4).requireMatching(Items.POTION, 3, "Any Potion with an effect", REAL)
         .requireMatching(Items.LINGERING_POTION, 2, "Any Lingering Potion with an effect", REAL).require(Items.EMERALD, 128).require(ModItems.ICHOR, 8)
         .standardXp().power(Powers.DIVINE_REVELRY).nectar().build());
   }
}
