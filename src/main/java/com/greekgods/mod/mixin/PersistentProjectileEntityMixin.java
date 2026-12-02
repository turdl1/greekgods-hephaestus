package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.EnchantmentEffects;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PersistentProjectileEntity.class)
public abstract class PersistentProjectileEntityMixin implements EnchantmentEffects.PiercingHooks {
   @Shadow
   private IntOpenHashSet piercedEntities;

   @Override
   public int greekgods$piercedCount() {
      return this.piercedEntities == null ? 0 : this.piercedEntities.size();
   }
}
