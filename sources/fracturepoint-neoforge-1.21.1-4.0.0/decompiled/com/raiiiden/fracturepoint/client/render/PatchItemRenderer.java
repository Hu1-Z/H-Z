package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public class PatchItemRenderer extends BlockEntityWithoutLevelRenderer {
   public PatchItemRenderer() {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
   }

   public void renderByItem(
      @NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light, int overlay
   ) {
      ResourceLocation texture = PatchTextures.texture(stack);
      if (texture != null) {
         VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
         Matrix4f pose = poseStack.last().pose();
         float z = 0.5F;
         vertex(buffer, pose, 0.0F, 0.0F, z, 0.0F, 1.0F, light, overlay);
         vertex(buffer, pose, 1.0F, 0.0F, z, 1.0F, 1.0F, light, overlay);
         vertex(buffer, pose, 1.0F, 1.0F, z, 1.0F, 0.0F, light, overlay);
         vertex(buffer, pose, 0.0F, 1.0F, z, 0.0F, 0.0F, light, overlay);
      }
   }

   private static void vertex(VertexConsumer buffer, Matrix4f pose, float x, float y, float z, float u, float v, int light, int overlay) {
      buffer.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(0.0F, 0.0F, 1.0F);
   }
}
