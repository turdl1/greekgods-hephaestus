package com.greekgods.mod.items;

import com.greekgods.mod.equipment.MaterialSystem;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.Item.Settings;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class RepairableToolItem extends MiningToolItem {
   public final RepairableToolItem.Kind kind;
   public final MaterialSystem.Material material;

   public RepairableToolItem(MaterialSystem.Material var1, RepairableToolItem.Kind var2, Settings var3) {
      super(toolMaterial(var1), effectiveBlocks(var2), attackDamage(var1, var2), attackSpeed(var1, var2), var3);
      this.material = var1;
      this.kind = var2;
   }

   @Override
   public float getBonusAttackDamage(net.minecraft.entity.Entity target, float baseAttackDamage, net.minecraft.entity.damage.DamageSource damageSource) {
      return super.getBonusAttackDamage(target, baseAttackDamage, damageSource) + com.greekgods.mod.powers.SilverEffects.bonus(this.material, target, baseAttackDamage);
   }

   @Override
   public boolean postHit(net.minecraft.item.ItemStack stack, net.minecraft.entity.LivingEntity target, net.minecraft.entity.LivingEntity attacker) {
      if (target.getWorld() instanceof net.minecraft.server.world.ServerWorld silverWorld
         && com.greekgods.mod.powers.SilverEffects.isSilver(this.material)
         && com.greekgods.mod.powers.SilverEffects.isUndead(target)) {
         com.greekgods.mod.powers.SilverEffects.play(silverWorld, target);
      }

      return super.postHit(stack, target, attacker);
   }

   private static float attackDamage(MaterialSystem.Material var0, RepairableToolItem.Kind var1) {
      float var2 = switch (var0) {
         case COPPER -> 1.0F;
         case BRONZE -> 2.0F;
         case STEEL -> 3.0F;
         case SILVER -> 2.5F;
         case ELECTRUM -> 2.5F;
         default -> 4.0F;
      };
      return var2 + (var1 == RepairableToolItem.Kind.AXE ? 3.0F : (var1 == RepairableToolItem.Kind.PICKAXE ? 1.0F : 0.0F));
   }

   private static float attackSpeed(MaterialSystem.Material var0, RepairableToolItem.Kind var1) {
      float var2 = var1 == RepairableToolItem.Kind.AXE ? -3.0F : -2.8F;
      return var0 == MaterialSystem.Material.ELECTRUM ? var2 + 0.25F : var2;
   }

   private static TagKey<Block> effectiveBlocks(RepairableToolItem.Kind var0) {
      return switch (var0) {
         case PICKAXE -> BlockTags.PICKAXE_MINEABLE;
         case AXE -> BlockTags.AXE_MINEABLE;
         case SHOVEL -> BlockTags.SHOVEL_MINEABLE;
         case HOE -> BlockTags.HOE_MINEABLE;
      };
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
         0.0F,
         var4,
         TagKey.of(
            RegistryKeys.ITEM,
            Identifier.of("greekgods", var0 == MaterialSystem.Material.HEPHAESTUS_DIVINE ? "repairs_hephaestus_divine_tools" : "repairs_" + var1 + "_gear")
         )
      );
   }

   public boolean isPickaxe() {
      return this.kind == RepairableToolItem.Kind.PICKAXE;
   }

   public enum Kind {
      PICKAXE,
      AXE,
      SHOVEL,
      HOE;
   }
}
