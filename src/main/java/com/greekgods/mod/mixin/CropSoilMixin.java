package com.greekgods.mod.mixin;

import com.greekgods.mod.demeter.IchorFarmlandBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.AttachedStemBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.PitcherCropBlock;
import net.minecraft.block.StemBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Crops and stems can be planted on Ichor Farmland, which also counts as farmland for their moisture. */
@Mixin({CropBlock.class, StemBlock.class, AttachedStemBlock.class, PitcherCropBlock.class})
public abstract class CropSoilMixin {
   @WrapOperation(
      method = "canPlantOnTop",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z")
   )
   private boolean greekgods$ichorFarmland(BlockState state, Block block, Operation<Boolean> original) {
      return original.call(state, block) || block == Blocks.FARMLAND && state.getBlock() instanceof IchorFarmlandBlock;
   }
}
