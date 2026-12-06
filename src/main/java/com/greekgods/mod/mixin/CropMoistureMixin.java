package com.greekgods.mod.mixin;

import com.greekgods.mod.demeter.IchorFarmlandBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Ichor Farmland counts as farmland when crops work out how moist their soil is. */
@Mixin(CropBlock.class)
public abstract class CropMoistureMixin {
   @WrapOperation(
      method = "getAvailableMoisture",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z")
   )
   private static boolean greekgods$ichorMoisture(BlockState state, Block block, Operation<Boolean> original) {
      return original.call(state, block) || block == Blocks.FARMLAND && state.getBlock() instanceof IchorFarmlandBlock;
   }
}
