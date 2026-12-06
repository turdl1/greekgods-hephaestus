package com.greekgods.mod.mixin;

import com.greekgods.mod.powers.DionysusPowers;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dionysus: drinking potions goes through {@link DionysusPowers#adjustDrink} (Vintage, Divine Revelry, Bottomless Cup, armor). */
@Mixin(PotionContentsComponent.class)
public abstract class PotionContentsComponentMixin {
   @Inject(method = "onConsume", at = @At("HEAD"), cancellable = true)
   private void greekgods$dionysusDrink(World world, LivingEntity user, ItemStack stack, ConsumableComponent consumable, CallbackInfo ci) {
      if (!(user instanceof ServerPlayerEntity player)) {
         return;
      }

      PotionContentsComponent self = (PotionContentsComponent)(Object)this;
      List<StatusEffectInstance> effects = new ArrayList<>();
      self.forEachEffect(effects::add);
      for (StatusEffectInstance effect : DionysusPowers.adjustDrink(player, stack, effects)) {
         if (effect.getEffectType().value().isInstant()) {
            effect.getEffectType().value().applyInstantEffect(player.getServerWorld(), player, player, player, effect.getAmplifier(), 1.0);
         } else {
            player.addStatusEffect(effect);
         }
      }

      ci.cancel();
   }
}
