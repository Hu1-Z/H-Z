package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil.RenderProperties;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SignPostBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

public class SignPostBlockTileRenderer implements BlockEntityRenderer<SignPostBlockTile> {
   public static final Map<WoodType, BakedModel> MODELS = new IdentityHashMap<>();
   private static ModelBlockRenderer renderer;
   private final Font font;

   public SignPostBlockTileRenderer(Context context) {
      this.font = context.getFont();
      ModelManager manager = Minecraft.getInstance().getModelManager();
      MODELS.clear();

      for (Entry<WoodType, ModelResourceLocation> e : ClientRegistry.WAY_SIGN_MODELS.get().entrySet()) {
         MODELS.put(e.getKey(), ClientHelper.getModel(manager, e.getValue()));
      }

      renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
   }

   public static void renderSigns(
      PoseStack poseStack,
      VertexConsumer builder,
      int combinedLightIn,
      int combinedOverlayIn,
      SignPostBlockTile.Sign signUp,
      SignPostBlockTile.Sign signDown,
      Float zOffset
   ) {
      boolean up = signUp.active();
      boolean down = signDown.active();
      if (up || down) {
         poseStack.pushPose();
         if (down) {
            renderSign(poseStack, builder, combinedLightIn, combinedOverlayIn, signDown, zOffset);
         }

         if (up) {
            poseStack.translate(0.0, 0.5, 0.0);
            renderSign(poseStack, builder, combinedLightIn, combinedOverlayIn, signUp, zOffset);
         }

         poseStack.popPose();
      }
   }

   public static void renderSign(PoseStack posestack, VertexConsumer builder, int light, int overlay, SignPostBlockTile.Sign sign, Float zOffset) {
      posestack.pushPose();
      boolean left = sign.left();
      posestack.translate(0.5, 0.5, 0.5);
      posestack.mulPose(Axis.YP.rotationDegrees(sign.yaw() - 90.0F));
      float z = -0.625F;
      if (zOffset != null) {
         z += zOffset;
      }

      posestack.translate(0.0F, 0.0F, z);
      if (!left) {
         posestack.mulPose(RotHlpr.YN180);
         posestack.translate(0.0, 0.0, -0.3125);
      }

      posestack.translate(-0.5, -0.5, -0.25);
      renderer.renderModel(posestack.last(), builder, null, MODELS.get(sign.woodType()), 1.0F, 1.0F, 1.0F, light, overlay);
      posestack.popPose();
   }

   public AABB getRenderBoundingBox(SignPostBlockTile tile) {
      return new AABB(tile.getBlockPos()).inflate(0.1);
   }

   public int getViewDistance() {
      return 32;
   }

   public void render(SignPostBlockTile tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
      SignPostBlockTile.Sign signUp = tile.getSignUp();
      SignPostBlockTile.Sign signDown = tile.getSignDown();
      boolean up = signUp.active();
      boolean down = signDown.active();
      if (up || down) {
         LOD lod = LOD.at(tile);
         if (!lod.isNear()) {
            return;
         }

         poseStack.pushPose();
         poseStack.translate(0.5, 0.5, 0.5);
         float offset = tile.getOffset() - 0.5F + 0.0625F;
         if (up && !lod.isPlaneCulled(signUp.getNormal(), offset, 0.0F)) {
            Vector3f v = new Vector3f(1.0F, 0.0F, 0.0F);
            v.rotateY(signUp.yaw() * (float) (Math.PI / 180.0));
            RenderProperties textProperties = tile.getTextHolder(0).computeRenderProperties(combinedLightIn, v, lod::isVeryNear);
            this.renderSignText(tile, poseStack, bufferIn, signUp, textProperties, 0);
         }

         if (down && !lod.isPlaneCulled(signDown.getNormal(), offset, 0.0F)) {
            Vector3f normalVector = new Vector3f(1.0F, 0.0F, 0.0F);
            normalVector.rotateY(signUp.yaw() * (float) (Math.PI / 180.0));
            RenderProperties textProperties = tile.getTextHolder(1).computeRenderProperties(combinedLightIn, normalVector, lod::isVeryNear);
            poseStack.translate(0.0, -0.5, 0.0);
            this.renderSignText(tile, poseStack, bufferIn, signDown, textProperties, 1);
         }

         poseStack.popPose();
      }
   }

   private void renderSignText(
      SignPostBlockTile tile, PoseStack matrixStackIn, MultiBufferSource bufferIn, SignPostBlockTile.Sign sign, RenderProperties textProperties, int line
   ) {
      matrixStackIn.pushPose();
      boolean left = sign.left();
      int o = left ? 1 : -1;
      matrixStackIn.mulPose(Axis.YP.rotationDegrees(sign.yaw() - 90.0F));
      float zOffset = tile.getOffset() - 0.5F + 0.0625F;
      matrixStackIn.translate(-0.03125 * o, 0.28125, zOffset + 0.005);
      matrixStackIn.scale(0.010416667F, -0.010416667F, 0.010416667F);
      TextUtil.renderLine(tile.getTextHolder(line).getRenderMessages(0, this.font), this.font, -4.0F, matrixStackIn, bufferIn, textProperties);
      matrixStackIn.popPose();
   }
}
