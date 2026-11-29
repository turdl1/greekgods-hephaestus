package com.greekgods.mod.altar;

import com.greekgods.mod.registry.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class GodAltarBlockEntity extends BlockEntity implements NamedScreenHandlerFactory {
   public static final int OFFERING_SLOT_COUNT = 12;
   public final SimpleInventory offeringInventory = new SimpleInventory(12);

   public GodAltarBlockEntity(BlockPos var1, BlockState var2) {
      super(ModBlocks.GOD_ALTAR_BLOCK_ENTITY, var1, var2);
   }

   public static void BLOCK_ENTITY_TYPE_HOLDER_CLASS_LOADED_MARKER() {
   }

   @Override
   public Text getDisplayName() {
      return Text.translatable("block.greekgods.god_altar");
   }

   @Override
   public ScreenHandler createMenu(int var1, PlayerInventory var2, PlayerEntity var3) {
      return new GodAltarScreenHandler(var1, var2, this.offeringInventory, this);
   }
}
