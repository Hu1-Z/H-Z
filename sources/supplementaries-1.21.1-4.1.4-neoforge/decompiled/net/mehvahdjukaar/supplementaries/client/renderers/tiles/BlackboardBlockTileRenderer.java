package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.renderers.NoiseRenderType;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BlackboardBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector2i;

public class BlackboardBlockTileRenderer implements BlockEntityRenderer<BlackboardBlockTile> {
   public static final int WIDTH = 6;
   private final Minecraft mc = Minecraft.getInstance();
   private final boolean noise = MiscUtils.getFestivity().isAprilsFool();

   public BlackboardBlockTileRenderer(Context context) {
   }

   public int getViewDistance() {
      return this.noise ? 64 : 8;
   }

   public boolean shouldRender(BlackboardBlockTile blockEntity, Vec3 cameraPos) {
      return super.shouldRender(blockEntity, cameraPos);
   }

   public void render(BlackboardBlockTile tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light, int combinedOverlayIn) {
      if (CommonConfigs.Building.BLACKBOARD_MODE.get().canManualDraw() || this.noise) {
         Direction dir = tile.getDirection();
         BlockPos pos = tile.getBlockPos();
         LOD lod = LOD.at(tile);
         if (!lod.isPlaneCulled(dir, 0.375F)) {
            if (this.noise) {
               int lu = VertexUtil.lightU(light);
               int lv = VertexUtil.lightV(light);
               Uniform intensity = ClientRegistry.NOISE_SHADER.get().getUniform("Intensity");
               if (intensity != null) {
                  intensity.set(1.0F);
               }

               poseStack.pushPose();
               poseStack.translate(0.5, 0.5, 0.5);
               poseStack.mulPose(RotHlpr.rot(dir));
               poseStack.translate(-0.5, -0.5, 0.1865);
               VertexConsumer builder = ModMaterials.BLACKBOARD_OUTLINE.buffer(bufferSource, NoiseRenderType.RENDER_TYPE);
               VertexUtil.addQuad(builder, poseStack, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, 255, 255, lu, lv);
               poseStack.popPose();
            } else {
               HitResult hit = this.mc.hitResult;
               Player player = this.mc.player;
               if (hit != null && hit.getType() == Type.BLOCK && player != null && !player.isSecondaryUseActive()) {
                  BlockHitResult blockHit = (BlockHitResult)hit;
                  if (blockHit.getBlockPos().equals(pos)
                     && tile.getDirection() == blockHit.getDirection()
                     && Utils.mayPerformBlockAction(player, pos, player.getMainHandItem())
                     && BlackboardBlock.getStackChalkColor(player.getMainHandItem()) != null) {
                     poseStack.pushPose();
                     poseStack.translate(0.5, 0.5, 0.5);
                     poseStack.mulPose(RotHlpr.rot(dir));
                     poseStack.translate(-0.5, -0.5, 0.1865);
                     int lu = VertexUtil.lightU(light);
                     int lv = VertexUtil.lightV(light);
                     Vector2i pair = BlackboardBlock.getHitSubPixel(blockHit);
                     float p = 0.0625F;
                     float x = pair.x() * p;
                     float y = pair.y() * p;
                     VertexConsumer builder = ModMaterials.BLACKBOARD_OUTLINE.buffer(bufferSource, RenderType::entityCutout);
                     poseStack.translate(1.0F - x - p, 1.0F - y - p, 0.0F);
                     VertexUtil.addQuad(builder, poseStack, 0.0F, 0.0F, p, p, lu, lv);
                     poseStack.popPose();
                  }
               }
            }
         }
      }
   }
}
