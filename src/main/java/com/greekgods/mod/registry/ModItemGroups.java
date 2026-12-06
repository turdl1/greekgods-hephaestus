package com.greekgods.mod.registry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ModItemGroups {
   public static final ItemGroup GREEK_GODS = Registry.register(
      Registries.ITEM_GROUP,
      Identifier.of("greekgods", "hephaestus"),
      FabricItemGroup.builder()
         .icon(() -> new ItemStack(ModItems.DIVINE_SHARD_HEPHAESTUS))
         .displayName(Text.translatable("itemGroup.greekgods.hephaestus"))
         .entries((var0, var1) -> Registries.ITEM.stream().filter(var0x -> "greekgods".equals(Registries.ITEM.getId(var0x).getNamespace())).forEach(var1::add))
         .build()
   );

   private ModItemGroups() {
   }

   public static void init() {
      // Enchanted books for enchantments removed in 1.1 (Fire Aspect, Flame, ...) are hidden from the creative tabs.
      net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.MODIFY_ENTRIES_ALL.register((group, entries) -> {
         entries.getDisplayStacks().removeIf(ModItemGroups::removedBook);
         entries.getSearchTabStacks().removeIf(ModItemGroups::removedBook);
      });
   }

   private static boolean removedBook(net.minecraft.item.ItemStack stack) {
      net.minecraft.component.type.ItemEnchantmentsComponent stored = stack.get(net.minecraft.component.DataComponentTypes.STORED_ENCHANTMENTS);
      if (stored == null || stored.isEmpty()) {
         return false;
      }

      for (var entry : stored.getEnchantments()) {
         if (com.greekgods.mod.enchant.AthenaEnchanting.info(entry) == null) {
            return true;
         }
      }

      return false;
   }
}
