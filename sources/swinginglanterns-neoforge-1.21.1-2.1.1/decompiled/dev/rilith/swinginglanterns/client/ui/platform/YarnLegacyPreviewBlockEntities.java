package dev.rilith.swinginglanterns.client.ui.platform;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewBlock;
import dev.rilith.swinginglanterns.mixin.client.BlockEntityRenderDispatcherAccessor;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BellRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class YarnLegacyPreviewBlockEntities {
   private static final float SIGN_TEXT_SCALE = 0.0140625F;
   private static final float SIGN_LINE_Y = -9.0F;
   private static final int SIGN_LINE_WIDTH = 60;
   private static final int SIGN_TEXT_COLOR = -16777216;
   private ModelPart bellBody;
   private YarnLegacyPreviewSign sign;

   public void renderBell(Pose entry, MultiBufferSource consumers, int light) {
      ModelPart body = this.bellBody;
      if (body == null) {
         body = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.BELL).getChild("bell_body");
         this.bellBody = body;
      }

      VertexConsumer consumer = BellRenderer.BELL_RESOURCE_LOCATION.buffer(consumers, RenderType::entitySolid);
      body.render(copyOf(entry), consumer, light, OverlayTexture.NO_OVERLAY);
   }

   public void renderSign(Pose entry, MultiBufferSource consumers, int light, String line) {
      BlockEntity entity = this.sign(line);
      Map<BlockEntityType<?>, BlockEntityRenderer<?>> renderers = ((BlockEntityRenderDispatcherAccessor)Minecraft.getInstance()
            .getBlockEntityRenderDispatcher())
         .swinginglanterns$renderers();
      BlockEntityRenderer renderer = renderers != null ? renderers.get(entity.getType()) : null;
      if (renderer == null) {
         throw new IllegalStateException("no block entity renderer for " + entity.getType());
      }

      renderer.render(entity, 0.0F, copyOf(entry), consumers, light, OverlayTexture.NO_OVERLAY);
   }

   public void renderSignText(Pose entry, MultiBufferSource consumers, int light, String line) {
      Font font = Minecraft.getInstance().font;
      String text = line != null ? font.plainSubstrByWidth(line, 60) : "";
      if (!text.isEmpty()) {
         float x = -font.width(text) / 2;
         PoseStack own = copyOf(entry);
         own.translate(0.5F, 0.9375F, 0.5F);
         own.translate(0.0F, -0.3125F, 0.0F);

         for (int face = 0; face < 2; face++) {
            own.pushPose();
            if (face == 1) {
               own.mulPose(Axis.YP.rotationDegrees(180.0F));
            }

            own.translate(0.0, -0.32, 0.073);
            own.scale(0.0140625F, -0.0140625F, 0.0140625F);
            font.drawInBatch(text, x, -9.0F, -16777216, false, own.last().pose(), consumers, DisplayMode.POLYGON_OFFSET, 0, light);
            own.popPose();
         }
      }
   }

   private static PoseStack copyOf(Pose entry) {
      PoseStack own = new PoseStack();
      own.last().pose().set(entry.pose());
      own.last().normal().set(entry.normal());
      return own;
   }

   private BlockEntity sign(String line) {
      YarnLegacyPreviewSign made = this.sign;
      if (made == null) {
         BlockState state = YarnLegacyPreviewStates.state(PreviewBlock.SIGN_BER);
         if (state == null) {
            throw new IllegalStateException("no preview state for " + PreviewBlock.SIGN_BER);
         }

         made = new YarnLegacyPreviewSign(state);
         this.sign = made;
      }

      made.setLine(line);
      return made;
   }
}
