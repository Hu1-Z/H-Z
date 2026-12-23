package dev.arena.client;

import com.macatmovie.livingwind.api.ClientWindApi;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import dev.arena.FlagEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;
import org.joml.Vector3f;

final class FlagRenderer implements BlockEntityRenderer<FlagEntity> {
   private static final ResourceLocation CLOTH = ResourceLocation.parse("minecraft:textures/block/white_wool.png");
   private static final int COLUMNS = 18;
   private static boolean useWind = ModList.get().isLoaded("livingwind");
   private final BlockRenderDispatcher blocks;

   FlagRenderer(Context var1) {
      this.blocks = var1.getBlockRenderDispatcher();
   }

   public AABB getRenderBoundingBox(FlagEntity var1) {
      return new AABB(var1.getBlockPos()).expandTowards(0.0, 3.0, 0.0).inflate(3.0, 0.0, 3.0);
   }

   private static FlagRenderer.Wind sample(BlockPos var0) {
      if (useWind) {
         try {
            double var1 = var0.getX() + 0.5;
            double var3 = var0.getY() + 3.25;
            double var5 = var0.getZ() + 0.5;
            float var7 = ClientWindApi.windXAt(var1, var3, var5);
            float var8 = ClientWindApi.windZAt(var1, var3, var5);
            float var9 = ClientWindApi.strengthAt(var1, var3, var5);
            return new FlagRenderer.Wind((float)Math.atan2(var8, var7), Math.clamp(var9, 0.0F, 1.0F));
         } catch (LinkageError var10) {
            useWind = false;
            LogUtils.getLogger().warn("Living Wind API unavailable", var10);
         }
      }

      return new FlagRenderer.Wind(0.0F, 0.17F);
   }

   public void render(FlagEntity var1, float var2, PoseStack var3, MultiBufferSource var4, int var5, int var6) {
      if (var1.getLevel() != null) {
         var3.pushPose();

         for (int var7 = 1; var7 < 4; var7++) {
            var3.translate(0.0F, 1.0F, 0.0F);
            this.blocks.renderSingleBlock(var1.getBlockState(), var3, var4, var5, var6);
         }

         var3.popPose();
         var3.pushPose();
         var3.translate(0.5, 0.0, 0.5);
         FlagRenderer.Wind var16 = sample(var1.getBlockPos());
         var3.mulPose(Axis.YP.rotation(-var16.angle));

         int var8 = switch (var1.team()) {
            case 1 -> -3787734;
            case 2 -> -14129449;
            default -> -1186089;
         };
         VertexConsumer var9 = var4.getBuffer(RenderType.entityCutoutNoCull(CLOTH));
         float var10 = ((float)(var1.getLevel().getGameTime() % 24000L) + var2) * 0.21F + (var1.getBlockPos().hashCode() & 0xFF);
         Vector3f var11 = cloth(0.0F, var10, var16.speed);

         for (int var12 = 1; var12 <= 18; var12++) {
            float var13 = var12 / 18.0F;
            Vector3f var14 = cloth(var13, var10, var16.speed);
            Vector3f var15 = new Vector3f(var14.z - var11.z, 0.0F, var11.x - var14.x).normalize();
            vertex(var9, var3.last(), var11, var13 - 0.055555556F, 0, var15, var8, var5);
            vertex(var9, var3.last(), var14, var13, 0, var15, var8, var5);
            vertex(var9, var3.last(), var14, var13, 1, var15, var8, var5);
            vertex(var9, var3.last(), var11, var13 - 0.055555556F, 1, var15, var8, var5);
            var11 = var14;
         }

         var3.popPose();
      }
   }

   private static Vector3f cloth(float var0, float var1, float var2) {
      float var3 = (float)(Math.sin(9.0F * var0 - var1) + 0.28 * Math.sin(17.0F * var0 - 2.0F * var1));
      float var4 = 3.88F - var0 * var0 * (1.0F - var2) * 0.24F + var3 * 0.035F * var0 * var2;
      return new Vector3f(0.105F + var0 * (1.96F + var2 * 0.35F), var4, var3 * var2 * var0 * 0.33F);
   }

   private static void vertex(VertexConsumer var0, Pose var1, Vector3f var2, float var3, int var4, Vector3f var5, int var6, int var7) {
      var0.addVertex(var1, var2.x, var2.y - var4 * 1.42F, var2.z)
         .setColor(var6)
         .setUv(var3, var4)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(var7)
         .setNormal(var1, var5.x, var5.y, var5.z);
   }

   private record Wind(float angle, float speed) {
   }
}
