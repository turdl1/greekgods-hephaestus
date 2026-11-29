package com.greekgods.mod.items;

import com.greekgods.mod.equipment.MaterialSystem;
import java.util.Optional;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.World;

public class MetalArrowItem extends ArrowItem {
   public final MaterialSystem.Material material;

   public MetalArrowItem(MaterialSystem.Material var1, Item.Settings var2) {
      super(var2);
      this.material = var1;
   }

   public float getDamageBonus() {
      return MaterialSystem.ARROW_DAMAGE_BONUS.getOrDefault(this.material, 0.0F);
   }

   @Override
   public PersistentProjectileEntity createArrow(World world, ItemStack stack, LivingEntity shooter, ItemStack shotFrom) {
      PersistentProjectileEntity var5 = super.createArrow(world, stack, shooter, shotFrom);
      double var6 = this.getDamageBonus();
      if (this.material == MaterialSystem.Material.DIAMOND && !shotFrom.isEmpty()) {
         Optional var8 = world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.POWER.getValue());
         if (var8.isPresent()) {
            var6 += shotFrom.getEnchantments().getLevel((RegistryEntry<Enchantment>)var8.get()) * 1.0F;
         }
      }

      var5.setDamage(var5.getDamage() + var6);
      return var5;
   }
}
