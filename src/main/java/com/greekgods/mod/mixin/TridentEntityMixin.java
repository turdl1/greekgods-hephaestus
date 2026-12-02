package com.greekgods.mod.mixin;

import com.greekgods.mod.enchant.AthenaEnchanting;
import com.greekgods.mod.powers.EnchantmentEffects;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Loyalty rework: when a Loyalty trident returns to its owner it is "charged"; the next throw consumes the charge
 * and deals bonus damage.
 */
@Mixin(TridentEntity.class)
public abstract class TridentEntityMixin implements EnchantmentEffects.TridentHooks {
   @Unique
   private static final String CHARGE_KEY = "greekgods_loyalty_charge";
   @Unique
   private boolean greekgods$charged;

   @Shadow
   private boolean dealtDamage;

   @Inject(method = "<init>(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;)V", at = @At("RETURN"))
   private void greekgods$consumeCharge(World world, LivingEntity owner, ItemStack stack, CallbackInfo ci) {
      ItemStack own = ((TridentEntity)(Object)this).getItemStack();
      NbtComponent data = own.get(DataComponentTypes.CUSTOM_DATA);
      if (data != null && data.copyNbt().getBoolean(CHARGE_KEY)) {
         this.greekgods$charged = true;
         NbtComponent.set(DataComponentTypes.CUSTOM_DATA, own, nbt -> nbt.remove(CHARGE_KEY));
      }
   }

   @Inject(method = "tryPickup", at = @At("HEAD"))
   private void greekgods$chargeOnReturn(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
      TridentEntity self = (TridentEntity)(Object)this;
      ItemStack own = self.getItemStack();
      if (this.dealtDamage && player.getUuid().equals(self.getOwner() == null ? null : self.getOwner().getUuid()) && EnchantmentEffects.level(own, AthenaEnchanting.LOYALTY) > 0) {
         NbtComponent.set(DataComponentTypes.CUSTOM_DATA, own, nbt -> nbt.putBoolean(CHARGE_KEY, true));
      }
   }

   @Override
   public boolean greekgods$isLoyaltyCharged() {
      return this.greekgods$charged;
   }
}
