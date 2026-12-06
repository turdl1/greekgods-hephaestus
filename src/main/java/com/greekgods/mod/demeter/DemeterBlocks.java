package com.greekgods.mod.demeter;

import java.util.function.Function;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.CropBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class DemeterBlocks {
   public static final Block COTTON = register(
      "cotton_crop",
      CottonCropBlock::new,
      AbstractBlock.Settings.create()
         .mapColor(state -> state.get(CropBlock.AGE) >= 6 ? MapColor.WHITE : MapColor.DARK_GREEN)
         .noCollision()
         .ticksRandomly()
         .breakInstantly()
         .sounds(BlockSoundGroup.CROP)
         .pistonBehavior(PistonBehavior.DESTROY)
   );
   public static final Block WILD_COTTON = register(
      "wild_cotton",
      WildCottonBlock::new,
      AbstractBlock.Settings.create().mapColor(MapColor.WHITE).noCollision().breakInstantly().sounds(BlockSoundGroup.GRASS).offset(AbstractBlock.OffsetType.XZ)
         .pistonBehavior(PistonBehavior.DESTROY)
   );
   public static final Block GOLDEN_APPLE_SAPLING = register(
      "golden_apple_sapling",
      GoldenAppleSaplingBlock::new,
      AbstractBlock.Settings.create().mapColor(MapColor.GOLD).noCollision().ticksRandomly().breakInstantly().sounds(BlockSoundGroup.GRASS)
         .pistonBehavior(PistonBehavior.DESTROY)
   );
   public static final Block GOLDEN_APPLE_LEAVES = register(
      "golden_apple_leaves",
      GoldenAppleLeavesBlock::new,
      AbstractBlock.Settings.create()
         .mapColor(MapColor.GOLD)
         .strength(0.2F)
         .ticksRandomly()
         .sounds(BlockSoundGroup.GRASS)
         .nonOpaque()
         .allowsSpawning((state, world, pos, type) -> false)
         .suffocates((state, world, pos) -> false)
         .blockVision((state, world, pos) -> false)
         .pistonBehavior(PistonBehavior.DESTROY)
   );
   public static final Block CHOCOLATE_CAKE = register(
      "chocolate_cake",
      ChocolateCakeBlock::new,
      AbstractBlock.Settings.create().mapColor(MapColor.BROWN).solid().strength(0.5F).sounds(BlockSoundGroup.WOOL).pistonBehavior(PistonBehavior.DESTROY)
   );

   public static final Block ICHOR_FARMLAND = register(
      "ichor_farmland",
      IchorFarmlandBlock::new,
      AbstractBlock.Settings.create()
         .mapColor(MapColor.DULL_RED)
         .ticksRandomly()
         .strength(0.6F)
         .sounds(BlockSoundGroup.GRAVEL)
         .blockVision((state, world, pos) -> true)
         .suffocates((state, world, pos) -> true)
   );
   public static final Block ICHOR_SOIL = register(
      "ichor_soil", Block::new, AbstractBlock.Settings.create().mapColor(MapColor.DULL_RED).strength(0.5F).sounds(BlockSoundGroup.GRAVEL)
   );

   public static final Item COTTON_SEEDS = registerItem("cotton_seeds", COTTON, new Item.Settings().useItemPrefixedTranslationKey());
   public static final Item WILD_COTTON_ITEM = registerItem("wild_cotton", WILD_COTTON, new Item.Settings().useBlockPrefixedTranslationKey());
   public static final Item GOLDEN_APPLE_SAPLING_ITEM = registerItem(
      "golden_apple_sapling", GOLDEN_APPLE_SAPLING, new Item.Settings().useBlockPrefixedTranslationKey().rarity(net.minecraft.util.Rarity.RARE)
   );
   public static final Item GOLDEN_APPLE_LEAVES_ITEM = registerItem("golden_apple_leaves", GOLDEN_APPLE_LEAVES, new Item.Settings().useBlockPrefixedTranslationKey());
   public static final Item ICHOR_FARMLAND_ITEM = registerItem("ichor_farmland", ICHOR_FARMLAND, new Item.Settings().useBlockPrefixedTranslationKey());
   public static final Item ICHOR_SOIL_ITEM = registerItem("ichor_soil", ICHOR_SOIL, new Item.Settings().useBlockPrefixedTranslationKey());
   public static final Item CHOCOLATE_CAKE_ITEM = registerItem("chocolate_cake", CHOCOLATE_CAKE, new Item.Settings().useBlockPrefixedTranslationKey().maxCount(1));

   private DemeterBlocks() {
   }

   private static Block register(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
      Identifier id = Identifier.of("greekgods", name);
      return Registry.register(Registries.BLOCK, id, factory.apply(settings.registryKey(RegistryKey.of(RegistryKeys.BLOCK, id))));
   }

   private static Item registerItem(String name, Block block, Item.Settings settings) {
      Identifier id = Identifier.of("greekgods", name);
      return Registry.register(Registries.ITEM, id, new BlockItem(block, settings.registryKey(RegistryKey.of(RegistryKeys.ITEM, id))));
   }

   public static void init() {
      net.fabricmc.fabric.api.registry.TillableBlockRegistry.register(
         ICHOR_SOIL, net.minecraft.item.HoeItem::canTillFarmland, ICHOR_FARMLAND.getDefaultState()
      );
   }
}
