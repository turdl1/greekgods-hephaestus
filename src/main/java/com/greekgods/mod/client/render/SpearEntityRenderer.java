package com.greekgods.mod.client.render;

import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.math.RotationAxis;

/** Draws a thrown spear with the spear's own 3D item model, pointing the way it flies. */
public class SpearEntityRenderer extends EntityRenderer<TridentEntity, SpearEntityRenderer.State> {
   private final ItemModelManager itemModelManager;
   private final ItemStack plain;
   private final ItemStack glinting;

   public SpearEntityRenderer(EntityRendererFactory.Context context, Item item) {
      super(context);
      this.itemModelManager = context.getItemModelManager();
      this.plain = new ItemStack(item);
      this.glinting = new ItemStack(item);
      this.glinting.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
   }

   @Override
   public void render(State state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
      matrices.push();
      // Same orientation as the vanilla trident, whose point is at -Y; the spear models point at +Y, so flip them.
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.yaw - 90.0F));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.pitch + 90.0F));
      matrices.scale(1.0F, -1.0F, -1.0F);
      state.item.render(matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
      matrices.pop();
      super.render(state, matrices, vertexConsumers, light);
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void updateRenderState(TridentEntity entity, State state, float tickDelta) {
      super.updateRenderState(entity, state, tickDelta);
      state.yaw = entity.getLerpedYaw(tickDelta);
      state.pitch = entity.getLerpedPitch(tickDelta);
      this.itemModelManager.updateForNonLivingEntity(state.item, entity.isEnchanted() ? this.glinting : this.plain, ModelTransformationMode.NONE, entity);
   }

   public static class State extends EntityRenderState {
      public final ItemRenderState item = new ItemRenderState();
      public float yaw;
      public float pitch;
   }
}
