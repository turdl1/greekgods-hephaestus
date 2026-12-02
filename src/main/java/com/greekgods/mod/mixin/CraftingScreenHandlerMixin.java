package com.greekgods.mod.mixin;

import com.greekgods.mod.util.RecipeGates;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Recipes unlocked by god levels (Fabric, Aegis, Spear of Athena, Golden Apple Sapling) produce nothing until unlocked. */
@Mixin(CraftingScreenHandler.class)
public abstract class CraftingScreenHandlerMixin {
   @ModifyVariable(
      method = "updateResult",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/CraftingResultInventory;setStack(ILnet/minecraft/item/ItemStack;)V"),
      ordinal = 0
   )
   private static ItemStack greekgods$gate(
      ItemStack result,
      ScreenHandler handler,
      ServerWorld world,
      PlayerEntity player,
      RecipeInputInventory craftingInventory,
      CraftingResultInventory resultInventory,
      RecipeEntry<CraftingRecipe> recipe
   ) {
      return RecipeGates.allowed(player, result) ? result : ItemStack.EMPTY;
   }
}
