package com.greekgods.mod.compat.rei;

import com.greekgods.mod.brewing.Poisons;
import com.greekgods.mod.demeter.DemeterBlocks;
import com.greekgods.mod.guide.ModGuide;
import com.greekgods.mod.registry.ModBlocks;
import com.greekgods.mod.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.BuiltinPlugin;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;

/**
 * REI (Roughly Enough Items) client side: the Alloy Forge tab, workstations, and information pages for things that are
 * not made with a recipe (the Brewing Stand byproduct, poison coating, altar rewards, drops...). Crafting, smelting,
 * blasting, smoking, campfire, stonecutting, smithing and brewing (including poisons) use REI's own tabs.
 */
public class GreekGodsReiClient implements REIClientPlugin {
   /** Items whose Monster Book hint is already covered by a recipe tab, so they get no information page. */
   private static final String FALLBACK = "Check the Monster Book";

   @Override
   public void registerCategories(CategoryRegistry registry) {
      registry.add(new AlloyForgeCategory());
      registry.addWorkstations(AlloyForgeDisplay.CATEGORY, EntryStacks.of(ModBlocks.ALLOY_FORGE));
      registry.addWorkstations(BuiltinPlugin.SMITHING, EntryStacks.of(ModItems.ICHOR_FORGING_TEMPLATE));
   }

   @Override
   public void registerDisplays(DisplayRegistry registry) {
      info(registry, ModItems.AQUA_FORTIS, "Brewing Stand byproduct",
         "Put a Glass Bottle in the Brewing Stand's extra slot on the right, then brew any potion.",
         "When the brew finishes, the bottle has become Aqua Fortis.",
         "It is a refining agent for the Alloy Forge (Fine Silver, Refined Diamond, Electrum).");
      info(registry, EntryIngredients.ofItemStacks(poisonStacks()), "Poisons",
         "Poisons are brewed from Styx Water (Water Bottle + Monster Essence) and can't be drunk.",
         "Right-click a poison onto a weapon in your inventory (or hold the weapon in your other hand and use the poison) to coat it.",
         "The coated weapon poisons whatever it hits for 12 hits (18 with Dionysus' Styx Mastery). The empty bottle goes back where the poison was.");
      info(registry, ModItems.THUNDERBOLT, "Thunderbolt of Zeus",
         "Smithing Table: Ichor Forging Template + Lightning Rod + Divine Shard of Zeus.",
         "Right-click to hurl a very fast lightning bolt: 12 damage (16 if the target is in rain), the target is Charged and arcs hit up to 3 nearby monsters.",
         "It never leaves your hand and is never used up: it recharges in 2 s (1 s in a thunderstorm or with the full Zeus Divine set).");
      info(registry, DemeterBlocks.GOLDEN_APPLE_SAPLING, "Golden Apple Tree",
         "Plant it ONLY on Ichor-Infused Soil (or Ichor Farmland). It grows slowly; Bone Meal helps.",
         "The leaves drop Golden Apples as rarely as oak leaves drop apples. Ripe leaves (after about two hours) can be picked by right-clicking.");
      info(registry, DemeterBlocks.ICHOR_FARMLAND, "Ichor Farmland",
         "Use Ichor on farmland: the 3x3 around it becomes Ichor Farmland. Crops on it grow much faster and drop more.",
         "Trampling, drying out or breaking it leaves Ichor-Infused Soil; till that with a hoe to make Ichor Farmland again.");

      // Everything else from this mod that has no recipe: use the same hint as the God Altar / Monster Book.
      Set<Item> done = Set.of(ModItems.AQUA_FORTIS, ModItems.THUNDERBOLT, DemeterBlocks.GOLDEN_APPLE_SAPLING.asItem(), DemeterBlocks.ICHOR_FARMLAND.asItem());
      for (Item item : Registries.ITEM) {
         if (!"greekgods".equals(Registries.ITEM.getId(item).getNamespace()) || done.contains(item)) {
            continue;
         }

         String tip = ModGuide.altarTip(item);
         if (tip != null && !tip.startsWith(FALLBACK)) {
            info(registry, EntryIngredients.of(item), item.getName().getString(), tip);
         }
      }
   }

   private static List<ItemStack> poisonStacks() {
      List<ItemStack> stacks = new ArrayList<>();
      for (RegistryEntry<Potion> poison : Poisons.ALL) {
         if (poison != Poisons.STYX_WATER) {
            ItemStack stack = new ItemStack(Items.POTION);
            stack.set(DataComponentTypes.POTION_CONTENTS, new PotionContentsComponent(poison));
            stacks.add(stack);
         }
      }

      return stacks;
   }

   private static void info(DisplayRegistry registry, ItemConvertible item, String title, String... lines) {
      info(registry, EntryIngredients.of(item), title, lines);
   }

   private static void info(DisplayRegistry registry, EntryIngredient entries, String title, String... lines) {
      DefaultInformationDisplay display = DefaultInformationDisplay.createFromEntries(entries, Text.literal(title));
      for (String line : lines) {
         display.line(Text.literal(line));
      }

      registry.add(display);
   }
}
