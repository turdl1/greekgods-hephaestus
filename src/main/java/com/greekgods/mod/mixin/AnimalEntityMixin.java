package com.greekgods.mod.mixin;

import com.greekgods.mod.progression.DemeterProgression;
import com.greekgods.mod.util.PlayerProgressionSync;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Demeter's Husbandry: animals bred by a blessed player have a 30% chance of twins. */
@Mixin(AnimalEntity.class)
public abstract class AnimalEntityMixin {
   @Inject(method = "breed(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/passive/AnimalEntity;)V", at = @At("TAIL"))
   private void greekgods$twins(ServerWorld world, AnimalEntity other, CallbackInfo ci) {
      AnimalEntity self = (AnimalEntity)(Object)this;
      ServerPlayerEntity player = self.getLovingPlayer() != null ? self.getLovingPlayer() : other.getLovingPlayer();
      if (player == null || !PlayerProgressionSync.get(player).hasFlag(DemeterProgression.TWINS_FLAG) || world.random.nextFloat() >= 0.3F) {
         return;
      }

      PassiveEntity twin = self.createChild(world, other);
      if (twin != null) {
         twin.setBaby(true);
         twin.refreshPositionAndAngles(self.getX(), self.getY(), self.getZ(), 0.0F, 0.0F);
         world.spawnEntityAndPassengers(twin);
         world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, self.getX(), self.getY() + 0.5, self.getZ(), 10, 0.5, 0.5, 0.5, 0.0);
      }
   }
}
