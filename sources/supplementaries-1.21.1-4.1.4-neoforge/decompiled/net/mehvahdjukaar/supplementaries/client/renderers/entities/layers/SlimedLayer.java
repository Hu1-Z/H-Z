package net.mehvahdjukaar.supplementaries.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.moonlight.api.client.model.IModelPartExtension;
import net.mehvahdjukaar.supplementaries.client.renderers.SlimedRenderTypes;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.EMFCompat;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.entity.LivingEntity;

public class SlimedLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
   public SlimedLayer(RenderLayerParent<T, M> parent) {
      super(parent);
   }

   public void render(
      PoseStack poseStack,
      MultiBufferSource buffer,
      int packedLight,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      SlimedData data = (SlimedData)ModData.SLIMED_DATA.getOrCreate(entity);
      float alpha = data.getAlpha(partialTicks);
      if (alpha != 0.0F) {
         int width = 64;
         int height = 64;
         M model = (M)this.getParentModel();
         ModelPart modelPart = null;
         if (CompatHandler.EMF) {
            modelPart = EMFCompat.getFirstEMFModelPart(model);
         }

         if (modelPart == null) {
            modelPart = IModelPartExtension.getRootPart(model);
         }

         if (modelPart != null) {
            IModelPartExtension part = (IModelPartExtension)modelPart;
            height = part.moonlight$getTextHeight();
            width = part.moonlight$getTextWidth();
         }

         VertexConsumer consumer = buffer.getBuffer(SlimedRenderTypes.get(width, height, data.getType()));
         poseStack.pushPose();
         model.renderToBuffer(
            poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), ARGB32.color((int)(alpha * 255.0F), 255, 255, 255)
         );
         poseStack.popPose();
      }
   }
}
