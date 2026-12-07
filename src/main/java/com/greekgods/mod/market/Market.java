package com.greekgods.mod.market;

import com.greekgods.mod.demeter.ModFoods;
import com.greekgods.mod.progression.HermesProgression;
import com.greekgods.mod.registry.ModItems;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.village.VillagerProfession;

/**
 * The villager market. Each sellable item belongs to one profession and is worth very little: the value is how many
 * of it make one Emerald. Each profession also always sells a few things (never out of stock) for at least 1.5x their
 * sell value, so nothing can be bought and sold back for profit.
 */
public final class Market {
   /** Market professions in a fixed order; index + 1 is synced to the client (0 = no market). */
   public static final List<VillagerProfession> PROFESSIONS = List.of(
      VillagerProfession.ARMORER, VillagerProfession.BUTCHER, VillagerProfession.CARTOGRAPHER, VillagerProfession.CLERIC, VillagerProfession.FARMER,
      VillagerProfession.FISHERMAN, VillagerProfession.FLETCHER, VillagerProfession.LEATHERWORKER, VillagerProfession.LIBRARIAN, VillagerProfession.MASON,
      VillagerProfession.SHEPHERD, VillagerProfession.TOOLSMITH, VillagerProfession.WEAPONSMITH
   );
   public static final String[] NAMES = {
      "Armorer", "Butcher", "Cartographer", "Cleric", "Farmer", "Fisherman", "Fletcher", "Leatherworker", "Librarian", "Mason", "Shepherd", "Toolsmith", "Weaponsmith"
   };

   public record Value(int profession, int perEmerald) {
   }

   public record Offer(ItemStack stack, int price) {
   }

   private static final Map<Item, Value> VALUES = new HashMap<>();
   private static final Map<Integer, List<Offer>> OFFERS = new HashMap<>();
   private static boolean built;

   private Market() {
   }

   public static int professionIndex(VillagerProfession profession) {
      int index = PROFESSIONS.indexOf(profession);
      return index < 0 ? 0 : index + 1;
   }

   public static String name(int index) {
      return index >= 1 && index <= NAMES.length ? NAMES[index - 1] : "nobody";
   }

   /** The market value of an item, or null if no villager buys it. */
   public static Value value(ItemStack stack) {
      build();
      if (stack.isEmpty() || stack.isDamaged() || stack.hasEnchantments()) {
         return null;
      }

      Value value = VALUES.get(stack.getItem());
      if (value == null && stack.isIn(ItemTags.WOOL)) {
         value = new Value(index(VillagerProfession.SHEPHERD), 24);
      }

      return value;
   }

   /** How many of the item one Emerald costs for this player (Hermes' Market Sense pays 25% more). */
   public static int perEmerald(Value value, PlayerEntity player) {
      int count = value.perEmerald;
      if (player instanceof ServerPlayerEntity serverPlayer
         && com.greekgods.mod.util.PlayerProgressionSync.get(serverPlayer).hasFlag(HermesProgression.MARKET_SENSE_FLAG)) {
         count = Math.max(1, (int)Math.ceil(count * 0.8));
      } else if (player != null && player.getWorld().isClient && com.greekgods.mod.market.MarketClientFlags.marketSense()) {
         count = Math.max(1, (int)Math.ceil(count * 0.8));
      }

      return count;
   }

   public static List<Offer> offers(int profession) {
      build();
      return OFFERS.getOrDefault(profession, List.of());
   }

   private static int index(VillagerProfession profession) {
      return professionIndex(profession);
   }

   private static void sell(VillagerProfession profession, int perEmerald, Item... items) {
      for (Item item : items) {
         int count = Math.min(perEmerald, item.getMaxCount());
         if (VALUES.put(item, new Value(index(profession), count)) != null) {
            throw new IllegalStateException("Market item listed twice: " + item);
         }
      }
   }

   private static void buy(VillagerProfession profession, Item item, int count, int price) {
      OFFERS.computeIfAbsent(index(profession), p -> new ArrayList<>()).add(new Offer(new ItemStack(item, count), price));
   }

