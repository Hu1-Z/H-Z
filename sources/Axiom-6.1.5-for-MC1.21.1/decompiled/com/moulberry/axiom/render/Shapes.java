package com.moulberry.axiom.render;

import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.utils.RenderHelper;
import net.minecraft.class_243;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_287;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix4f;

public class Shapes {
   public static void blockOutline(class_4588 bufferBuilder, class_265 voxelShape, int colour) {
      blockOutline(bufferBuilder, voxelShape, colour, 0.0, 0.0, 0.0);
   }

   public static void blockOutline(class_4588 bufferBuilder, class_265 voxelShape, int colour, double offsetX, double offsetY, double offsetZ) {
      if (voxelShape.method_1110()) {
         voxelShape = class_259.method_1077();
      }

      voxelShape.method_1104(
         (x1, y1, z1, x2, y2, z2) -> {
            float dx = (float)(x2 - x1);
            float dy = (float)(y2 - y1);
            float dz = (float)(z2 - z1);
            float invLength = (float)(1.0 / Math.sqrt(dx * dx + dy * dy + dz * dz));
            dx *= invLength;
            dy *= invLength;
            dz *= invLength;
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912((float)(x1 + offsetX), (float)(y1 + offsetY), (float)(z1 + offsetZ)).method_39415(colour).method_22914(dx, dy, dz),
               RenderHelper.baseLineWidth
            );
            VersionUtilsClient.legacySetLineWidthIgnored(
               bufferBuilder.method_22912((float)(x2 + offsetX), (float)(y2 + offsetY), (float)(z2 + offsetZ)).method_39415(colour).method_22914(dx, dy, dz),
               RenderHelper.baseLineWidth
            );
         }
      );
   }

   public static void shadedBox(class_4588 bufferBuilder, float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
      shadedBox(bufferBuilder, minX, minY, minZ, maxX, maxY, maxZ, -1);
   }

   public static void shadedBox(class_4588 bufferBuilder, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int colour) {
      float alpha = (colour >> 24 & 0xFF) / 255.0F;
      float red = (colour >> 16 & 0xFF) / 255.0F;
      float green = (colour >> 8 & 0xFF) / 255.0F;
      float blue = (colour & 0xFF) / 255.0F;
      float XF = 0.7F;
      float YPF = 1.0F;
      float YNF = 0.6F;
      float ZF = 0.87F;
      bufferBuilder.method_22912(minX, minY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, maxY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, maxY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, maxY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, minY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, minY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, maxY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, maxY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, maxY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, minY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, minY, minZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(maxX, minY, maxZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(maxX, minY, maxZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(minX, maxY, maxZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(maxX, maxY, minZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(maxX, maxY, maxZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
   }

   public static void shadedBoxTriangles(class_287 bufferBuilder, Matrix4f matrix4f, float sizeX, float sizeY, float sizeZ, int colour) {
      float alpha = (colour >> 24 & 0xFF) / 255.0F;
      float red = (colour >> 16 & 0xFF) / 255.0F;
      float green = (colour >> 8 & 0xFF) / 255.0F;
      float blue = (colour & 0xFF) / 255.0F;
      float XF = 0.7F;
      float YPF = 1.0F;
      float YNF = 0.6F;
      float ZF = 0.87F;
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, 0.0F).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, sizeZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, 0.0F).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, sizeZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, 0.0F).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, sizeZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, sizeZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, sizeZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, sizeZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, sizeZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, sizeZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, sizeZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, sizeZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, 0.0F).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, sizeZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, 0.0F).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, sizeZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, 0.0F).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, 0.0F).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, 0.0F).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, 0.0F).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, 0.0F).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, 0.0F).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, 0.0F).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, 0.0F).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, 0.0F).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, sizeZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, sizeZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, sizeZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, 0.0F, 0.0F).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, 0.0F).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, sizeZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, 0.0F).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, sizeZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22918(matrix4f, sizeX, sizeY, 0.0F).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22918(matrix4f, 0.0F, sizeY, sizeZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
   }

   public static void shadedBoxTriangles(class_4588 bufferBuilder, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int colour) {
      float alpha = (colour >> 24 & 0xFF) / 255.0F;
      float red = (colour >> 16 & 0xFF) / 255.0F;
      float green = (colour >> 8 & 0xFF) / 255.0F;
      float blue = (colour & 0xFF) / 255.0F;
      float XF = 0.7F;
      float YPF = 1.0F;
      float YNF = 0.6F;
      float ZF = 0.87F;
      bufferBuilder.method_22912(minX, minY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, maxY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(minX, maxY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, maxY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, minY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, maxY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, minY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, maxY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, maxY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, maxY, maxZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.7F, green * 0.7F, blue * 0.7F, alpha);
      bufferBuilder.method_22912(maxX, maxY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, minY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.87F, green * 0.87F, blue * 0.87F, alpha);
      bufferBuilder.method_22912(minX, minY, minZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(maxX, minY, maxZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(minX, minY, maxZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(maxX, minY, minZ).method_22915(red * 0.6F, green * 0.6F, blue * 0.6F, alpha);
      bufferBuilder.method_22912(minX, maxY, minZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(minX, maxY, maxZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(maxX, maxY, minZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(maxX, maxY, maxZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(maxX, maxY, minZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
      bufferBuilder.method_22912(minX, maxY, maxZ).method_22915(red * 1.0F, green * 1.0F, blue * 1.0F, alpha);
   }

   public static void lineBox(
      class_4587 poseStack,
      class_4588 vertexConsumer,
      float minX,
      float minY,
      float minZ,
      float maxX,
      float maxY,
      float maxZ,
      float red,
      float green,
      float blue,
      float alpha,
      float xAxisRed,
      float yAxisGreen,
      float zAxisBlue,
      float lineWidth
   ) {
      class_4665 pose = poseStack.method_23760();
      Matrix4f matrix4f = pose.method_23761();
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, minY, minZ).method_22915(red, yAxisGreen, zAxisBlue, alpha).method_60831(pose, 1.0F, 0.0F, 0.0F),
         lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, minY, minZ).method_22915(red, yAxisGreen, zAxisBlue, alpha).method_60831(pose, 1.0F, 0.0F, 0.0F),
         lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, minY, minZ).method_22915(xAxisRed, green, zAxisBlue, alpha).method_60831(pose, 0.0F, 1.0F, 0.0F),
         lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, maxY, minZ).method_22915(xAxisRed, green, zAxisBlue, alpha).method_60831(pose, 0.0F, 1.0F, 0.0F),
         lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, minY, minZ).method_22915(xAxisRed, yAxisGreen, blue, alpha).method_60831(pose, 0.0F, 0.0F, 1.0F),
         lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, minY, maxZ).method_22915(xAxisRed, yAxisGreen, blue, alpha).method_60831(pose, 0.0F, 0.0F, 1.0F),
         lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, minY, minZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, maxY, minZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, maxY, minZ).method_22915(red, green, blue, alpha).method_60831(pose, -1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, maxY, minZ).method_22915(red, green, blue, alpha).method_60831(pose, -1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, maxY, minZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, maxY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, maxY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, -1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, minY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, -1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, minY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, minY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, minY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 0.0F, -1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, minY, minZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 0.0F, -1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, minX, maxY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, maxY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, minY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, maxY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, maxY, minZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22918(matrix4f, maxX, maxY, maxZ).method_22915(red, green, blue, alpha).method_60831(pose, 0.0F, 0.0F, 1.0F), lineWidth
      );
   }

   public static void lineBox(class_4588 vertexConsumer, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float lineWidth) {
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(-1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(-1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, -1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, -1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, -1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, -1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
   }

   public static void directionalLineBox(class_4588 vertexConsumer, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float lineWidth) {
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, minZ).method_22915(1.0F, 0.0F, 0.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, minZ).method_22915(1.0F, 0.0F, 0.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, minZ).method_22915(0.0F, 1.0F, 0.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, minZ).method_22915(0.0F, 1.0F, 0.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, minZ).method_22915(0.0F, 0.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, maxZ).method_22915(0.0F, 0.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(-1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(-1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, -1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, -1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, -1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, -1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(minX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(1.0F, 0.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, minY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 1.0F, 0.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, minZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         vertexConsumer.method_22912(maxX, maxY, maxZ).method_22915(1.0F, 1.0F, 1.0F, 1.0F).method_22914(0.0F, 0.0F, 1.0F), lineWidth
      );
   }

   public static void line(class_4588 bufferBuilder, class_4665 pose, class_243 from, class_243 to) {
      line(
         bufferBuilder,
         pose,
         1.0F,
         1.0F,
         1.0F,
         (float)from.field_1352,
         (float)from.field_1351,
         (float)from.field_1350,
         (float)to.field_1352,
         (float)to.field_1351,
         (float)to.field_1350
      );
   }

   public static void line(class_4588 bufferBuilder, class_4665 pose, float red, float green, float blue, class_243 from, class_243 to) {
      line(
         bufferBuilder,
         pose,
         red,
         green,
         blue,
         (float)from.field_1352,
         (float)from.field_1351,
         (float)from.field_1350,
         (float)to.field_1352,
         (float)to.field_1351,
         (float)to.field_1350
      );
   }

   public static void line(
      class_4588 bufferBuilder, class_4665 pose, float red, float green, float blue, float fromX, float fromY, float fromZ, float toX, float toY, float toZ
   ) {
      float dx = toX - fromX;
      float dy = toY - fromY;
      float dz = toZ - fromZ;
      float distanceInv = 1.0F / (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
      dx *= distanceInv;
      dy *= distanceInv;
      dz *= distanceInv;
      Matrix4f transform = pose.method_23761();
      VersionUtilsClient.legacySetLineWidthIgnored(
         bufferBuilder.method_22918(transform, fromX, fromY, fromZ).method_22915(red, green, blue, 1.0F).method_60831(pose, dx, dy, dz),
         RenderHelper.baseLineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         bufferBuilder.method_22918(transform, toX, toY, toZ).method_22915(red, green, blue, 1.0F).method_60831(pose, dx, dy, dz), RenderHelper.baseLineWidth
      );
   }

   public static void line(class_4588 bufferBuilder, class_243 from, class_243 to) {
      line(
         bufferBuilder,
         1.0F,
         1.0F,
         1.0F,
         (float)from.field_1352,
         (float)from.field_1351,
         (float)from.field_1350,
         (float)to.field_1352,
         (float)to.field_1351,
         (float)to.field_1350
      );
   }

   public static void line(class_4588 bufferBuilder, float red, float green, float blue, class_243 from, class_243 to) {
      line(
         bufferBuilder,
         red,
         green,
         blue,
         (float)from.field_1352,
         (float)from.field_1351,
         (float)from.field_1350,
         (float)to.field_1352,
         (float)to.field_1351,
         (float)to.field_1350
      );
   }

   public static void line(class_4588 bufferBuilder, float red, float green, float blue, float fromX, float fromY, float fromZ, float toX, float toY, float toZ) {
      float dx = toX - fromX;
      float dy = toY - fromY;
      float dz = toZ - fromZ;
      float distanceInv = 1.0F / (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
      dx *= distanceInv;
      dy *= distanceInv;
      dz *= distanceInv;
      VersionUtilsClient.legacySetLineWidthIgnored(
         bufferBuilder.method_22912(fromX, fromY, fromZ).method_22915(red, green, blue, 1.0F).method_22914(dx, dy, dz), RenderHelper.baseLineWidth
      );
      VersionUtilsClient.legacySetLineWidthIgnored(
         bufferBuilder.method_22912(toX, toY, toZ).method_22915(red, green, blue, 1.0F).method_22914(dx, dy, dz), RenderHelper.baseLineWidth
      );
   }

   public static void shadedCone(class_4588 bufferBuilder, class_243 base, class_243 tip, int dir, float radius, int colour) {
      boolean invert;
      if (dir == 0) {
         invert = base.field_1352 < tip.field_1352;
      } else if (dir == 1) {
         invert = base.field_1351 < tip.field_1351;
      } else {
         invert = base.field_1350 < tip.field_1350;
      }

      shadedFan(bufferBuilder, base, tip, dir, invert, radius, colour);
      shadedFan(bufferBuilder, base, base, dir, !invert, radius, colour);
   }

   public static void shadedFan(class_4588 bufferBuilder, class_243 base, class_243 tip, int dir, boolean invert, float radius, int colour) {
      float alpha = (colour >> 24 & 0xFF) / 255.0F;
      float red = (colour >> 16 & 0xFF) / 255.0F;
      float green = (colour >> 8 & 0xFF) / 255.0F;
      float blue = (colour & 0xFF) / 255.0F;
      float XF = 0.7F;
      float YPF = 1.0F;
      float YNF = 0.6F;
      float ZF = 0.87F;
      float lastX = 0.0F * radius;
      float lastZ = 1.0F * radius;
      float lastShade = 1.0F;

      for (int i = 1; i <= 31; i++) {
         float angle = (invert ? -1 : 1) * (float)Math.toRadians(i * 12);
         float x = class_3532.method_15374(angle) * radius;
         float z = class_3532.method_15362(angle) * radius;
         class_243 normal;
         if (dir == 0) {
            class_243 one = new class_243(
               (float)base.field_1352 - tip.field_1352, (float)base.field_1351 + z - tip.field_1351, (float)base.field_1350 + x - tip.field_1350
            );
            class_243 two = new class_243(
               (float)base.field_1352 - tip.field_1352, (float)base.field_1351 + lastZ - tip.field_1351, (float)base.field_1350 + lastX - tip.field_1350
            );
            normal = one.method_1036(two).method_1029();
         } else if (dir == 1) {
            class_243 one = new class_243(
               (float)base.field_1352 + x - tip.field_1352, (float)base.field_1351 - tip.field_1351, (float)base.field_1350 + z - tip.field_1350
            );
            class_243 two = new class_243(
               (float)base.field_1352 + lastX - tip.field_1352, (float)base.field_1351 - tip.field_1351, (float)base.field_1350 + lastZ - tip.field_1350
            );
            normal = one.method_1036(two).method_1029();
         } else {
            class_243 one = new class_243(
               (float)base.field_1352 + z - tip.field_1352, (float)base.field_1351 + x - tip.field_1351, (float)base.field_1350 - tip.field_1350
            );
            class_243 two = new class_243(
               (float)base.field_1352 + lastZ - tip.field_1352, (float)base.field_1351 + lastX - tip.field_1351, (float)base.field_1350 - tip.field_1350
            );
            normal = one.method_1036(two).method_1029();
         }

         float shade = (float)(normal.field_1352 * normal.field_1352) * 0.7F;
         if (normal.field_1351 > 0.0) {
            shade += (float)(normal.field_1351 * normal.field_1351) * 1.0F;
         } else {
            shade += (float)(normal.field_1351 * normal.field_1351) * 0.6F;
         }

         shade += (float)(normal.field_1350 * normal.field_1350) * 0.87F;
         if (i > 1) {
            float avgShade = (lastShade + shade) / 2.0F;
            bufferBuilder.method_22912((float)tip.field_1352, (float)tip.field_1351, (float)tip.field_1350)
               .method_22915(red * avgShade, green * avgShade, blue * avgShade, alpha);
            if (dir == 0) {
               bufferBuilder.method_22912((float)base.field_1352, (float)base.field_1351 + z, (float)base.field_1350 + x)
                  .method_22915(red * shade, green * shade, blue * shade, alpha);
               bufferBuilder.method_22912((float)base.field_1352, (float)base.field_1351 + lastZ, (float)base.field_1350 + lastX)
                  .method_22915(red * lastShade, green * lastShade, blue * lastShade, alpha);
            } else if (dir == 1) {
               bufferBuilder.method_22912((float)base.field_1352 + x, (float)base.field_1351, (float)base.field_1350 + z)
                  .method_22915(red * shade, green * shade, blue * shade, alpha);
               bufferBuilder.method_22912((float)base.field_1352 + lastX, (float)base.field_1351, (float)base.field_1350 + lastZ)
                  .method_22915(red * lastShade, green * lastShade, blue * lastShade, alpha);
            } else {
               bufferBuilder.method_22912((float)base.field_1352 + z, (float)base.field_1351 + x, (float)base.field_1350)
                  .method_22915(red * shade, green * shade, blue * shade, alpha);
               bufferBuilder.method_22912((float)base.field_1352 + lastZ, (float)base.field_1351 + lastX, (float)base.field_1350)
                  .method_22915(red * lastShade, green * lastShade, blue * lastShade, alpha);
            }
         }

         lastShade = shade;
         lastX = x;
         lastZ = z;
      }
   }
}
