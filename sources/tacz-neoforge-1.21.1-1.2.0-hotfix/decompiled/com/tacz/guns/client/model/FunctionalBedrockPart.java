package com.tacz.guns.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.model.bedrock.UnshadedVertexConsumer;
import com.tacz.guns.util.RenderHelper;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;

public class FunctionalBedrockPart extends BedrockPart {
   @Nullable
   public Function<BedrockPart, IFunctionalRenderer> functionalRenderer;

   public FunctionalBedrockPart(@Nullable Function<BedrockPart, IFunctionalRenderer> functionalRenderer, @Nonnull String name) {
      super(name);
      this.functionalRenderer = functionalRenderer;
   }

   public FunctionalBedrockPart(@Nullable Function<BedrockPart, IFunctionalRenderer> functionalRenderer, @Nonnull BedrockPart part) {
      super(part.name);
      this.cubes.addAll(part.cubes);
      this.children.addAll(part.children);
      this.x = part.x;
      this.y = part.y;
      this.z = part.z;
      this.xRot = part.xRot;
      this.yRot = part.yRot;
      this.zRot = part.zRot;
      this.offsetX = part.offsetX;
      this.offsetY = part.offsetY;
      this.offsetZ = part.offsetZ;
      this.visible = part.visible;
      this.mirror = part.mirror;
      this.setInitRotationAngle(part.getInitRotX(), part.getInitRotY(), part.getInitRotZ());
      this.xScale = part.xScale;
      this.yScale = part.yScale;
      this.zScale = part.zScale;
      this.functionalRenderer = functionalRenderer;
   }

   @Override
   public void render(
      PoseStack poseStack, ItemDisplayContext transformType, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha
   ) {
      this.render(poseStack, transformType, consumer, light, overlay, red, green, blue, alpha, RenderHelper.getBufferSource(transformType));
   }

   @Override
   public void render(
      PoseStack poseStack,
      ItemDisplayContext transformType,
      VertexConsumer consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha,
      @Nullable MultiBufferSource bufferSource
   ) {
      int cubePackedLight = light;
      VertexConsumer cubeConsumer = consumer;
      if (this.illuminated) {
         cubePackedLight = LightTexture.pack(15, 15);
         cubeConsumer = UnshadedVertexConsumer.wrap(consumer);
      }

      poseStack.pushPose();
      this.translateAndRotateAndScale(poseStack);
      if (this.functionalRenderer != null) {
         IFunctionalRenderer renderer = this.functionalRenderer.apply(this);
         if (renderer != null) {
            if (bufferSource != null) {
               renderer.render(poseStack, cubeConsumer, transformType, cubePackedLight, overlay, bufferSource);
            } else {
               renderer.render(poseStack, cubeConsumer, transformType, cubePackedLight, overlay);
            }
         } else if (this.visible) {
            super.compile(poseStack.last(), cubeConsumer, cubePackedLight, overlay, red, green, blue, alpha);
            ObjectListIterator part = this.children.iterator();

            while (part.hasNext()) {
               BedrockPart partx = (BedrockPart)part.next();
               partx.render(poseStack, transformType, cubeConsumer, cubePackedLight, overlay, red, green, blue, alpha, bufferSource);
            }
         }
      } else if (this.visible) {
         super.compile(poseStack.last(), cubeConsumer, cubePackedLight, overlay, red, green, blue, alpha);
         ObjectListIterator var16 = this.children.iterator();

         while (var16.hasNext()) {
            BedrockPart part = (BedrockPart)var16.next();
            part.render(poseStack, transformType, cubeConsumer, cubePackedLight, overlay, red, green, blue, alpha, bufferSource);
         }
      }

      poseStack.popPose();
   }
}
