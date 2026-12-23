package noppes.npcs.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;

@OnlyIn(Dist.CLIENT)
public class LayerGlow<T extends EntityNPCInterface, M extends EntityModel<T>> extends RenderLayer<T, M> {
   public LayerGlow(RenderCustomNpc npcRenderer) {
      super(npcRenderer);
   }

   public void render(
      PoseStack matrixStackIn,
      MultiBufferSource typeBuffer,
      int packedLightIn,
      T npc,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (!npc.display.getOverlayTexture().isEmpty()) {
         if (npc.textureGlowLocation == null) {
            npc.textureGlowLocation = ResourceLocation.tryParse(npc.display.getOverlayTexture());
         }

         VertexConsumer ivertexbuilder = null;
         if (npc.display.isOverlayGlowing()) {
            ivertexbuilder = typeBuffer.getBuffer(RenderType.entityTranslucentEmissive(npc.textureGlowLocation));
         } else {
            ivertexbuilder = typeBuffer.getBuffer(RenderType.entityTranslucent(npc.textureGlowLocation));
         }

         this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(npc, 0.0F));
      }
   }
}
