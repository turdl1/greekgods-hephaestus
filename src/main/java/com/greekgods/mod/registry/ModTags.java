package com.greekgods.mod.registry;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class ModTags {
   public static final TagKey<Item> REFINING_AGENTS = TagKey.of(RegistryKeys.ITEM, Identifier.of("greekgods", "refining_agents"));
   public static final TagKey<Item> REPAIRS_HEPHAESTUS_DIVINE_ARMOR = TagKey.of(
      RegistryKeys.ITEM, Identifier.of("greekgods", "repairs_hephaestus_divine_armor")
   );
   public static final TagKey<Item> REPAIRS_HEPHAESTUS_DIVINE_TOOLS = TagKey.of(
      RegistryKeys.ITEM, Identifier.of("greekgods", "repairs_hephaestus_divine_tools")
   );

   private ModTags() {
   }
}
