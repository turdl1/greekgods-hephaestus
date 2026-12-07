package com.greekgods.mod.registry;

import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.demeter.ModFoods;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerProfession;

/** Villagers buy the mod's crops, dishes and metals for Emeralds (a "sell" trade from the player's point of view). */
public final class ModTrades {
   private ModTrades() {
   }

   private static TradeOffers.Factory buys(Item item, int count, int emeralds, int xp) {
      return (entity, random) -> new TradeOffer(new TradedItem(item, count), new ItemStack(Items.EMERALD, emeralds), 16, xp, 0.05F);
   }

   private static void add(VillagerProfession profession, int level, TradeOffers.Factory... factories) {
      TradeOfferHelper.registerVillagerOffers(profession, level, list -> list.addAll(List.of(factories)));
   }

   public static void init() {
      // Farmer: Demeter's crops and baked goods
      add(VillagerProfession.FARMER, 1, buys(ModFoods.COTTON, 20, 1, 2), buys(ModFoods.FLOUR, 16, 1, 2), buys(net.minecraft.item.Items.BREAD, 8, 1, 2));
      add(VillagerProfession.FARMER, 2, buys(ModFoods.DOUGH, 12, 1, 5), buys(ModFoods.ROASTED_BEETROOT, 8, 1, 5), buys(ModFoods.ROASTED_PUMPKIN, 6, 1, 5));
      add(VillagerProfession.FARMER, 3, buys(ModFoods.SWEET_ROLL, 4, 1, 10), buys(ModFoods.APPLE_PIE, 2, 1, 10), buys(ModFoods.MELON_TART, 3, 1, 10));
      add(VillagerProfession.FARMER, 4, buys(ModFoods.HONEY_PASTRY, 2, 1, 15), buys(ModFoods.CHOCOLATE_PASTRY, 2, 1, 15), buys(DemeterBlocks.CHOCOLATE_CAKE_ITEM, 1, 2, 15));
      // Butcher: stews and salads
      add(VillagerProfession.BUTCHER, 2, buys(ModFoods.PUMPKIN_STEW, 2, 1, 5), buys(ModFoods.VEGETABLE_STEW, 2, 1, 5), buys(ModFoods.HEARTY_MUSHROOM_STEW, 2, 1, 5));
      add(VillagerProfession.BUTCHER, 3, buys(ModFoods.BERRY_SALAD, 3, 1, 10), buys(ModFoods.APPLE_SALAD, 3, 1, 10), buys(ModFoods.SPICED_MUSHROOM_STEW, 2, 1, 10));
      add(VillagerProfession.BUTCHER, 4, buys(ModFoods.GOLDEN_VEGETABLE_STEW, 1, 3, 15));
      // Shepherd: fabric
      add(VillagerProfession.SHEPHERD, 2, buys(ModFoods.FABRIC, 6, 1, 5));
      // Smiths: Hephaestus metals
      add(VillagerProfession.ARMORER, 2, buys(ModItems.ZINC_INGOT, 6, 1, 5), buys(ModItems.BRONZE_INGOT, 4, 1, 5));
      add(VillagerProfession.TOOLSMITH, 2, buys(ModItems.SILVER_INGOT, 4, 1, 5), buys(ModItems.STEEL_INGOT, 3, 1, 5));
      add(VillagerProfession.WEAPONSMITH, 3, buys(ModItems.ELECTRUM_INGOT, 3, 1, 10));
      // Mason: limestone; Fletcher: metal arrows
      add(VillagerProfession.MASON, 1, buys(ModItems.LIMESTONE, 16, 1, 2));
      add(VillagerProfession.FLETCHER, 2, buys(ModItems.BRONZE_ARROW, 16, 1, 5), buys(ModItems.STEEL_ARROW, 12, 1, 5));
      add(VillagerProfession.FLETCHER, 3, buys(ModItems.SILVER_ARROW, 12, 1, 10));
      // Cleric: monster essence
      add(VillagerProfession.CLERIC, 2, buys(ModItems.MONSTER_ESSENCE, 8, 1, 5));
      // Every master villager also sells its own god idol: see {@link #ensureIdol}.
   }

   /**
    * Master villagers always sell a god idol. Which god is fixed per villager (picked from its UUID), so a villager's
    * idol never changes. Called whenever trades are filled in or shown to a player.
    */
   public static void ensureIdol(net.minecraft.entity.passive.VillagerEntity villager) {
      if (villager.getVillagerData().getLevel() < 5 || villager.getWorld().isClient) {
         return;
      }

      net.minecraft.village.TradeOfferList offers = villager.getOffers();
      for (TradeOffer offer : offers) {
         if (ModIdols.isIdol(offer.getSellItem())) {
            return;
         }
      }

      Item[] idols = ModIdols.all();
      Item idol = idols[Math.floorMod(villager.getUuid().hashCode(), idols.length)];
      offers.add(new TradeOffer(new TradedItem(Items.EMERALD, 32), new ItemStack(idol), 3, 30, 0.05F));
   }
}
