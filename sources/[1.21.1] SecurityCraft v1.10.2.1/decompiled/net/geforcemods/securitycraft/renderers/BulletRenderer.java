package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.entity.sentry.Bullet;
import net.geforcemods.securitycraft.models.BulletModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class BulletRenderer extends EntityRenderer<Bullet> {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/entity/bullet.png");
   private final BulletModel model;

   public BulletRenderer(Context ctx) {
      super(ctx);
      this.model = new BulletModel(ctx.bakeLayer(ClientHandler.BULLET_LOCATION));
   }

   public void render(Bullet entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int packedLight) {
      pose.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
      this.model.renderToBuffer(pose, buffer.getBuffer(RenderType.entitySolid(this.getTextureLocation(entity))), packedLight, OverlayTexture.NO_OVERLAY, -1);
   }

   public ResourceLocation getTextureLocation(Bullet entity) {
      return TEXTURE;
   }
}
