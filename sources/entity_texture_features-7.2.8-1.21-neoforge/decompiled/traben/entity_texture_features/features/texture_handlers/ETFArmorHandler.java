package traben.entity_texture_features.features.texture_handlers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.armortrim.ArmorTrim;
import traben.entity_texture_features.ETF;
import traben.entity_texture_features.features.ETFManager;
import traben.entity_texture_features.features.state.ETFState;
import traben.entity_texture_features.utils.ETFUtils2;
import traben.entity_texture_features.utils.URenderTypeToVertexConsumer;

public class ETFArmorHandler {
   private ETFTexture trimTexture = null;
   private ETFTexture texture = null;

   public void start() {
      ETFState.pushRenderLayerModifyState(false);
   }

   public void end() {
      ETFState.popRenderLayerModifyState();
   }

   public ResourceLocation getBaseTexture(ResourceLocation vanilla) {
      if (ETF.config().getConfig().enableArmorAndTrims) {
         this.texture = ETFManager.getInstance().getETFTextureNoVariation(vanilla);
         if (this.texture != null) {
            return this.texture.getTextureIdentifier(null);
         }
      }

      return vanilla;
   }

   public void renderBaseEmissive(PoseStack matrices, URenderTypeToVertexConsumer vertexConsumers, Model model, float red, float green, float blue) {
      if (this.texture != null && ETF.config().getConfig().canDoEmissiveTextures()) {
         ResourceLocation emissive = this.texture.getEmissiveIdentifierOfCurrentState();
         if (emissive != null) {
            VertexConsumer textureVert = vertexConsumers.getBuffer(RenderType.armorCutoutNoCull(emissive));
            ETFState.startSpecialRenderOverlayPhase();
            if (ETF.IRIS_DETECTED) {
               matrices.scale(1.001F, 1.001F, 1.001F);
            }

            model.renderToBuffer(matrices, textureVert, 15728882, OverlayTexture.NO_OVERLAY);
            ETFState.startSpecialRenderOverlayPhase();
         }
      }
   }

   public void renderTrimEmissive(PoseStack matrices, URenderTypeToVertexConsumer vertexConsumers, Model model) {
      if (this.trimTexture != null && ETF.config().getConfig().canDoEmissiveTextures()) {
         ResourceLocation emissive = this.trimTexture.getEmissiveIdentifierOfCurrentState();
         if (emissive != null) {
            VertexConsumer textureVert = vertexConsumers.getBuffer(RenderType.armorCutoutNoCull(emissive));
            ETFState.startSpecialRenderOverlayPhase();
            if (ETF.IRIS_DETECTED) {
               matrices.scale(1.001F, 1.001F, 1.001F);
            }

            model.renderToBuffer(matrices, textureVert, 15728882, OverlayTexture.NO_OVERLAY);
            ETFState.endSpecialRenderOverlayPhase();
         }
      }
   }

   public void setTrim(Holder<ArmorMaterial> armorMaterial, ArmorTrim trim, boolean leggings) {
      if (ETF.config().getConfig().enableArmorAndTrims) {
         ResourceLocation trimBaseId = leggings ? trim.innerTexture(armorMaterial) : trim.outerTexture(armorMaterial);
         ResourceLocation trimMaterialIdentifier = ETFUtils2.res(trimBaseId.getNamespace(), "textures/" + trimBaseId.getPath() + ".png");
         this.trimTexture = ETFManager.getInstance().getETFTextureNoVariation(trimMaterialIdentifier);
      }
   }
}
