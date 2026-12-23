package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ConductorCapLayer<T extends ConductorEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
   public ConductorCapLayer(RenderLayerParent<T, M> renderer) {
      super(renderer);
   }

   public void render(
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource buffer,
      int packedLight,
      @NotNull T conductor,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      ItemStack headItem = conductor.getItemBySlot(EquipmentSlot.HEAD);
      if (headItem.getItem() instanceof ConductorCapItem capItem) {
         ConductorCapModel var16 = ConductorCapModel.of(headItem, (HumanoidModel<?>)this.getParentModel(), conductor);
         ResourceLocation texture = capItem.textureId;
         VertexConsumer consumer = buffer.getBuffer(var16.renderType(texture));
         var16.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
      }
   }
}
