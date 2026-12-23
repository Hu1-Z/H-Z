package com.zigythebird.playeranim.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

public final class RenderUtil {
   public static void rotateMatrixAroundBone(PoseStack poseStack, PlayerAnimBone bone) {
      rotateZYX(poseStack.last(), bone.getRotZ(), bone.getRotY(), bone.getRotX());
   }

   public static void translatePartToCape(ModelPart part, PlayerAnimBone bone, PartPose initialPose) {
      part.x = bone.getPosX() + initialPose.x;
      part.y = -(bone.getPosY() + initialPose.y);
      part.z = bone.getPosZ() + initialPose.z;
      part.xRot = bone.getRotX();
      part.yRot = bone.getRotY();
      part.zRot = bone.getRotZ();
      part.xScale = bone.getScaleX();
      part.yScale = bone.getScaleY();
      part.zScale = bone.getScaleZ();
   }

   public static void translatePartToBone(ModelPart part, PlayerAnimBone bone, PartPose initialPose) {
      part.x = bone.getPosX() + initialPose.x;
      part.y = -bone.getPosY() + initialPose.y;
      part.z = bone.getPosZ() + initialPose.z;
      part.xRot = bone.getRotX();
      part.yRot = bone.getRotY() + initialPose.yRot;
      part.zRot = bone.getRotZ();
      part.xScale = bone.getScaleX();
      part.yScale = bone.getScaleY();
      part.zScale = bone.getScaleZ();
   }

   public static void translateMatrixToBone(PoseStack poseStack, PlayerAnimBone bone) {
      poseStack.translate(bone.getPosX() / 16.0F, bone.getPosY() / 16.0F, bone.getPosZ() / 16.0F);
      rotateMatrixAroundBone(poseStack, bone);
      poseStack.scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
   }

   public static PlayerAnimBone copyVanillaPart(ModelPart part, PlayerAnimBone bone) {
      PartPose initialPose = part.getInitialPose();
      bone.setPosX(part.x - initialPose.x);
      bone.setPosY(-(part.y - initialPose.y));
      bone.setPosZ(part.z - initialPose.z);
      bone.setRotX(part.xRot);
      bone.setRotY(part.yRot);
      bone.setRotZ(part.zRot);
      bone.setScaleX(part.xScale);
      bone.setScaleY(part.yScale);
      bone.setScaleZ(part.zScale);
      bone.setBend(0.0F);
      return bone;
   }

   public static void rotateZYX(Pose matrices, float angleZ, float angleY, float angleX) {
      matrices.pose().rotateZYX(angleZ, angleY, angleX);
      matrices.normal().rotateZYX(angleZ, angleY, angleX);
   }
}
