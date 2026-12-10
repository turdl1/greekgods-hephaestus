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

   /** Poisons can't be drunk: using one coats the weapon in the other hand. */
   @Inject(method = "use", at = @At("HEAD"), cancellable = true)
   private void greekgods$poisonOnWeapon(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
      ItemStack self = (ItemStack)(Object)this;
      if (com.greekgods.mod.brewing.Poisons.isDrinkablePoison(self)) {
         if (world.isClient) {
            cir.setReturnValue(ActionResult.SUCCESS);
         } else {
            cir.setReturnValue(com.greekgods.mod.brewing.Poisons.tryUse(user, hand, self) ? ActionResult.SUCCESS : ActionResult.FAIL);
         }
      }
   }

   /** Right-click a weapon with a poison (or a poison with a weapon) in the inventory to coat it. */
   @Inject(method = "onStackClicked", at = @At("HEAD"), cancellable = true)
   private void greekgods$coatFromCursor(net.minecraft.screen.slot.Slot slot, net.minecraft.util.ClickType clickType, PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
      ItemStack poison = (ItemStack)(Object)this;
      if (clickType == net.minecraft.util.ClickType.RIGHT && com.greekgods.mod.brewing.Poisons.isDrinkablePoison(poison)
         && com.greekgods.mod.brewing.Poisons.isWeapon(slot.getStack())) {
         if (!player.getWorld().isClient) {
            com.greekgods.mod.brewing.Poisons.coat(player, poison, slot.getStack(), bottle -> player.currentScreenHandler.setCursorStack(bottle));
            slot.markDirty();
         }

         cir.setReturnValue(true);
      }
   }

   @Inject(method = "onClicked", at = @At("HEAD"), cancellable = true)
   private void greekgods$coatFromSlot(
      ItemStack cursor, net.minecraft.screen.slot.Slot slot, net.minecraft.util.ClickType clickType, PlayerEntity player,
      net.minecraft.inventory.StackReference cursorReference, CallbackInfoReturnable<Boolean> cir
   ) {
      ItemStack poison = (ItemStack)(Object)this;
      if (clickType == net.minecraft.util.ClickType.RIGHT && com.greekgods.mod.brewing.Poisons.isDrinkablePoison(poison)
         && com.greekgods.mod.brewing.Poisons.isWeapon(cursor)) {
         if (!player.getWorld().isClient) {
            com.greekgods.mod.brewing.Poisons.coat(player, poison, cursor, slot::setStack);
            slot.markDirty();
         }

         cir.setReturnValue(true);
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
