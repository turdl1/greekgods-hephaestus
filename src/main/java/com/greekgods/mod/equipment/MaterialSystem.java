package com.greekgods.mod.equipment;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class MaterialSystem {
   public static final Map<MaterialSystem.Material, Float> ARROW_DAMAGE_BONUS = new EnumMap<>(MaterialSystem.Material.class);
   public static final float COPPER_ARROW_LIGHTNING_CHANCE = 0.1F;
   public static final float BRONZE_ARROW_EXTRA_KNOCKBACK = 0.75F;
   public static final float IRON_ARROW_DAMAGE_BONUS_EXTRA = 0.5F;
   public static final float STEEL_ARROW_CRIT_CHANCE = 0.2F;
   public static final float SILVER_ARROW_UNDEAD_BONUS = 3.0F;
   public static final float ELECTRUM_ARROW_SPEED_MULTIPLIER = 1.5F;
   public static final float DIAMOND_ARROW_ENCHANT_BONUS_PER_LEVEL = 1.0F;
   public static final float NETHERITE_ARROW_SPEED_MULTIPLIER = 0.85F;
   public static final float BRONZE_ARMOR_KNOCKBACK_REDUCTION = 0.25F;
   public static final float STEEL_ARMOR_REFLECT_CHANCE = 0.1F;
   public static final float STEEL_ARMOR_REFLECT_DAMAGE = 1.0F;
   public static final float ELECTRUM_ATTACK_SPEED_BONUS = 0.1F;
   public static final ArmorMaterial HEPHAESTUS_DIVINE_ARMOR = buildDivineArmorMaterial("hephaestus_divine", SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE);
   public static final ArmorMaterial ATHENA_DIVINE_ARMOR = buildDivineArmorMaterial("athena_divine", SoundEvents.ITEM_ARMOR_EQUIP_IRON);
   public static final ArmorMaterial DEMETER_DIVINE_ARMOR = buildDivineArmorMaterial("demeter_divine", SoundEvents.ITEM_ARMOR_EQUIP_GOLD);
   public static final ArmorMaterial HERMES_DIVINE_ARMOR = buildDivineArmorMaterial("hermes_divine", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER);
   public static final ArmorMaterial ZEUS_DIVINE_ARMOR = buildDivineArmorMaterial("zeus_divine", SoundEvents.ITEM_ARMOR_EQUIP_IRON);
   public static final ArmorMaterial DIONYSUS_DIVINE_ARMOR = buildDivineArmorMaterial("dionysus_divine", SoundEvents.ITEM_ARMOR_EQUIP_GOLD);
   public static final ArmorMaterial POSEIDON_DIVINE_ARMOR = buildDivineArmorMaterial("poseidon_divine", SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND);
   public static final ArmorMaterial HADES_DIVINE_ARMOR = buildDivineArmorMaterial("hades_divine", SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE);

   private MaterialSystem() {
   }

   private static RegistryKey<EquipmentAsset> equipmentAsset(String var0) {
      return RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, Identifier.of("greekgods", var0));
   }

   public static ArmorMaterial buildMetalArmorMaterial(String var0) {
      byte var1 = switch (var0) {
         case "copper" -> 12;
         case "bronze" -> 16;
         case "steel" -> 28;
         case "silver" -> 22;
         default -> 26;
      };

      byte var8 = switch (var0) {
         case "copper" -> 2;
         case "steel" -> 3;
         default -> 2;
      };

      byte var10 = switch (var0) {
         case "steel" -> 6;
         default -> 5;
      };

      byte var12 = switch (var0) {
         case "steel" -> 8;
         case "silver", "electrum" -> 7;
         default -> 6;
      };

      byte var14 = switch (var0) {
         case "steel", "silver", "electrum" -> 3;
         default -> 2;
      };
      float var16 = "bronze".equals(var0) ? 0.2F : 0.0F;
      return buildSimpleArmorMaterial(var0, var1, var8, var10, var12, var14, "electrum".equals(var0) ? 20 : 14, "steel".equals(var0) ? 1.0F : 0.0F, var16);
   }

   public static ArmorMaterial buildSimpleArmorMaterial(String var0, int var1, int var2, int var3, int var4, int var5, int var6, float var7, float var8) {
      EnumMap var9 = new EnumMap<>(EquipmentType.class);
      var9.put(EquipmentType.BOOTS, var2);
      var9.put(EquipmentType.LEGGINGS, var3);
      var9.put(EquipmentType.CHESTPLATE, var4);
      var9.put(EquipmentType.HELMET, var5);
      var9.put(EquipmentType.BODY, var4);
      return new ArmorMaterial(
         var1,
         var9,
         var6,
         SoundEvents.ITEM_ARMOR_EQUIP_IRON,
         var7,
         var8,
         TagKey.of(RegistryKeys.ITEM, Identifier.of("greekgods", "repairs_" + var0 + "_armor")),
         equipmentAsset(var0)
      );
   }

   private static ArmorMaterial buildDivineArmorMaterial(String name, net.minecraft.registry.entry.RegistryEntry<net.minecraft.sound.SoundEvent> sound) {
      EnumMap var0 = new EnumMap<>(EquipmentType.class);
      var0.put(EquipmentType.BOOTS, 4);
      var0.put(EquipmentType.LEGGINGS, 7);
      var0.put(EquipmentType.CHESTPLATE, 9);
      var0.put(EquipmentType.HELMET, 4);
      var0.put(EquipmentType.BODY, 9);
      return new ArmorMaterial(
         37,
         var0,
         15,
         sound,
         3.0F,
         0.1F,
         TagKey.of(RegistryKeys.ITEM, Identifier.of("greekgods", "repairs_" + name + "_armor")),
         equipmentAsset(name)
      );
   }

   static {
      ARROW_DAMAGE_BONUS.put(MaterialSystem.Material.COPPER, 0.5F);
      ARROW_DAMAGE_BONUS.put(MaterialSystem.Material.BRONZE, 1.0F);
      ARROW_DAMAGE_BONUS.put(MaterialSystem.Material.IRON, 1.5F);
      ARROW_DAMAGE_BONUS.put(MaterialSystem.Material.STEEL, 1.5F);
      ARROW_DAMAGE_BONUS.put(MaterialSystem.Material.SILVER, 1.5F);
      ARROW_DAMAGE_BONUS.put(MaterialSystem.Material.ELECTRUM, 1.5F);
      ARROW_DAMAGE_BONUS.put(MaterialSystem.Material.DIAMOND, 2.0F);
      ARROW_DAMAGE_BONUS.put(MaterialSystem.Material.NETHERITE, 2.5F);
   }

   public enum Material {
      COPPER,
      BRONZE,
      IRON,
      STEEL,
      SILVER,
      ELECTRUM,
      DIAMOND,
      NETHERITE,
      HEPHAESTUS_DIVINE,
      ATHENA_DIVINE,
      DEMETER_DIVINE;
   }
}
