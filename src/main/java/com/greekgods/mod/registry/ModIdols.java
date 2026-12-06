package com.greekgods.mod.registry;

import com.greekgods.mod.god.God;
import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/** One small idol per god: a decoration, an offering for Hermes, and a master-villager trade. */
public final class ModIdols {
   public static final Map<God, Block> BLOCKS = new EnumMap<>(God.class);
   public static final Map<God, Item> ITEMS = new EnumMap<>(God.class);

   static {
      for (God god : God.values()) {
         Identifier id = Identifier.of("greekgods", god.id + "_idol");
         Block block = Registry.register(Registries.BLOCK, id, new IdolBlock(Block.Settings.create()
            .registryKey(RegistryKey.of(RegistryKeys.BLOCK, id))
            .mapColor(MapColor.GOLD)
            .strength(1.5F, 6.0F)
            .sounds(BlockSoundGroup.METAL)
            .nonOpaque()));
         Item item = Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()
            .useBlockPrefixedTranslationKey()
            .registryKey(RegistryKey.of(RegistryKeys.ITEM, id))
            .rarity(Rarity.UNCOMMON)
            .maxCount(16)));
         BLOCKS.put(god, block);
         ITEMS.put(god, item);
      }
   }

   private ModIdols() {
   }

   public static Item[] all() {
      return ITEMS.values().toArray(new Item[0]);
   }

   public static boolean isIdol(net.minecraft.item.ItemStack stack) {
      return ITEMS.containsValue(stack.getItem());
   }

   public static void init() {
   }

   public static class IdolBlock extends HorizontalFacingBlock {
      public static final MapCodec<IdolBlock> CODEC = createCodec(IdolBlock::new);
      private static final VoxelShape SHAPE = VoxelShapes.union(
         Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 3.0, 13.0),
         Block.createCuboidShape(5.0, 3.0, 5.0, 11.0, 13.0, 11.0),
         Block.createCuboidShape(5.5, 13.0, 5.5, 10.5, 16.0, 10.5)
      );

      public IdolBlock(Settings settings) {
         super(settings);
         this.setDefaultState(this.getDefaultState().with(FACING, net.minecraft.util.math.Direction.NORTH));
      }

      @Override
      protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
         return CODEC;
      }

      @Override
      protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
         builder.add(FACING);
      }

      @Override
      public BlockState getPlacementState(ItemPlacementContext ctx) {
         return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
      }

      @Override
      protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
         return SHAPE;
      }
   }
}
