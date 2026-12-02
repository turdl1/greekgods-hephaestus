package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.DemeterPowers;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ichor-treated soil triples crop drops; Green Thumb adds a bonus crop for blessed harvesters. */
@Mixin(Block.class)
public abstract class BlockDropsMixin {
   @Inject(
      method = "getDroppedStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;)Ljava/util/List;",
      at = @At("RETURN"),
      cancellable = true
   )
   private static void greekgods$cropDrops(BlockState state, ServerWorld world, BlockPos pos, BlockEntity blockEntity, CallbackInfoReturnable<List<ItemStack>> cir) {
      cir.setReturnValue(DemeterPowers.modifyCropDrops(state, world, pos, null, cir.getReturnValue()));
   }

   @Inject(
      method = "getDroppedStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
      at = @At("RETURN"),
      cancellable = true
   )
   private static void greekgods$cropDropsByEntity(
      BlockState state, ServerWorld world, BlockPos pos, BlockEntity blockEntity, Entity entity, ItemStack tool, CallbackInfoReturnable<List<ItemStack>> cir
   ) {
      cir.setReturnValue(DemeterPowers.modifyCropDrops(state, world, pos, entity, cir.getReturnValue()));
   }
}
