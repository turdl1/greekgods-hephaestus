package com.greekgods.mod.mixin.client;

import com.greekgods.mod.athena.AthenaSpearItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Spears stab straight forward in first person instead of swinging. */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
   @Shadow
   protected abstract void applyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress);

   @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
   private void greekgods$stab(float swingProgress, float equipProgress, MatrixStack matrices, int armX, Arm arm, CallbackInfo ci) {
      ClientPlayerEntity player = MinecraftClient.getInstance().player;
      if (player == null) {
         return;
      }

      ItemStack stack = arm == player.getMainArm() ? player.getMainHandStack() : player.getOffHandStack();
      if (!(stack.getItem() instanceof AthenaSpearItem)) {
         return;
      }

      // Pull back slightly, then drive the point forward and return.
      float thrust = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float)Math.PI);
      float windup = MathHelper.sin(swingProgress * (float)Math.PI * 2.0F) * (swingProgress < 0.15F ? 1.0F : 0.0F);
      matrices.translate(armX * -0.08F * thrust, 0.06F * thrust, -0.75F * thrust + 0.1F * windup);
      this.applyEquipOffset(matrices, arm, equipProgress);
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-6.0F * thrust));
      ci.cancel();
   }
}
