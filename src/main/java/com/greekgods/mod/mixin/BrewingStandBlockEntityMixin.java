package com.greekgods.mod.mixin;

import com.greekgods.mod.brewing.BrewingStandHooks;
import com.greekgods.mod.progression.DionysusProgression;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.registry.ModItems;
import com.greekgods.mod.util.PlayerProgressionSync;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Brewing stand byproduct slot: a Glass Bottle placed there becomes Aqua Fortis when a brew finishes (Dionysus'
 * Alchemical Affinity sometimes gives an extra potion instead). Quick Brew halves brewing time for its owner.
 */
@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingStandBlockEntityMixin implements BrewingStandHooks {
   @Shadow
   int brewTime;
   @Shadow
   private DefaultedList<ItemStack> inventory;
   @Unique
   private UUID greekgods$brewer;

   @ModifyConstant(method = "<init>", constant = @Constant(intValue = 5))
   private int greekgods$sixSlots(int original) {
      return 6;
   }

   @Override
   public UUID greekgods$brewer() {
      return this.greekgods$brewer;
   }

   @Override
   public void greekgods$setBrewer(UUID brewer) {
      this.greekgods$brewer = brewer;
   }

   @Override
   public int greekgods$brewTime() {
      return this.brewTime;
   }

   @Override
   public void greekgods$setBrewTime(int ticks) {
      this.brewTime = ticks;
   }

   @Inject(method = "createScreenHandler", at = @At("HEAD"))
   private void greekgods$rememberBrewer(int syncId, PlayerInventory playerInventory, CallbackInfoReturnable<ScreenHandler> cir) {
      this.greekgods$brewer = playerInventory.player.getUuid();
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private static void greekgods$quickBrew(World world, BlockPos pos, BlockState state, BrewingStandBlockEntity blockEntity, CallbackInfo ci) {
      BrewingStandHooks hooks = (BrewingStandHooks)blockEntity;
      if (hooks.greekgods$brewTime() > 2 && hooks.greekgods$brewer() != null && world.getPlayerByUuid(hooks.greekgods$brewer()) instanceof ServerPlayerEntity player
         && PlayerProgressionSync.get(player).hasFlag(DionysusProgression.QUICK_BREW_FLAG)) {
         hooks.greekgods$setBrewTime(hooks.greekgods$brewTime() - 1);
      }
   }

   @Inject(method = "craft", at = @At("TAIL"))
   private static void greekgods$byproduct(World world, BlockPos pos, DefaultedList<ItemStack> slots, CallbackInfo ci) {
      if (slots.size() <= BYPRODUCT_SLOT || !slots.get(BYPRODUCT_SLOT).isOf(Items.GLASS_BOTTLE)) {
         return;
      }

      ItemStack result = new ItemStack(ModItems.AQUA_FORTIS);
      if (world.getBlockEntity(pos) instanceof BrewingStandHooks hooks && hooks.greekgods$brewer() != null
         && world.getPlayerByUuid(hooks.greekgods$brewer()) instanceof ServerPlayerEntity player
         && Powers.has(PlayerProgressionSync.get(player), Powers.ALCHEMICAL_AFFINITY) && world.random.nextFloat() < 0.3F) {
         for (int i = 0; i < 3; i++) {
            if (!slots.get(i).isEmpty()) {
               result = slots.get(i).copyWithCount(1);
               break;
            }
         }
      }

      slots.set(BYPRODUCT_SLOT, result);
   }

   @Inject(method = "readNbt", at = @At("TAIL"))
   private void greekgods$readBrewer(NbtCompound nbt, RegistryWrapper.WrapperLookup registries, CallbackInfo ci) {
      if (nbt.containsUuid("greekgods_brewer")) {
         this.greekgods$brewer = nbt.getUuid("greekgods_brewer");
      }
   }

   @Inject(method = "writeNbt", at = @At("TAIL"))
   private void greekgods$writeBrewer(NbtCompound nbt, RegistryWrapper.WrapperLookup registries, CallbackInfo ci) {
      if (this.greekgods$brewer != null) {
         nbt.putUuid("greekgods_brewer", this.greekgods$brewer);
      }
   }
}