   private static synchronized void build() {
      if (built) {
         return;
      }

      built = true;
      // ---- what villagers buy (items per Emerald)
      sell(VillagerProfession.ARMORER, 8, Items.IRON_INGOT);
      sell(VillagerProfession.ARMORER, 12, Items.RAW_IRON);
      sell(VillagerProfession.ARMORER, 64, Items.IRON_NUGGET);
      sell(VillagerProfession.ARMORER, 32, Items.COPPER_INGOT, Items.COAL);
      sell(VillagerProfession.ARMORER, 40, Items.RAW_COPPER);
      sell(VillagerProfession.ARMORER, 48, Items.CHARCOAL);
      sell(VillagerProfession.ARMORER, 6, ModItems.BRONZE_INGOT, ModItems.SILVER_INGOT);
      sell(VillagerProfession.ARMORER, 4, ModItems.STEEL_INGOT, ModItems.ELECTRUM_INGOT);
      sell(VillagerProfession.ARMORER, 16, ModItems.ZINC_INGOT);
      sell(VillagerProfession.TOOLSMITH, 1, Items.DIAMOND);
      sell(VillagerProfession.TOOLSMITH, 4, Items.GOLD_INGOT);
      sell(VillagerProfession.TOOLSMITH, 6, Items.RAW_GOLD);
      sell(VillagerProfession.TOOLSMITH, 64, Items.GOLD_NUGGET);
      sell(VillagerProfession.TOOLSMITH, 8, Items.OBSIDIAN);
      sell(VillagerProfession.TOOLSMITH, 24, Items.QUARTZ);
      sell(VillagerProfession.WEAPONSMITH, 32, Items.BONE);
      sell(VillagerProfession.WEAPONSMITH, 16, Items.GUNPOWDER, Items.SLIME_BALL, ModItems.MONSTER_ESSENCE, Items.SPIDER_EYE);
      sell(VillagerProfession.WEAPONSMITH, 8, Items.MAGMA_CREAM);
      sell(VillagerProfession.WEAPONSMITH, 4, Items.ENDER_PEARL, Items.BLAZE_ROD);
      sell(VillagerProfession.WEAPONSMITH, 2, Items.PHANTOM_MEMBRANE);
      sell(VillagerProfession.WEAPONSMITH, 1, Items.GHAST_TEAR);
      sell(VillagerProfession.CLERIC, 32, Items.REDSTONE, Items.NETHER_WART);
      sell(VillagerProfession.CLERIC, 24, Items.LAPIS_LAZULI, Items.GLOWSTONE_DUST);
      sell(VillagerProfession.CLERIC, 64, Items.ROTTEN_FLESH);
      sell(VillagerProfession.CLERIC, 2, Items.RABBIT_FOOT);
      sell(VillagerProfession.CLERIC, 1, Items.TURTLE_SCUTE);
      sell(VillagerProfession.LEATHERWORKER, 12, Items.LEATHER);
      sell(VillagerProfession.LEATHERWORKER, 24, Items.RABBIT_HIDE, Items.HONEYCOMB);
      sell(VillagerProfession.MASON, 64, Items.COBBLESTONE, Items.STONE, Items.DIRT, Items.COBBLED_DEEPSLATE, Items.DEEPSLATE, Items.SAND, Items.RED_SAND,
         Items.GRAVEL, Items.GRANITE, Items.DIORITE, Items.ANDESITE, Items.NETHERRACK, Items.BLACKSTONE, Items.TUFF, Items.CALCITE, Items.BASALT,
         Items.END_STONE, ModItems.LIMESTONE);
      sell(VillagerProfession.MASON, 32, Items.CLAY_BALL);
      sell(VillagerProfession.MASON, 8, Items.CLAY);
      sell(VillagerProfession.FARMER, 32, Items.WHEAT, Items.BEETROOT, Items.COCOA_BEANS, ModFoods.COTTON);
      sell(VillagerProfession.FARMER, 64, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.SUGAR);
      sell(VillagerProfession.FARMER, 40, Items.POTATO);
      sell(VillagerProfession.FARMER, 36, Items.CARROT);
      sell(VillagerProfession.FARMER, 12, Items.PUMPKIN);
      sell(VillagerProfession.FARMER, 48, Items.MELON_SLICE, Items.SUGAR_CANE, Items.SWEET_BERRIES);
      sell(VillagerProfession.FARMER, 6, Items.MELON);
      sell(VillagerProfession.FARMER, 16, Items.BREAD, Items.EGG);
      sell(VillagerProfession.FARMER, 24, Items.APPLE);
      sell(VillagerProfession.FARMER, 4, Items.HAY_BLOCK);
      sell(VillagerProfession.BUTCHER, 16, Items.BEEF, Items.PORKCHOP, Items.RABBIT, Items.COOKED_CHICKEN, Items.COOKED_MUTTON);
      sell(VillagerProfession.BUTCHER, 20, Items.CHICKEN, Items.MUTTON);
      sell(VillagerProfession.BUTCHER, 12, Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_RABBIT);
      sell(VillagerProfession.FISHERMAN, 16, Items.COD, Items.PRISMARINE_SHARD, Items.PRISMARINE_CRYSTALS, Items.SEA_PICKLE);
      sell(VillagerProfession.FISHERMAN, 12, Items.SALMON);
      sell(VillagerProfession.FISHERMAN, 8, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.GLOW_INK_SAC);
      sell(VillagerProfession.FISHERMAN, 64, Items.KELP, Items.DRIED_KELP);
      sell(VillagerProfession.FISHERMAN, 24, Items.INK_SAC);
      sell(VillagerProfession.FISHERMAN, 32, Items.LILY_PAD);
      sell(VillagerProfession.FISHERMAN, 1, Items.NAUTILUS_SHELL);
      sell(VillagerProfession.SHEPHERD, 8, ModFoods.FABRIC);
      sell(VillagerProfession.FLETCHER, 64, Items.STICK, Items.ARROW);
      // Every kind of arrow: the better the arrow, the fewer it takes to make an Emerald.
      sell(VillagerProfession.FLETCHER, 48, ModItems.COPPER_ARROW);
      sell(VillagerProfession.FLETCHER, 32, ModItems.BRONZE_ARROW);
      sell(VillagerProfession.FLETCHER, 24, ModItems.IRON_ARROW);
      sell(VillagerProfession.FLETCHER, 16, ModItems.STEEL_ARROW, Items.SPECTRAL_ARROW);
      sell(VillagerProfession.FLETCHER, 12, ModItems.SILVER_ARROW);
      sell(VillagerProfession.FLETCHER, 8, ModItems.ELECTRUM_ARROW, Items.TIPPED_ARROW);
      sell(VillagerProfession.FLETCHER, 4, ModItems.DIAMOND_ARROW);
      sell(VillagerProfession.FLETCHER, 2, ModItems.NETHERITE_ARROW);
      sell(VillagerProfession.FLETCHER, 24, Items.STRING, Items.FEATHER, Items.FLINT);
      sell(VillagerProfession.LIBRARIAN, 48, Items.PAPER);
      sell(VillagerProfession.LIBRARIAN, 8, Items.BOOK);
      sell(VillagerProfession.LIBRARIAN, 3, Items.BOOKSHELF);
      sell(VillagerProfession.CARTOGRAPHER, 24, Items.AMETHYST_SHARD);
      sell(VillagerProfession.CARTOGRAPHER, 1, Items.ECHO_SHARD);

      // ---- what villagers always sell (count, price in Emeralds)
      buy(VillagerProfession.ARMORER, Items.IRON_INGOT, 8, 3);
      buy(VillagerProfession.ARMORER, Items.COAL, 32, 3);
      buy(VillagerProfession.ARMORER, Items.COPPER_INGOT, 32, 2);
      buy(VillagerProfession.TOOLSMITH, Items.GOLD_INGOT, 4, 2);
      buy(VillagerProfession.TOOLSMITH, Items.OBSIDIAN, 8, 2);
      buy(VillagerProfession.TOOLSMITH, Items.QUARTZ, 24, 2);
      buy(VillagerProfession.WEAPONSMITH, Items.GUNPOWDER, 16, 2);
      buy(VillagerProfession.WEAPONSMITH, Items.BONE, 32, 2);
      buy(VillagerProfession.WEAPONSMITH, Items.ENDER_PEARL, 4, 2);
      buy(VillagerProfession.CLERIC, Items.REDSTONE, 32, 2);
      buy(VillagerProfession.CLERIC, Items.LAPIS_LAZULI, 24, 2);
      buy(VillagerProfession.CLERIC, Items.GLOWSTONE_DUST, 24, 2);
      buy(VillagerProfession.CLERIC, Items.NETHER_WART, 32, 2);
      buy(VillagerProfession.CLERIC, Items.EXPERIENCE_BOTTLE, 1, 3);
      buy(VillagerProfession.MASON, Items.COBBLESTONE, 64, 4);
      buy(VillagerProfession.MASON, Items.STONE, 64, 5);
      buy(VillagerProfession.MASON, Items.SMOOTH_STONE, 64, 5);
      buy(VillagerProfession.MASON, Items.STONE_BRICKS, 64, 3);
      buy(VillagerProfession.MASON, Items.DEEPSLATE_BRICKS, 64, 3);
      buy(VillagerProfession.MASON, Items.BRICKS, 64, 3);
      for (Item concrete : new Item[]{
         Items.WHITE_CONCRETE, Items.LIGHT_GRAY_CONCRETE, Items.GRAY_CONCRETE, Items.BLACK_CONCRETE, Items.BROWN_CONCRETE, Items.RED_CONCRETE,
         Items.ORANGE_CONCRETE, Items.YELLOW_CONCRETE, Items.LIME_CONCRETE, Items.GREEN_CONCRETE, Items.CYAN_CONCRETE, Items.LIGHT_BLUE_CONCRETE,
         Items.BLUE_CONCRETE, Items.PURPLE_CONCRETE, Items.MAGENTA_CONCRETE, Items.PINK_CONCRETE}) {
         buy(VillagerProfession.MASON, concrete, 64, 3);
      }

      buy(VillagerProfession.FARMER, Items.WHEAT, 32, 2);
      buy(VillagerProfession.FARMER, Items.BREAD, 16, 3);
      buy(VillagerProfession.FARMER, Items.CARROT, 36, 2);
      buy(VillagerProfession.FARMER, Items.POTATO, 40, 2);
      buy(VillagerProfession.FARMER, Items.APPLE, 24, 2);
      buy(VillagerProfession.FARMER, Items.SUGAR_CANE, 48, 2);
      buy(VillagerProfession.FARMER, ModFoods.COTTON, 32, 2);
      buy(VillagerProfession.FARMER, Items.BONE_MEAL, 32, 1);
      buy(VillagerProfession.BUTCHER, Items.COOKED_BEEF, 12, 2);
      buy(VillagerProfession.BUTCHER, Items.COOKED_PORKCHOP, 12, 2);
      buy(VillagerProfession.BUTCHER, Items.COOKED_CHICKEN, 16, 2);
      buy(VillagerProfession.FISHERMAN, Items.COD, 16, 2);
      buy(VillagerProfession.FISHERMAN, Items.KELP, 64, 2);
      buy(VillagerProfession.FISHERMAN, Items.INK_SAC, 24, 2);
      buy(VillagerProfession.FISHERMAN, Items.PRISMARINE_SHARD, 16, 2);
      buy(VillagerProfession.SHEPHERD, Items.WHITE_WOOL, 24, 2);
      buy(VillagerProfession.SHEPHERD, ModFoods.FABRIC, 8, 2);
      buy(VillagerProfession.SHEPHERD, Items.WHITE_DYE, 16, 2);
      buy(VillagerProfession.SHEPHERD, Items.BLACK_DYE, 16, 2);
      buy(VillagerProfession.FLETCHER, Items.ARROW, 64, 3);
      buy(VillagerProfession.FLETCHER, Items.STRING, 24, 2);
      buy(VillagerProfession.FLETCHER, Items.FEATHER, 24, 2);
      buy(VillagerProfession.FLETCHER, Items.FLINT, 24, 2);
      buy(VillagerProfession.FLETCHER, Items.STICK, 64, 3);
      buy(VillagerProfession.LIBRARIAN, Items.PAPER, 48, 3);
      buy(VillagerProfession.LIBRARIAN, Items.BOOK, 8, 3);
      buy(VillagerProfession.LIBRARIAN, Items.BOOKSHELF, 3, 2);
      buy(VillagerProfession.LIBRARIAN, Items.NAME_TAG, 1, 3);
      buy(VillagerProfession.LEATHERWORKER, Items.LEATHER, 12, 3);
      buy(VillagerProfession.LEATHERWORKER, Items.SADDLE, 1, 6);
      buy(VillagerProfession.CARTOGRAPHER, Items.MAP, 1, 1);
      buy(VillagerProfession.CARTOGRAPHER, Items.COMPASS, 1, 2);
      buy(VillagerProfession.CARTOGRAPHER, Items.ITEM_FRAME, 4, 1);
      buy(VillagerProfession.CARTOGRAPHER, Items.AMETHYST_SHARD, 24, 2);
      validate();
   }

   /** No offer may cost less than 1.5x what its items sell for. */
   private static void validate() {
      OFFERS.forEach((profession, offers) -> {
         for (Offer offer : offers) {
            Value value = VALUES.get(offer.stack().getItem());
            if (value != null && offer.price() < 1.5 * offer.stack().getCount() / value.perEmerald() - 1.0E-6) {
               throw new IllegalStateException("Market arbitrage: " + offer.stack() + " for " + offer.price() + " Emeralds");
            }
         }
      });
   }
}
