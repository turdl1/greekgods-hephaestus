package com.greekgods.mod.items;

import com.greekgods.mod.equipment.MaterialSystem;
import java.util.Locale;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.Item.Settings;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public class RepairableSwordItem extends SwordItem {
   private static final int IGNITE_SECONDS = 4;
   private static final float BONUS_FIRE_DAMAGE = 3.0F;
   public final MaterialSystem.Material material;

   public RepairableSwordItem(MaterialSystem.Material var1, Settings var2) {
      super(toolMaterial(var1), var1 == MaterialSystem.Material.HEPHAESTUS_DIVINE ? 3.0F : 2.5F, var1 == MaterialSystem.Material.ELECTRUM ? -2.0F : -2.4F, var2);
      this.material = var1;
   }

   private static ToolMaterial divineToolMaterial() {
      return new ToolMaterial(
         TagKey.of(RegistryKeys.BLOCK, Identifier.of("minecraft", "incorrect_for_netherite_tool")),
         2031,
         9.0F,
         4.0F,
         15,
         TagKey.of(RegistryKeys.ITEM, Identifier.of("greekgods", "repairs_hephaestus_divine_tools"))
      );
   }

   @Override
   public float getBonusAttackDamage(net.minecraft.entity.Entity target, float baseAttackDamage, net.minecraft.entity.damage.DamageSource damageSource) {
      return super.getBonusAttackDamage(target, baseAttackDamage, damageSource) + com.greekgods.mod.powers.SilverEffects.bonus(this.material, target, baseAttackDamage);
   }

   @Override
   public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (target.getWorld() instanceof ServerWorld silverWorld && com.greekgods.mod.powers.SilverEffects.isSilver(this.material) && com.greekgods.mod.powers.SilverEffects.isUndead(target)) {
         com.greekgods.mod.powers.SilverEffects.play(silverWorld, target);
      }

      if (this.material == MaterialSystem.Material.HEPHAESTUS_DIVINE) {
         target.setFireTicks(Math.max(target.getFireTicks(), 80));
      }

      if (this.material == MaterialSystem.Material.HEPHAESTUS_DIVINE && !target.getWorld().isClient) {
         target.damage((ServerWorld)target.getWorld(), target.getDamageSources().onFire(), 3.0F);
      }

      return super.postHit(stack, target, attacker);
   }

   private static ToolMaterial toolMaterial(MaterialSystem.Material var0) {
      String var1 = var0.name().toLowerCase(Locale.ROOT);

      short var2 = switch (var0) {
         case COPPER -> 190;
         case BRONZE -> 320;
         case STEEL -> 680;
         case SILVER -> 480;
         case ELECTRUM -> 560;
         default -> 2031;
      };

      float var3 = switch (var0) {
         case COPPER -> 5.0F;
         case BRONZE -> 6.0F;
         case STEEL -> 8.0F;
         case SILVER -> 7.0F;
         case ELECTRUM -> 8.5F;
         default -> 9.0F;
      };

      byte var4 = switch (var0) {
         case COPPER -> 12;
         case BRONZE -> 14;
         case STEEL -> 16;
         case SILVER -> 20;
         case ELECTRUM -> 22;
         default -> 15;
      };
      return new ToolMaterial(
         TagKey.of(RegistryKeys.BLOCK, Identifier.of("minecraft", "incorrect_for_iron_tool")),
         var2,
         var3,
         var0 == MaterialSystem.Material.HEPHAESTUS_DIVINE ? 5.0F : 2.0F, // divine sword: 1 + 5 + 3 = 9 attack damage
         var4,
         TagKey.of(
            RegistryKeys.ITEM,
            Identifier.of("greekgods", var0 == MaterialSystem.Material.HEPHAESTUS_DIVINE ? "repairs_hephaestus_divine_tools" : "repairs_" + var1 + "_gear")
         )
      );
   }
}
