package com.raiiiden.packengine.client.hands;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class WorldHands {
   private WorldHands() {
   }

   public static void draw(PoseStack pose, MultiBufferSource buffers, AbstractClientPlayer player, WorldArm arm, Vec3 origin, int light) {
      draw(pose, buffers, player, arm.at().subtract(origin), arm.basis(), arm.length(), arm.left(), 1.0F, light);
   }

   public static void draw(
      PoseStack pose, MultiBufferSource buffers, AbstractClientPlayer player, Vec3 offset, Matrix3f basis, float length, boolean left, float stretch, int light
   ) {
      pose.pushPose();
      frame(pose, offset, basis);
      pose.scale(1.0F, length, 1.0F);
      PlayerArms.draw(pose, buffers, player, left, stretch, light);
      pose.popPose();
   }

   public static void frame(PoseStack pose, Vec3 offset, Matrix3f basis) {
      pose.translate(offset.x, offset.y, offset.z);
      pose.last().pose().mul(new Matrix4f().set(basis));
      pose.last().normal().mul(basis);
   }
}
