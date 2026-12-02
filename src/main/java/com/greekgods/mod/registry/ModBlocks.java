package com.greekgods.mod.registry;

import com.greekgods.mod.altar.GodAltarBlock;
import com.greekgods.mod.altar.GodAltarBlockEntity;
import com.greekgods.mod.forge.AlloyForgeBlock;
import com.greekgods.mod.forge.AlloyForgeBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.AbstractBlock.Settings;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class ModBlocks {
   public static final Block GOD_ALTAR = register(
      "god_altar", new GodAltarBlock(blockSettings("god_altar").mapColor(MapColor.STONE_GRAY).strength(5.0F, 1200.0F).requiresTool())
   );
   public static final Block ALLOY_FORGE = register(
      "alloy_forge",
      new AlloyForgeBlock(blockSettings("alloy_forge").mapColor(MapColor.TERRACOTTA_ORANGE).strength(4.0F, 8.0F).requiresTool().luminance(var0 -> 4))
   );
   public static final Block FLETCHING_TABLE_BLOCK = Blocks.FLETCHING_TABLE;
   public static final Block SILVER_ORE = register(
      "silver_ore", new Block(blockSettings("silver_ore").mapColor(MapColor.STONE_GRAY).strength(3.0F, 3.0F).requiresTool())
   );
   public static final Block ZINC_ORE = register(
      "zinc_ore", new Block(blockSettings("zinc_ore").mapColor(MapColor.STONE_GRAY).strength(3.0F, 3.0F).requiresTool())
   );
   public static final Block DEEPSLATE_SILVER_ORE = register(
      "deepslate_silver_ore",
      new Block(blockSettings("deepslate_silver_ore").mapColor(MapColor.DEEPSLATE_GRAY).strength(3.0F, 3.0F).requiresTool().sounds(BlockSoundGroup.DEEPSLATE))
   );
   public static final Block DEEPSLATE_ZINC_ORE = register(
      "deepslate_zinc_ore",
      new Block(blockSettings("deepslate_zinc_ore").mapColor(MapColor.DEEPSLATE_GRAY).strength(4.5F, 3.0F).requiresTool().sounds(BlockSoundGroup.DEEPSLATE))
   );
   public static final Block ICHOR_ORE = register(
      "ichor_ore", new Block(blockSettings("ichor_ore").mapColor(MapColor.DARK_CRIMSON).strength(3.0F, 3.0F).requiresTool())
   );
   public static final BlockEntityType<GodAltarBlockEntity> GOD_ALTAR_BLOCK_ENTITY = Registry.register(
      Registries.BLOCK_ENTITY_TYPE,
      Identifier.of("greekgods", "god_altar"),
      FabricBlockEntityTypeBuilder.create(GodAltarBlockEntity::new, new Block[]{GOD_ALTAR}).build()
   );
   public static final BlockEntityType<AlloyForgeBlockEntity> ALLOY_FORGE_BLOCK_ENTITY = Registry.register(
      Registries.BLOCK_ENTITY_TYPE,
      Identifier.of("greekgods", "alloy_forge"),
      FabricBlockEntityTypeBuilder.create(AlloyForgeBlockEntity::new, new Block[]{ALLOY_FORGE}).build()
   );

   private ModBlocks() {
   }

   private static Settings blockSettings(String var0) {
      RegistryKey var1 = RegistryKey.of(RegistryKeys.BLOCK, Identifier.of("greekgods", var0));
      return Settings.create().registryKey(var1);
   }

   private static Block register(String var0, Block var1) {
      Identifier var2 = Identifier.of("greekgods", var0);
      Block var3 = Registry.register(Registries.BLOCK, var2, var1);
      Registry.register(Registries.ITEM, var2, new BlockItem(var3, new net.minecraft.item.Item.Settings().useBlockPrefixedTranslationKey().registryKey(RegistryKey.of(RegistryKeys.ITEM, var2))));
      return var3;
   }

   public static void init() {
   }
}
