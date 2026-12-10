package com.greekgods.mod.compat.rei;

import com.greekgods.mod.recipe.AlloyForgeRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.item.ItemStack;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/** An Alloy Forge recipe in REI. Inputs are the grid ingredients followed by the refining agent (empty when none). */
public class AlloyForgeDisplay extends BasicDisplay {
   public static final CategoryIdentifier<AlloyForgeDisplay> CATEGORY = CategoryIdentifier.of("greekgods", "alloy_forging");
   public static final DisplaySerializer<AlloyForgeDisplay> SERIALIZER = DisplaySerializer.of(
      RecordCodecBuilder.mapCodec(instance -> instance.group(
         EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(AlloyForgeDisplay::getInputEntries),
         EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(AlloyForgeDisplay::getOutputEntries),
         Identifier.CODEC.optionalFieldOf("location").forGetter(AlloyForgeDisplay::getDisplayLocation),
         Codec.INT.fieldOf("ticks").forGetter(display -> display.ticks)
      ).apply(instance, AlloyForgeDisplay::new)),
      PacketCodec.tuple(
         EntryIngredient.streamCodec().collect(PacketCodecs.toList()), AlloyForgeDisplay::getInputEntries,
         EntryIngredient.streamCodec().collect(PacketCodecs.toList()), AlloyForgeDisplay::getOutputEntries,
         PacketCodecs.optional(Identifier.PACKET_CODEC), AlloyForgeDisplay::getDisplayLocation,
         PacketCodecs.INTEGER, display -> display.ticks,
         AlloyForgeDisplay::new
      )
   );

   public final int ticks;

   public AlloyForgeDisplay(RecipeEntry<AlloyForgeRecipe> entry) {
      this(inputs(entry.value()), List.of(EntryIngredients.of(entry.value().output())), Optional.of(entry.id().getValue()), entry.value().processingTimeTicks());
   }

   public AlloyForgeDisplay(List<EntryIngredient> inputs, List<EntryIngredient> outputs, Optional<Identifier> location, int ticks) {
      super(inputs, outputs, location);
      this.ticks = ticks;
   }

   private static List<EntryIngredient> inputs(AlloyForgeRecipe recipe) {
      List<EntryIngredient> list = new ArrayList<>();
      for (Ingredient ingredient : recipe.gridIngredients()) {
         list.add(EntryIngredients.ofIngredient(ingredient));
      }

      if (recipe.usesRefiningAgent()) {
         List<ItemStack> agents = new ArrayList<>();
         for (RegistryEntry<net.minecraft.item.Item> item : recipe.refiningAgent().get().getMatchingItems().toList()) {
            agents.add(new ItemStack(item, recipe.refiningAgentCount()));
         }

         list.add(EntryIngredients.ofItemStacks(agents));
      } else {
         list.add(EntryIngredient.empty());
      }

      return list;
   }

   /** The grid ingredients (without the agent). */
   public List<EntryIngredient> grid() {
      return this.getInputEntries().subList(0, this.getInputEntries().size() - 1);
   }

   public EntryIngredient agent() {
      return this.getInputEntries().get(this.getInputEntries().size() - 1);
   }

   @Override
   public CategoryIdentifier<?> getCategoryIdentifier() {
      return CATEGORY;
   }

   @Override
   public DisplaySerializer<? extends Display> getSerializer() {
      return SERIALIZER;
   }
}
