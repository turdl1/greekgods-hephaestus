package com.greekgods.mod.mixin;

import com.greekgods.mod.equipment.IchorForging;
import com.greekgods.mod.recipe.IchorForgingRecipe;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.screen.slot.ForgingSlotsManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ichor Forging needs Hephaestus Level 7. */
@Mixin(SmithingScreenHandler.class)
public abstract class SmithingScreenHandlerMixin extends ForgingScreenHandler {
   private SmithingScreenHandlerMixin(ScreenHandlerType<?> type, int syncId, PlayerInventory inv, ScreenHandlerContext ctx, ForgingSlotsManager slots) {
      super(type, syncId, inv, ctx, slots);
   }

   @Inject(method = "updateResult", at = @At("TAIL"))
   private void greekgods$gateIchorForging(CallbackInfo ci) {
      RecipeEntry<?> recipe = this.output.getLastRecipe();
      if (recipe != null
         && recipe.value() instanceof IchorForgingRecipe
         && this.player instanceof ServerPlayerEntity player
         && !player.getAbilities().creativeMode
         && !PlayerProgressionSync.get(player).hasFlag(IchorForging.UNLOCK_FLAG)) {
         this.output.setLastRecipe(null);
         this.output.setStack(0, ItemStack.EMPTY);
         player.sendMessage(Text.literal("Ichor Forging requires Hephaestus Level 7.").formatted(Formatting.RED), true);
      }
   }
}
