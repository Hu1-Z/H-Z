package net.mehvahdjukaar.supplementaries.client.cannon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.ModRenderTypes;
import net.mehvahdjukaar.supplementaries.common.block.cannon.BallisticTrajectory;
import net.mehvahdjukaar.supplementaries.common.block.cannon.ShootingMode;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.integration.SableCompatClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class CannonTrajectoryRenderer {
   public static void render(CannonBlockTile tile, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay, float partialTicks) {
      if (CannonController.cannon == tile) {
         if (CannonController.hit != null && CannonController.trajectory != null && CannonController.showsTrajectory) {
            Minecraft mc = Minecraft.getInstance();
            if (!mc.options.hideGui) {
               boolean rendersRed = !tile.readyToFire();
               boolean debug = PlatHelper.isDev() || !mc.showOnlyReducedInfo() && mc.getEntityRenderDispatcher().shouldRenderHitBoxes();
               Vec3 localPos = CannonController.cannon.getGlobalPosition(partialTicks);
               Quaternionf localOrientation = tile.getLocalOrientation(partialTicks);
               SableCompatClient.WorldPose world = SableCompatClient.projectOutOfSubLevel(tile, localPos, localOrientation, partialTicks);
               boolean onSubLevel = world.onSubLevel();
               float yaw = EntityAngles.fromQuaternion(world.orientation()).yawRad();
               boolean hitAir = CannonController.shootingMode == ShootingMode.STRAIGHT
                  || CannonController.trajectory.miss()
                  || mc.level.getBlockState(CannonController.trajectory.getHitPos(world.pos(), yaw)).isAir();
               Vec3 camPos = mc.gameRenderer.getMainCamera().getPosition();
               poseStack.pushPose();
               if (onSubLevel) {
                  resetPoseToWorld(poseStack, world.pos(), camPos);
               }

               poseStack.mulPose(Axis.YP.rotation(-yaw));
               renderArrows(poseStack, buffer, partialTicks, CannonController.trajectory, hitAir, rendersRed);
               poseStack.popPose();
               if (!hitAir && CannonController.hit instanceof BlockHitResult bh && bh.getDirection() == Direction.UP) {
                  poseStack.pushPose();
                  if (onSubLevel) {
                     resetPoseToWorld(poseStack, world.pos(), camPos);
                  }

                  renderTargetCircle(poseStack, buffer, rendersRed, CannonController.trajectory.getHitLocation(Vec3.ZERO, yaw), partialTicks);
                  poseStack.popPose();
               }

               if (!hitAir && debug && CannonController.hit instanceof BlockHitResult bh) {
                  poseStack.pushPose();
                  renderBlockReticule(poseStack, buffer, localPos, bh);
                  poseStack.popPose();
               }
            }
         }
      }
   }

   private static void resetPoseToWorld(PoseStack poseStack, Vec3 cannonPos, Vec3 camPos) {
      poseStack.last().pose().identity();
      poseStack.last().normal().identity();
      poseStack.translate(cannonPos.x - camPos.x, cannonPos.y - camPos.y, cannonPos.z - camPos.z);
   }

   private static void renderBlockReticule(PoseStack poseStack, MultiBufferSource buffer, Vec3 pos, BlockHitResult bh) {
      poseStack.pushPose();
      BlockPos targetPos = bh.getBlockPos();
      VertexConsumer lines = buffer.getBuffer(RenderType.lines());
      Vec3 relative = new Vec3(targetPos.getX(), targetPos.getY(), targetPos.getZ()).subtract(pos);
      AABB bb = new AABB(relative, relative.add(1.0, 1.0, 1.0)).inflate(0.01);
      LevelRenderer.renderLineBox(poseStack, lines, bb, 1.0F, 0.0F, 0.0F, 1.0F);
      poseStack.popPose();
   }

   private static void renderTargetCircle(PoseStack poseStack, MultiBufferSource buffer, boolean red, Vec3 targetPos, float partialTicks) {
      poseStack.pushPose();
      Material circleMaterial = red ? ModMaterials.CANNON_TARGET_RED_MATERIAL : ModMaterials.CANNON_TARGET_MATERIAL;
      VertexConsumer circleBuilder = circleMaterial.buffer(buffer, RenderType::entityCutout);
      poseStack.translate(targetPos.x, targetPos.y + 0.05, targetPos.z);
      poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
      int lu = 240;
      int lv = 15728640;
      VertexUtil.addQuad(circleBuilder, poseStack, -2.0F, -2.0F, 2.0F, 2.0F, lu, lv);
      poseStack.popPose();
   }

   private static void renderTargetLine(PoseStack poseStack, MultiBufferSource buffer, Vec2 target) {
      VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
      Pose pose = poseStack.last();
      consumer.addVertex(pose, 0.0F, 0.0F, 0.0F).setColor(255, 0, 0, 255).setNormal(pose, 0.0F, 1.0F, 0.0F);
      consumer.addVertex(pose, 0.0F, target.y, target.x).setColor(255, 0, 0, 255).setNormal(pose, 0.0F, 1.0F, 0.0F);
      consumer.addVertex(pose, 0.01F, target.y, target.x).setColor(255, 0, 0, 255).setNormal(pose, 0.0F, 0.0F, 1.0F);
      consumer.addVertex(pose, 0.01F, 0.0F, 0.0F).setColor(255, 0, 0, 255).setNormal(pose, 0.0F, 0.0F, 1.0F);
   }

   private static void renderArrows(
      PoseStack poseStack, MultiBufferSource buffer, float partialTicks, BallisticTrajectory trajectory, boolean hitAir, boolean red
   ) {
      float finalTime = (float)trajectory.finalTime();
      finalTime = Math.clamp(finalTime, 1.0F, 100000.0F);
      poseStack.pushPose();
      float scale = 1.0F;
      float size = 0.15625F * scale;
      VertexConsumer consumer = buffer.getBuffer(red ? ModRenderTypes.CANNON_TRAJECTORY_RED : ModRenderTypes.CANNON_TRAJECTORY);
      Matrix4f matrix = poseStack.last().pose();
      float py = 0.0F;
      float px = 0.0F;
      float scrollAmount = (float)(-(System.currentTimeMillis() % 1000L)) / 1000.0F;
      float step = finalTime / (int)finalTime;
      float maxT = finalTime + (hitAir ? 0.0F : step);

      for (float segmentTime = step; segmentTime < maxT; segmentTime += step) {
         float textureStart = scrollAmount % 1.0F;
         consumer.addVertex(matrix, -size, py, px).setColor(1.0F, 1.0F, 1.0F, 1.0F).setLight(15728880).setUv(0.0F, textureStart);
         consumer.addVertex(matrix, size, py, px).setColor(1.0F, 1.0F, 1.0F, 1.0F).setLight(15728880).setUv(0.3125F, textureStart);
         double ny = trajectory.getY(segmentTime);
         double nx = trajectory.getX(segmentTime);
         float dis = (float)Mth.length(nx - px, ny - py) / scale;
         float textEnd = textureStart + dis;
         scrollAmount += dis;
         py = (float)ny;
         px = (float)nx;
         int alpha = segmentTime + step >= maxT ? 0 : 1;
         consumer.addVertex(matrix, size, py, px).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(15728880).setUv(0.3125F, textEnd);
         consumer.addVertex(matrix, -size, py, px).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(15728880).setUv(0.0F, textEnd);
      }

      poseStack.popPose();
   }
}
