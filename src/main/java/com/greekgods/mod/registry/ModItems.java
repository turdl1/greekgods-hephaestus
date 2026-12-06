package com.greekgods.mod.registry;

import com.greekgods.mod.equipment.MaterialSystem;
import com.greekgods.mod.items.MetalArrowItem;
import com.greekgods.mod.items.MetalArrowheadItem;
import com.greekgods.mod.items.MonsterBookItem;
import com.greekgods.mod.items.RepairableArmorItem;
import com.greekgods.mod.items.RepairableSwordItem;
import com.greekgods.mod.items.RepairableToolItem;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.Item.Settings;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModItems {
   public static final Item RAW_SILVER = register("raw_silver", new Item(settings("raw_silver")));
   public static final Item RAW_ZINC = register("raw_zinc", new Item(settings("raw_zinc")));
   public static final Item ZINC_INGOT = register("zinc_ingot", new Item(settings("zinc_ingot")));
   public static final Item DEBUG_TOTEM = register("debug_totem", new Item(settings("debug_totem").maxCount(1)));
   public static final Item BRONZE_INGOT = register("bronze_ingot", new Item(settings("bronze_ingot")));
   public static final Item STEEL_INGOT = register("steel_ingot", new Item(settings("steel_ingot")));
   public static final Item SILVER_INGOT = register("silver_ingot", new Item(settings("silver_ingot")));
   public static final Item FINE_SILVER_INGOT = register("fine_silver_ingot", new Item(settings("fine_silver_ingot")));
   public static final Item ELECTRUM_INGOT = register("electrum_ingot", new Item(settings("electrum_ingot")));
   public static final Item REFINED_DIAMOND = register("refined_diamond", new Item(settings("refined_diamond")));
   public static final Item LIMESTONE = register("limestone", new Item(settings("limestone")));
   public static final Item AQUA_FORTIS = register("aqua_fortis", new Item(settings("aqua_fortis")));
   public static final Item MONSTER_ESSENCE = register("monster_essence", new Item(settings("monster_essence")));
   public static final Item MONSTER_BOOK = register("monster_book", new MonsterBookItem(settings("monster_book").maxCount(1)));
   public static final Item ICHOR = register("ichor", new Item(settings("ichor").maxCount(16)));
   public static final Item CRYSTALLIZED_HONEY = register(
      "crystallized_honey",
      new Item(
         settings("crystallized_honey")
            .food(
               new net.minecraft.component.type.FoodComponent.Builder().nutrition(4).saturationModifier(0.6F).alwaysEdible().build(),
               com.greekgods.mod.demeter.ModFoods.consumable(
                  new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.ABSORPTION, 1200, 0)
               )
            )
      )
   );
   public static final Item NECTAR = register(
      "nectar",
      new com.greekgods.mod.items.NectarItem(
         settings("nectar")
            .maxCount(16)
            .rarity(net.minecraft.util.Rarity.EPIC)
            .component(net.minecraft.component.DataComponentTypes.CONSUMABLE, net.minecraft.component.type.ConsumableComponents.drink().consumeSeconds(2.0F).build())
      )
   );
   public static final Item DIVINE_SHARD_ATHENA = register("divine_shard_athena", new Item(settings("divine_shard_athena").maxCount(16).rarity(net.minecraft.util.Rarity.RARE)));
   public static final Item DIVINE_SHARD_DEMETER = register("divine_shard_demeter", new Item(settings("divine_shard_demeter").maxCount(16).rarity(net.minecraft.util.Rarity.RARE)));
   public static final Item DIVINE_SHARD_HEPHAESTUS = register("divine_shard_hephaestus", new Item(settings("divine_shard_hephaestus").maxCount(16)));
   public static final Item ICHOR_FORGING_TEMPLATE = register("ichor_forging_template", new Item(settings("ichor_forging_template")));
   public static final Item COPPER_ARROWHEAD = register("copper_arrowhead", new MetalArrowheadItem(settings("copper_arrowhead")));
   public static final Item BRONZE_ARROWHEAD = register("bronze_arrowhead", new MetalArrowheadItem(settings("bronze_arrowhead")));
   public static final Item IRON_ARROWHEAD = register("iron_arrowhead", new MetalArrowheadItem(settings("iron_arrowhead")));
   public static final Item STEEL_ARROWHEAD = register("steel_arrowhead", new MetalArrowheadItem(settings("steel_arrowhead")));
   public static final Item SILVER_ARROWHEAD = register("silver_arrowhead", new MetalArrowheadItem(settings("silver_arrowhead")));
   public static final Item ELECTRUM_ARROWHEAD = register("electrum_arrowhead", new MetalArrowheadItem(settings("electrum_arrowhead")));
   public static final Item DIAMOND_ARROWHEAD = register("diamond_arrowhead", new MetalArrowheadItem(settings("diamond_arrowhead")));
   public static final Item NETHERITE_ARROWHEAD = register("netherite_arrowhead", new MetalArrowheadItem(settings("netherite_arrowhead")));
   public static final Item COPPER_ARROW = register("copper_arrow", new MetalArrowItem(MaterialSystem.Material.COPPER, settings("copper_arrow")));
   public static final Item BRONZE_ARROW = register("bronze_arrow", new MetalArrowItem(MaterialSystem.Material.BRONZE, settings("bronze_arrow")));
   public static final Item IRON_ARROW = register("iron_arrow", new MetalArrowItem(MaterialSystem.Material.IRON, settings("iron_arrow")));
   public static final Item STEEL_ARROW = register("steel_arrow", new MetalArrowItem(MaterialSystem.Material.STEEL, settings("steel_arrow")));
   public static final Item SILVER_ARROW = register("silver_arrow", new MetalArrowItem(MaterialSystem.Material.SILVER, settings("silver_arrow")));
   public static final Item ELECTRUM_ARROW = register("electrum_arrow", new MetalArrowItem(MaterialSystem.Material.ELECTRUM, settings("electrum_arrow")));
   public static final Item DIAMOND_ARROW = register("diamond_arrow", new MetalArrowItem(MaterialSystem.Material.DIAMOND, settings("diamond_arrow")));
   public static final Item NETHERITE_ARROW = register("netherite_arrow", new MetalArrowItem(MaterialSystem.Material.NETHERITE, settings("netherite_arrow")));
   public static final Item HEPHAESTUS_DIVINE_HELMET = register(
      "hephaestus_divine_helmet",
      new RepairableArmorItem(MaterialSystem.HEPHAESTUS_DIVINE_ARMOR, EquipmentType.HELMET, settings("hephaestus_divine_helmet").maxDamage(0))
   );
   public static final Item HEPHAESTUS_DIVINE_CHESTPLATE = register(
      "hephaestus_divine_chestplate",
      new RepairableArmorItem(MaterialSystem.HEPHAESTUS_DIVINE_ARMOR, EquipmentType.CHESTPLATE, settings("hephaestus_divine_chestplate").maxDamage(0))
   );
   public static final Item HEPHAESTUS_DIVINE_LEGGINGS = register(
      "hephaestus_divine_leggings",
      new RepairableArmorItem(MaterialSystem.HEPHAESTUS_DIVINE_ARMOR, EquipmentType.LEGGINGS, settings("hephaestus_divine_leggings").maxDamage(0))
   );
   public static final Item HEPHAESTUS_DIVINE_BOOTS = register(
      "hephaestus_divine_boots",
      new RepairableArmorItem(MaterialSystem.HEPHAESTUS_DIVINE_ARMOR, EquipmentType.BOOTS, settings("hephaestus_divine_boots").maxDamage(0))
   );
   public static final Item HEPHAESTUS_DIVINE_SWORD = register(
      "hephaestus_divine_sword", new RepairableSwordItem(MaterialSystem.Material.HEPHAESTUS_DIVINE, settings("hephaestus_divine_sword"))
   );
   public static final Item HEPHAESTUS_DIVINE_PICKAXE = register(
      "hephaestus_divine_pickaxe",
      new RepairableToolItem(MaterialSystem.Material.HEPHAESTUS_DIVINE, RepairableToolItem.Kind.PICKAXE, settings("hephaestus_divine_pickaxe"))
   );
   public static final Item HEPHAESTUS_DIVINE_AXE = register(
      "hephaestus_divine_axe",
      new RepairableToolItem(MaterialSystem.Material.HEPHAESTUS_DIVINE, RepairableToolItem.Kind.AXE, settings("hephaestus_divine_axe"))
   );
   public static final Item HEPHAESTUS_DIVINE_SHOVEL = register(
      "hephaestus_divine_shovel",
      new RepairableToolItem(MaterialSystem.Material.HEPHAESTUS_DIVINE, RepairableToolItem.Kind.SHOVEL, settings("hephaestus_divine_shovel"))
   );
   public static final Item HEPHAESTUS_DIVINE_HOE = register(
      "hephaestus_divine_hoe",
      new RepairableToolItem(MaterialSystem.Material.HEPHAESTUS_DIVINE, RepairableToolItem.Kind.HOE, settings("hephaestus_divine_hoe"))
   );
   public static final Item FINE_SILVER_HELMET = register(
      "fine_silver_helmet",
      new RepairableArmorItem(MaterialSystem.Material.SILVER, fineSilverArmorMaterial(), EquipmentType.HELMET, settings("fine_silver_helmet"))
   );
   public static final Item ELECTRUM_HELMET = register(
      "electrum_helmet", new RepairableArmorItem(MaterialSystem.Material.ELECTRUM, electrumArmorMaterial(), EquipmentType.HELMET, settings("electrum_helmet"))
   );
   public static final Item ELECTRUM_CHESTPLATE = register(
      "electrum_chestplate",
      new RepairableArmorItem(MaterialSystem.Material.ELECTRUM, electrumArmorMaterial(), EquipmentType.CHESTPLATE, settings("electrum_chestplate"))
   );
   public static final Item ELECTRUM_LEGGINGS = register(
      "electrum_leggings",
      new RepairableArmorItem(MaterialSystem.Material.ELECTRUM, electrumArmorMaterial(), EquipmentType.LEGGINGS, settings("electrum_leggings"))
   );
   public static final Item ELECTRUM_BOOTS = register(
      "electrum_boots", new RepairableArmorItem(MaterialSystem.Material.ELECTRUM, electrumArmorMaterial(), EquipmentType.BOOTS, settings("electrum_boots"))
   );
   public static final Item FINE_SILVER_CHESTPLATE = register(
      "fine_silver_chestplate",
      new RepairableArmorItem(MaterialSystem.Material.SILVER, fineSilverArmorMaterial(), EquipmentType.CHESTPLATE, settings("fine_silver_chestplate"))
   );
   public static final Item FINE_SILVER_LEGGINGS = register(
      "fine_silver_leggings",
      new RepairableArmorItem(MaterialSystem.Material.SILVER, fineSilverArmorMaterial(), EquipmentType.LEGGINGS, settings("fine_silver_leggings"))
   );
   public static final Item FINE_SILVER_BOOTS = register(
      "fine_silver_boots",
      new RepairableArmorItem(MaterialSystem.Material.SILVER, fineSilverArmorMaterial(), EquipmentType.BOOTS, settings("fine_silver_boots"))
   );
   // ---- Athena ----
   public static final Item ATHENA_SPEAR = register(
      "athena_spear",
      new com.greekgods.mod.athena.AthenaSpearItem(settings("athena_spear").maxDamage(500).enchantable(15).repairable(STEEL_INGOT), 9.0F, 1.0F)
   );
   public static final Item DIVINE_SPEAR = register(
      "divine_spear",
      new com.greekgods.mod.athena.AthenaSpearItem(
         settings("divine_spear").maxDamage(2000).enchantable(18).repairable(REFINED_DIAMOND).rarity(net.minecraft.util.Rarity.EPIC), 11.0F, 3.0F
      )
   );
   public static final Item AEGIS = register(
      "aegis", new com.greekgods.mod.athena.AegisItem(settings("aegis").maxDamage(1008).enchantable(14).repairable(STEEL_INGOT).equippableUnswappable(net.minecraft.entity.EquipmentSlot.OFFHAND), 0.15F)
   );
   public static final Item DIVINE_AEGIS = register(
      "divine_aegis",
      new com.greekgods.mod.athena.AegisItem(
         settings("divine_aegis").maxDamage(2500).enchantable(18).repairable(REFINED_DIAMOND).rarity(net.minecraft.util.Rarity.EPIC).equippableUnswappable(net.minecraft.entity.EquipmentSlot.OFFHAND), 0.25F
      )
   );
   public static final Item ATHENA_DIVINE_HELMET = divineArmor("athena_divine_helmet", MaterialSystem.Material.STEEL, MaterialSystem.ATHENA_DIVINE_ARMOR, EquipmentType.HELMET);
   public static final Item ATHENA_DIVINE_CHESTPLATE = divineArmor("athena_divine_chestplate", MaterialSystem.Material.STEEL, MaterialSystem.ATHENA_DIVINE_ARMOR, EquipmentType.CHESTPLATE);
   public static final Item ATHENA_DIVINE_LEGGINGS = divineArmor("athena_divine_leggings", MaterialSystem.Material.STEEL, MaterialSystem.ATHENA_DIVINE_ARMOR, EquipmentType.LEGGINGS);
   public static final Item ATHENA_DIVINE_BOOTS = divineArmor("athena_divine_boots", MaterialSystem.Material.STEEL, MaterialSystem.ATHENA_DIVINE_ARMOR, EquipmentType.BOOTS);
   // ---- Demeter ----
   public static final Item DEMETER_DIVINE_HELMET = divineArmor("demeter_divine_helmet", MaterialSystem.Material.SILVER, MaterialSystem.DEMETER_DIVINE_ARMOR, EquipmentType.HELMET);
   public static final Item DEMETER_DIVINE_CHESTPLATE = divineArmor("demeter_divine_chestplate", MaterialSystem.Material.SILVER, MaterialSystem.DEMETER_DIVINE_ARMOR, EquipmentType.CHESTPLATE);
   public static final Item DEMETER_DIVINE_LEGGINGS = divineArmor("demeter_divine_leggings", MaterialSystem.Material.SILVER, MaterialSystem.DEMETER_DIVINE_ARMOR, EquipmentType.LEGGINGS);
   public static final Item DEMETER_DIVINE_BOOTS = divineArmor("demeter_divine_boots", MaterialSystem.Material.SILVER, MaterialSystem.DEMETER_DIVINE_ARMOR, EquipmentType.BOOTS);
   public static final Item DIVINE_SICKLE = register(
      "divine_sickle",
      new RepairableToolItem(MaterialSystem.Material.DEMETER_DIVINE, RepairableToolItem.Kind.HOE, settings("divine_sickle").rarity(net.minecraft.util.Rarity.EPIC))
   );
   // ---- 1.2 gods: divine shards, armor and weapons
   public static final Item DIVINE_SHARD_HERMES = shard("divine_shard_hermes");
   public static final Item DIVINE_SHARD_ZEUS = shard("divine_shard_zeus");
   public static final Item DIVINE_SHARD_DIONYSUS = shard("divine_shard_dionysus");
   public static final Item DIVINE_SHARD_POSEIDON = shard("divine_shard_poseidon");
   public static final Item DIVINE_SHARD_HADES = shard("divine_shard_hades");
   public static final Item HERMES_DIVINE_HELMET = divineArmor("hermes_divine_helmet", MaterialSystem.Material.ELECTRUM, MaterialSystem.HERMES_DIVINE_ARMOR, EquipmentType.HELMET);
   public static final Item HERMES_DIVINE_CHESTPLATE = divineArmor("hermes_divine_chestplate", MaterialSystem.Material.ELECTRUM, MaterialSystem.HERMES_DIVINE_ARMOR, EquipmentType.CHESTPLATE);
   public static final Item HERMES_DIVINE_LEGGINGS = divineArmor("hermes_divine_leggings", MaterialSystem.Material.ELECTRUM, MaterialSystem.HERMES_DIVINE_ARMOR, EquipmentType.LEGGINGS);
   public static final Item HERMES_DIVINE_BOOTS = divineArmor("hermes_divine_boots", MaterialSystem.Material.ELECTRUM, MaterialSystem.HERMES_DIVINE_ARMOR, EquipmentType.BOOTS);
   public static final Item ZEUS_DIVINE_HELMET = divineArmor("zeus_divine_helmet", MaterialSystem.Material.BRONZE, MaterialSystem.ZEUS_DIVINE_ARMOR, EquipmentType.HELMET);
   public static final Item ZEUS_DIVINE_CHESTPLATE = divineArmor("zeus_divine_chestplate", MaterialSystem.Material.BRONZE, MaterialSystem.ZEUS_DIVINE_ARMOR, EquipmentType.CHESTPLATE);
   public static final Item ZEUS_DIVINE_LEGGINGS = divineArmor("zeus_divine_leggings", MaterialSystem.Material.BRONZE, MaterialSystem.ZEUS_DIVINE_ARMOR, EquipmentType.LEGGINGS);
   public static final Item ZEUS_DIVINE_BOOTS = divineArmor("zeus_divine_boots", MaterialSystem.Material.BRONZE, MaterialSystem.ZEUS_DIVINE_ARMOR, EquipmentType.BOOTS);
   public static final Item DIONYSUS_DIVINE_HELMET = divineArmor("dionysus_divine_helmet", null, MaterialSystem.DIONYSUS_DIVINE_ARMOR, EquipmentType.HELMET);
   public static final Item DIONYSUS_DIVINE_CHESTPLATE = divineArmor("dionysus_divine_chestplate", null, MaterialSystem.DIONYSUS_DIVINE_ARMOR, EquipmentType.CHESTPLATE);
   public static final Item DIONYSUS_DIVINE_LEGGINGS = divineArmor("dionysus_divine_leggings", null, MaterialSystem.DIONYSUS_DIVINE_ARMOR, EquipmentType.LEGGINGS);
   public static final Item DIONYSUS_DIVINE_BOOTS = divineArmor("dionysus_divine_boots", null, MaterialSystem.DIONYSUS_DIVINE_ARMOR, EquipmentType.BOOTS);
   public static final Item POSEIDON_DIVINE_HELMET = divineArmor("poseidon_divine_helmet", null, MaterialSystem.POSEIDON_DIVINE_ARMOR, EquipmentType.HELMET);
   public static final Item POSEIDON_DIVINE_CHESTPLATE = divineArmor("poseidon_divine_chestplate", null, MaterialSystem.POSEIDON_DIVINE_ARMOR, EquipmentType.CHESTPLATE);
   public static final Item POSEIDON_DIVINE_LEGGINGS = divineArmor("poseidon_divine_leggings", null, MaterialSystem.POSEIDON_DIVINE_ARMOR, EquipmentType.LEGGINGS);
   public static final Item POSEIDON_DIVINE_BOOTS = divineArmor("poseidon_divine_boots", null, MaterialSystem.POSEIDON_DIVINE_ARMOR, EquipmentType.BOOTS);
   public static final Item HELM_OF_DARKNESS = divineArmor("helm_of_darkness", null, MaterialSystem.HADES_DIVINE_ARMOR, EquipmentType.HELMET);
   public static final Item HADES_DIVINE_CHESTPLATE = divineArmor("hades_divine_chestplate", null, MaterialSystem.HADES_DIVINE_ARMOR, EquipmentType.CHESTPLATE);
   public static final Item HADES_DIVINE_LEGGINGS = divineArmor("hades_divine_leggings", null, MaterialSystem.HADES_DIVINE_ARMOR, EquipmentType.LEGGINGS);
   public static final Item HADES_DIVINE_BOOTS = divineArmor("hades_divine_boots", null, MaterialSystem.HADES_DIVINE_ARMOR, EquipmentType.BOOTS);
   public static final Item DIVINE_TRIDENT = register(
      "divine_trident",
      new com.greekgods.mod.athena.AthenaSpearItem(
         settings("divine_trident").maxDamage(2000).enchantable(18).repairable(Items.PRISMARINE_CRYSTALS).rarity(net.minecraft.util.Rarity.EPIC), 11.0F, 4.0F
      )
   );
   public static final Item BIDENT = register(
      "bident",
      new com.greekgods.mod.athena.AthenaSpearItem(
         settings("bident").maxDamage(2000).enchantable(18).repairable(Items.NETHERITE_SCRAP).rarity(net.minecraft.util.Rarity.EPIC), 11.0F, 3.0F
      )
   );
   public static final Map<MaterialSystem.Material, Map<String, Item>> METAL_GEAR = registerMetalGear();

   private ModItems() {
   }

   private static Map<MaterialSystem.Material, Map<String, Item>> registerMetalGear() {
      EnumMap var0 = new EnumMap<>(MaterialSystem.Material.class);

      for (MaterialSystem.Material var3 : List.of(
         MaterialSystem.Material.COPPER,
         MaterialSystem.Material.BRONZE,
         MaterialSystem.Material.STEEL,
         MaterialSystem.Material.SILVER,
         MaterialSystem.Material.ELECTRUM
      )) {
         String var4 = var3.name().toLowerCase(Locale.ROOT);
         HashMap var5 = new HashMap();
         var5.put("sword", register(var4 + "_sword", new RepairableSwordItem(var3, settings(var4 + "_sword"))));

         for (RepairableToolItem.Kind var9 : RepairableToolItem.Kind.values()) {
            String var10 = var9.name().toLowerCase(Locale.ROOT);
            var5.put(var10, register(var4 + "_" + var10, new RepairableToolItem(var3, var9, settings(var4 + "_" + var10))));
         }

         if (var3 != MaterialSystem.Material.ELECTRUM) {
            ArmorMaterial var11 = MaterialSystem.buildMetalArmorMaterial(var4);
            var5.put("helmet", register(var4 + "_helmet", new RepairableArmorItem(var3, var11, EquipmentType.HELMET, settings(var4 + "_helmet"))));
            var5.put(
               "chestplate", register(var4 + "_chestplate", new RepairableArmorItem(var3, var11, EquipmentType.CHESTPLATE, settings(var4 + "_chestplate")))
            );
            var5.put("leggings", register(var4 + "_leggings", new RepairableArmorItem(var3, var11, EquipmentType.LEGGINGS, settings(var4 + "_leggings"))));
            var5.put("boots", register(var4 + "_boots", new RepairableArmorItem(var3, var11, EquipmentType.BOOTS, settings(var4 + "_boots"))));
         } else {
            var5.put("helmet", ELECTRUM_HELMET);
            var5.put("chestplate", ELECTRUM_CHESTPLATE);
            var5.put("leggings", ELECTRUM_LEGGINGS);
            var5.put("boots", ELECTRUM_BOOTS);
         }

         var0.put(var3, Map.copyOf(var5));
      }

      return Map.copyOf(var0);
   }

   private static Item divineArmor(String name, MaterialSystem.Material metal, ArmorMaterial material, EquipmentType type) {
      return register(name, metal == null
         ? new RepairableArmorItem(material, type, settings(name).rarity(net.minecraft.util.Rarity.EPIC))
         : new RepairableArmorItem(metal, material, type, settings(name).rarity(net.minecraft.util.Rarity.EPIC)));
   }

   private static Item shard(String name) {
      return register(name, new Item(settings(name).maxCount(16).rarity(net.minecraft.util.Rarity.RARE)));
   }

   private static ArmorMaterial fineSilverArmorMaterial() {
      return MaterialSystem.buildSimpleArmorMaterial("fine_silver", 22, 2, 6, 7, 3, 12, 0.0F, 0.0F);
   }

   private static ArmorMaterial electrumArmorMaterial() {
      return MaterialSystem.buildSimpleArmorMaterial("electrum", 26, 2, 6, 8, 3, 14, 0.0F, 0.0F);
   }

   public static Item COPPER_INGOT_REF() {
      return Items.COPPER_INGOT;
   }

   public static Item silverHelmetItemRef() {
      return FINE_SILVER_HELMET;
   }

   public static Item electrumHelmetItemRef() {
      return ELECTRUM_HELMET;
   }

   public static Item electrumChestplateItemRef() {
      return ELECTRUM_CHESTPLATE;
   }

   public static Item electrumLeggingsItemRef() {
      return ELECTRUM_LEGGINGS;
   }

   public static Item electrumBootsItemRef() {
      return ELECTRUM_BOOTS;
   }

   private static Settings settings(String var0) {
      RegistryKey var1 = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("greekgods", var0));
      return new Settings().registryKey(var1);
   }

   private static Item register(String var0, Item var1) {
      return Registry.register(Registries.ITEM, Identifier.of("greekgods", var0), var1);
   }

   public static void init() {
   }
}
