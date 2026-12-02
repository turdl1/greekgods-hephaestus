package com.greekgods.mod.items;

import com.greekgods.mod.equipment.MaterialSystem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.Settings;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentType;

public class RepairableArmorItem extends ArmorItem {
   private final ArmorMaterial greekgods$material;
   private final MaterialSystem.Material greekgods$metal;

   public RepairableArmorItem(ArmorMaterial var1, EquipmentType var2, Settings var3) {
      this(null, var1, var2, var3);
   }

   public RepairableArmorItem(MaterialSystem.Material var1, ArmorMaterial var2, EquipmentType var3, Settings var4) {
      super(var2, var3, var4.maxDamage(unbreakableStyleDurability(var2, var3)));
      this.greekgods$material = var2;
      this.greekgods$metal = var1;
   }

   public ArmorMaterial greekgods$getMaterial() {
      return this.greekgods$material;
   }

   public MaterialSystem.Material greekgods$getMetal() {
      return this.greekgods$metal;
   }

   private static int unbreakableStyleDurability(ArmorMaterial var0, EquipmentType var1) {
      return switch (var1) {
         case BOOTS -> 195 * var0.durability() / 15;
         case LEGGINGS -> 225 * var0.durability() / 15;
         case CHESTPLATE -> 240 * var0.durability() / 15;
         case HELMET -> 165 * var0.durability() / 15;
         default -> 195 * var0.durability() / 15;
      };
   }

   public boolean isBroken(ItemStack var1) {
      return var1.getDamage() >= var1.getMaxDamage() - 1 && var1.getMaxDamage() > 0;
   }

   public static void onWearerStruckByAttack(LivingEntity var0, DamageSource var1) {
      if (var1.getAttacker() instanceof LivingEntity var2) {
         if (isWearingFullHephaestusDivineArmor(var0)) {
            var2.setFireTicks(Math.max(var2.getFireTicks(), 100));
         }
      }
   }

   public static int countPieces(LivingEntity entity, ArmorMaterial material) {
      int pieces = 0;
      for (ItemStack stack : entity.getArmorItems()) {
         if (stack.getItem() instanceof RepairableArmorItem armor && armor.greekgods$getMaterial() == material
            && !com.greekgods.mod.powers.ItemBreakage.isBroken(stack)) {
            pieces++;
         }
      }

      return pieces;
   }

   public static boolean isWearingFullSet(LivingEntity entity, ArmorMaterial material) {
      return countPieces(entity, material) == 4;
   }

   public static boolean isWearingFullHephaestusDivineArmor(LivingEntity entity) {
      int pieces = 0;
      for (ItemStack stack : entity.getArmorItems()) {
         if (!(stack.getItem() instanceof RepairableArmorItem armor) || armor.greekgods$getMaterial() != MaterialSystem.HEPHAESTUS_DIVINE_ARMOR) {
            return false;
         }

         pieces++;
      }

      return pieces == 4;
   }
}
