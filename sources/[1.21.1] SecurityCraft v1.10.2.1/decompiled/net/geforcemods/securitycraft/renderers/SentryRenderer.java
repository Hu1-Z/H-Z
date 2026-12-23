package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.entity.sentry.Sentry;
import net.geforcemods.securitycraft.models.SentryModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class SentryRenderer extends EntityRenderer<Sentry> {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/entity/sentry.png");
   private final SentryModel model;

   public SentryRenderer(Context ctx) {
      super(ctx);
      this.model = new SentryModel(ctx.bakeLayer(ClientHandler.SENTRY_LOCATION));
   }

   public void render(Sentry entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int packedLight) {
      VertexConsumer builder = buffer.getBuffer(RenderType.entitySolid(this.getTextureLocation(entity)));
      float scale = entity.getScale();
      pose.pushPose();
      pose.scale(scale, scale, scale);
      pose.translate(0.0, 1.5, 0.0);
      pose.scale(-1.0F, -1.0F, 1.0F);
      RenderSystem._setShaderTexture(0, this.getTextureLocation(entity));
      this.model.renderBase(pose, builder, packedLight, OverlayTexture.NO_OVERLAY, -1);
      pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.getOriginalHeadRotation(), entity.getHeadRotation())));
      pose.translate(0.0F, entity.getHeadYTranslation(partialTicks), 0.0F);
      this.model.renderToBuffer(pose, builder, packedLight, OverlayTexture.NO_OVERLAY, -1);
      pose.popPose();
   }

   public ResourceLocation getTextureLocation(Sentry entity) {
      return TEXTURE;
   }
}
