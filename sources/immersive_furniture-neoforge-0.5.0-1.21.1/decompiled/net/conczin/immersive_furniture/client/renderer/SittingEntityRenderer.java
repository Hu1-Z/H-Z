package net.conczin.immersive_furniture.client.renderer;

import net.conczin.immersive_furniture.entity.SittingEntity;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class SittingEntityRenderer extends EntityRenderer<SittingEntity> {
   public static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("empty");

   public SittingEntityRenderer(Context context) {
      super(context);
   }

   public boolean shouldRender(SittingEntity livingEntity, Frustum camera, double camX, double camY, double camZ) {
      return false;
   }

   public ResourceLocation getTextureLocation(SittingEntity entity) {
      return TEXTURE;
   }
}
