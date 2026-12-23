package dev.fieldmed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.fieldmed.Remains;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

final class RemainsRenderer extends EntityRenderer<Remains> {
   private final PlayerModel<Player> model;

   RemainsRenderer(Context var1) {
      super(var1);
      this.shadowRadius = 0.32F;
      this.model = new PlayerModel(var1.bakeLayer(ModelLayers.PLAYER), false);
   }

   public ResourceLocation getTextureLocation(Remains var1) {
      ClientPacketListener var2 = Minecraft.getInstance().getConnection();
      PlayerInfo var3 = var2 == null ? null : var2.getPlayerInfo(var1.skin());
      return (var3 == null ? DefaultPlayerSkin.get(var1.skin()) : var3.getSkin()).texture();
   }

   public void render(Remains var1, float var2, float var3, PoseStack var4, MultiBufferSource var5, int var6) {
      var4.pushPose();
      var4.mulPose(Axis.YP.rotationDegrees(180.0F - var1.getYRot()));
      if (var1.body()) {
         float var7 = Math.min(1.0F, (var1.tickCount + var3) / 11.0F);
         var4.translate(0.0, 0.27 * var7, 0.6 * var7);
         var4.mulPose(Axis.XP.rotationDegrees(-90.0F * var7 * var7));
         var4.scale(-1.0F, -1.0F, 1.0F);
         var4.translate(0.0, -1.5, 0.0);
         this.model.leftArm.zRot = -0.5F * var7;
         this.model.rightArm.zRot = 0.78F * var7;
         this.model.leftLeg.zRot = -0.2F * var7;
         this.model.rightLeg.zRot = 0.14F * var7;
         this.model.head.yRot = -0.65F * var7;
         this.model.leftSleeve.copyFrom(this.model.leftArm);
         this.model.rightSleeve.copyFrom(this.model.rightArm);
         this.model.leftPants.copyFrom(this.model.leftLeg);
         this.model.rightPants.copyFrom(this.model.rightLeg);
         this.model.hat.copyFrom(this.model.head);
         this.model.renderToBuffer(var4, var5.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(var1))), var6, OverlayTexture.NO_OVERLAY);
      } else {
         box(var4, var5, var6, 0.0F, 0.0F, 0.0F, 0.63F, 0.29F, 0.41F, false);
         box(var4, var5, var6, 0.0F, 0.29F, 0.0F, 0.54F, 0.065F, 0.34F, false);
         float[] var10;
         int var9 = (var10 = new float[]{-0.18F, 0.18F}).length;

         for (int var8 = 0; var8 < var9; var8++) {
            float var11 = var10[var8];
            box(var4, var5, var6, var11, 0.003F, 0.0F, 0.045F, 0.36F, 0.42F, true);
            box(var4, var5, var6, var11, 0.15F, 0.22F, 0.07F, 0.06F, 0.025F, false);
         }

         box(var4, var5, var6, 0.0F, 0.36F, 0.0F, 0.23F, 0.045F, 0.05F, true);
      }

      var4.popPose();
   }

   private static void box(
      PoseStack var0, MultiBufferSource var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8, boolean var9
   ) {
      var0.pushPose();
      var0.translate(var3 - var6 / 2.0F, var4, var5 - var8 / 2.0F);
      var0.scale(var6, var7, var8);
      Block var10 = var9 ? Blocks.BLACK_WOOL : Blocks.GREEN_TERRACOTTA;
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(var10.defaultBlockState(), var0, var1, var2, OverlayTexture.NO_OVERLAY);
      var0.popPose();
   }
}
