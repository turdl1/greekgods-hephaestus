package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.ItemBreakage;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Unbreaking rework: indestructible items become Broken (inert) at zero durability instead of being destroyed. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
   @Inject(
      method = "damage(ILnet/minecraft/server/world/ServerWorld;Lnet/minecraft/server/network/ServerPlayerEntity;Ljava/util/function/Consumer;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void greekgods$neverBreak(int amount, ServerWorld world, ServerPlayerEntity player, Consumer<Item> breakCallback, CallbackInfo ci) {
      ItemStack self = (ItemStack)(Object)this;
      boolean wasBroken = ItemBreakage.isBroken(self);
      if (ItemBreakage.damage(self, amount, world.getRandom())) {
         if (!wasBroken && ItemBreakage.isBroken(self) && player != null) {
            player.sendMessage(Text.literal(self.getName().getString() + " is broken! Repair it to use it again.").formatted(Formatting.RED), true);
         }

         ci.cancel();
      }
   }

   @Inject(method = "applyAttributeModifiers", at = @At("HEAD"), cancellable = true)
   private void greekgods$brokenHasNoStats(
      EquipmentSlot slot, BiConsumer<RegistryEntry<EntityAttribute>, EntityAttributeModifier> consumer, CallbackInfo ci
   ) {
      if (ItemBreakage.isBroken((ItemStack)(Object)this)) {
         ci.cancel();
      }
   }

   @Inject(method = "getMiningSpeedMultiplier", at = @At("HEAD"), cancellable = true)
   private void greekgods$brokenMinesLikeHand(BlockState state, CallbackInfoReturnable<Float> cir) {
      if (ItemBreakage.isBroken((ItemStack)(Object)this)) {
         cir.setReturnValue(1.0F);
      }
   }

   @Inject(method = "isSuitableFor", at = @At("HEAD"), cancellable = true)
   private void greekgods$brokenCannotHarvest(BlockState state, CallbackInfoReturnable<Boolean> cir) {
      if (ItemBreakage.isBroken((ItemStack)(Object)this)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "use", at = @At("HEAD"), cancellable = true)
   private void greekgods$brokenCannotBeUsed(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
      if (ItemBreakage.isBroken((ItemStack)(Object)this)) {
         if (!world.isClient) {
            user.sendMessage(Text.literal("This item is broken. Repair it at an anvil.").formatted(Formatting.RED), true);
         }

         cir.setReturnValue(ActionResult.FAIL);
      }
   }
}
