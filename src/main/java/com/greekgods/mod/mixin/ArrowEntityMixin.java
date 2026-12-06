package com.greekgods.mod.mixin;

import com.greekgods.mod.items.ArrowLook;
import com.greekgods.mod.items.MetalArrowItem;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Syncs which metal arrow an arrow entity is, so it can be drawn with that arrow's texture. */
@Mixin(ArrowEntity.class)
public abstract class ArrowEntityMixin implements ArrowLook {
   @Unique
   private static final TrackedData<Integer> GREEKGODS_ARROW_ITEM = DataTracker.registerData(ArrowEntity.class, TrackedDataHandlerRegistry.INTEGER);

   @Inject(method = "initDataTracker", at = @At("TAIL"))
   private void greekgods$track(DataTracker.Builder builder, CallbackInfo ci) {
      builder.add(GREEKGODS_ARROW_ITEM, -1);
   }

   @Inject(method = "initColor", at = @At("TAIL"))
   private void greekgods$syncLook(CallbackInfo ci) {
      PersistentProjectileEntity self = (PersistentProjectileEntity)(Object)this;
      var item = self.getItemStack().getItem();
      self.getDataTracker().set(GREEKGODS_ARROW_ITEM, item instanceof MetalArrowItem ? Registries.ITEM.getRawId(item) : -1);
   }

   @Override
   public int greekgods$arrowItem() {
      return ((PersistentProjectileEntity)(Object)this).getDataTracker().get(GREEKGODS_ARROW_ITEM);
   }
}
