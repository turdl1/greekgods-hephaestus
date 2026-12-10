package com.greekgods.mod.compat.rei;

import com.greekgods.mod.equipment.IchorForging;
import com.greekgods.mod.recipe.AlloyForgeRecipe;
import com.greekgods.mod.recipe.IchorForgingRecipe;
import com.greekgods.mod.recipe.ModRecipeTypes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.plugin.common.displays.DefaultSmithingDisplay;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.entry.RegistryEntry;

/** REI (Roughly Enough Items) recipes that come from the server: Alloy Forge and Ichor Forging. */
public class GreekGodsReiCommon implements REICommonPlugin {
   @Override
   public void registerDisplays(ServerDisplayRegistry registry) {
      registry.beginRecipeFiller(AlloyForgeRecipe.class).filterType(ModRecipeTypes.ALLOY_FORGE).fill(AlloyForgeDisplay::new);
      registry.beginRecipeFiller(IchorForgingRecipe.class).filterType(RecipeType.SMITHING).fillMultiple(GreekGodsReiCommon::ichorForging);
   }

   @Override
   public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
      registry.register(net.minecraft.util.Identifier.of("greekgods", "alloy_forging"), AlloyForgeDisplay.SERIALIZER);
   }

   /** One Smithing display per item that can be Ichor Forged. */
   private static List<DefaultSmithingDisplay> ichorForging(RecipeEntry<IchorForgingRecipe> entry) {
      IchorForgingRecipe recipe = entry.value();
      List<DefaultSmithingDisplay> displays = new ArrayList<>();
      if (recipe.base().isEmpty()) {
         return displays;
      }

      EntryIngredient template = recipe.template().map(EntryIngredients::ofIngredient).orElse(EntryIngredient.empty());
      EntryIngredient addition = recipe.addition().map(EntryIngredients::ofIngredient).orElse(EntryIngredient.empty());
      for (RegistryEntry<Item> item : recipe.base().get().getMatchingItems().toList()) {
         ItemStack base = new ItemStack(item);
         if (!base.isDamageable() || IchorForging.isForged(base)) {
            continue;
         }

         displays.add(new DefaultSmithingDisplay(
            List.of(template, EntryIngredients.of(base), addition), List.of(EntryIngredients.of(IchorForging.forge(base))), Optional.of(entry.id().getValue())
         ));
      }

      return displays;
   }
}
