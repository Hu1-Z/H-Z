package com.raiiiden.packengine.client.geo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.raiiiden.packengine.engine.anim.AnimInstance;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoCube;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoQuad;
import net.minecraft.util.FastColor.ARGB32;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class GeoMeshRenderer {
   public static final int VISIBLE = 0;
   public static final int HIDE_CUBES = 1;
   public static final int HIDE_CHILDREN = 2;
   public static final int HIDE = 3;
   private static final Vector3f NORMAL = new Vector3f();
   private static final Vector4f POSITION = new Vector4f();
   private static final Quaternionf ROTATION = new Quaternionf();

   private GeoMeshRenderer() {
   }

   public static void render(
      GeoModel model,
      @Nullable BonePose pose,
      PoseStack stack,
      VertexConsumer buffer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha,
      @Nullable GeoMeshRenderer.BoneHook hook
   ) {
      for (int root : model.roots()) {
         renderBone(model, root, pose, stack, buffer, light, overlay, red, green, blue, alpha, hook);
      }
   }

   public static void render(
      GeoModel model,
      @Nullable AnimInstance pose,
      PoseStack stack,
      VertexConsumer buffer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha,
      @Nullable GeoMeshRenderer.BoneHook hook
   ) {
      render(model, (BonePose)pose, stack, buffer, light, overlay, red, green, blue, alpha, hook);
   }

   private static void renderBone(
      GeoModel model,
      int index,
      @Nullable BonePose pose,
      PoseStack stack,
      VertexConsumer buffer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha,
      @Nullable GeoMeshRenderer.BoneHook hook
   ) {
      GeoBone bone = model.bone(index);
      stack.pushPose();
      prepMatrixForBone(stack, bone, pose);
      int flags = hook != null ? hook.bone(model, index, stack) : (bone.neverRender ? 1 : 0);
      if ((flags & 1) == 0) {
         for (GeoCube cube : bone.cubes) {
            stack.pushPose();
            renderCube(stack, cube, buffer, light, overlay, red, green, blue, alpha);
            stack.popPose();
         }
      }

      if ((flags & 2) == 0) {
         int i = 0;

         for (int n = bone.childCount(); i < n; i++) {
            renderBone(model, bone.child(i), pose, stack, buffer, light, overlay, red, green, blue, alpha, hook);
         }
      }

      stack.popPose();
   }

   public static void prepMatrixForBone(PoseStack stack, GeoBone bone, @Nullable AnimInstance pose) {
      prepMatrixForBone(stack, bone, (BonePose)pose);
   }

   public static void prepMatrixForBone(PoseStack stack, GeoBone bone, @Nullable BonePose pose) {
      int i = bone.index;
      float posX = pose == null ? 0.0F : pose.posX(i);
      float posY = pose == null ? 0.0F : pose.posY(i);
      float posZ = pose == null ? 0.0F : pose.posZ(i);
      float rotX = pose == null ? bone.rotX : pose.rotX(i);
      float rotY = pose == null ? bone.rotY : pose.rotY(i);
      float rotZ = pose == null ? bone.rotZ : pose.rotZ(i);
      float scaleX = pose == null ? 1.0F : pose.scaleX(i);
      float scaleY = pose == null ? 1.0F : pose.scaleY(i);
      float scaleZ = pose == null ? 1.0F : pose.scaleZ(i);
      stack.translate(-posX / 16.0F, posY / 16.0F, posZ / 16.0F);
      stack.translate(bone.pivotX / 16.0F, bone.pivotY / 16.0F, bone.pivotZ / 16.0F);
      if (rotZ != 0.0F) {
         stack.mulPose(Axis.ZP.rotation(rotZ));
      }

      if (rotY != 0.0F) {
         stack.mulPose(Axis.YP.rotation(rotY));
      }

      if (rotX != 0.0F) {
         stack.mulPose(Axis.XP.rotation(rotX));
      }

      stack.scale(scaleX, scaleY, scaleZ);
      stack.translate(-bone.pivotX / 16.0F, -bone.pivotY / 16.0F, -bone.pivotZ / 16.0F);
   }

   private static void renderCube(PoseStack stack, GeoCube cube, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
      stack.translate(cube.pivotX / 16.0, cube.pivotY / 16.0, cube.pivotZ / 16.0);
      stack.mulPose(ROTATION.rotationXYZ(0.0F, 0.0F, cube.rotZ));
      stack.mulPose(ROTATION.rotationXYZ(0.0F, cube.rotY, 0.0F));
      stack.mulPose(ROTATION.rotationXYZ(cube.rotX, 0.0F, 0.0F));
      stack.translate(-cube.pivotX / 16.0, -cube.pivotY / 16.0, -cube.pivotZ / 16.0);
      Matrix3f normalMatrix = stack.last().normal();
      Matrix4f poseMatrix = stack.last().pose();
      boolean flatX = cube.sizeX == 0.0;
      boolean flatY = cube.sizeY == 0.0;
      boolean flatZ = cube.sizeZ == 0.0;
      int color = ARGB32.colorFromFloat(alpha, red, green, blue);

      for (GeoQuad quad : cube.quads) {
         if (quad != null) {
            Vector3f normal = normalMatrix.transform(quad.normalX, quad.normalY, quad.normalZ, NORMAL);
            if (normal.x < 0.0F && (flatY || flatZ)) {
               normal.x = -normal.x;
            }

            if (normal.y < 0.0F && (flatX || flatZ)) {
               normal.y = -normal.y;
            }

            if (normal.z < 0.0F && (flatX || flatY)) {
               normal.z = -normal.z;
            }

            float[] positions = quad.positions;
            float[] uvs = quad.uvs;

            for (int v = 0; v < 4; v++) {
               Vector4f p = poseMatrix.transform(positions[v * 3], positions[v * 3 + 1], positions[v * 3 + 2], 1.0F, POSITION);
               buffer.addVertex(p.x, p.y, p.z, color, uvs[v * 2], uvs[v * 2 + 1], overlay, light, normal.x, normal.y, normal.z);
            }
         }
      }
   }

   @FunctionalInterface
   public interface BoneHook {
      int bone(GeoModel var1, int var2, PoseStack var3);
   }
}
