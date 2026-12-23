package com.concorddeco.client.wire;

import com.concorddeco.block.entity.WirePostBlockEntity;
import com.concorddeco.platform.Ids;
import com.concorddeco.wire.Wire;
import com.concorddeco.wire.WireLink;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class WireRenderer implements BlockEntityRenderer<WirePostBlockEntity> {
   private static final double TILE = 0.75;
   private static final double HALF_WIDTH = 0.375;
   private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
   private static final int FLAT_SHADE = 170;
   private static final ResourceLocation[] TEXTURES = new ResourceLocation[5];

   public AABB getRenderBoundingBox(WirePostBlockEntity entity) {
      return entity.renderBounds();
   }

   public static RenderType renderType(int pattern) {
      return RenderType.entityCutoutNoCull(TEXTURES[Math.floorMod(pattern, 5)]);
   }

   public void render(WirePostBlockEntity post, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      Level level = post.getLevel();
      if (level != null) {
         BlockPos origin = post.getBlockPos();
         Vec3 base = Vec3.atLowerCornerOf(origin);
         ToIntFunction<Vec3> lightAt = point -> LevelRenderer.getLightColor(level, BlockPos.containing(base.add(point)));

         for (WireLink link : post.ownedLinks()) {
            Vec3 a = Wire.anchor(level, origin, link.here()).subtract(base);
            Vec3 b = Wire.anchor(level, link.other(), link.there()).subtract(base);
            strand(pose, buffers.getBuffer(renderType(link.pattern())), a, b, lightAt, 1.0F);
         }
      }
   }

   public boolean shouldRenderOffScreen(WirePostBlockEntity post) {
      return true;
   }

   public int getViewDistance() {
      return 96;
   }

   public static void strand(PoseStack pose, VertexConsumer out, Vec3 a, Vec3 b, ToIntFunction<Vec3> light, float shown) {
      List<Vec3> curve = Wire.curve(a, b);
      int segments = curve.size() - 1;
      double end = shown * segments;
      Matrix4f matrix = pose.last().pose();
      Pose normals = pose.last();
      double u = 0.0;

      for (int i = 0; i < segments && i < end; i++) {
         Vec3 p0 = curve.get(i);
         Vec3 p1 = curve.get(i + 1);
         if (end - i < 1.0) {
            p1 = p0.lerp(p1, end - i);
         }

         Vec3 along = p1.subtract(p0);
         double length = along.length();
         if (!(length < 1.0E-5)) {
            Vec3 direction = along.scale(1.0 / length);
            Vec3 side = direction.cross(UP);
            side = side.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
            Vec3 up = side.cross(direction).normalize();
            double u1 = u + length / 0.75;
            int l0 = light.applyAsInt(p0);
            int l1 = light.applyAsInt(p1);
            ribbon(out, matrix, normals, p0, p1, up.scale(0.375), side, u, u1, l0, l1, 255);
            ribbon(out, matrix, normals, p0, p1, side.scale(0.375), up, u, u1, l0, l1, 170);
            u = u1;
         }
      }
   }

   private static void ribbon(
      VertexConsumer out, Matrix4f matrix, Pose normals, Vec3 p0, Vec3 p1, Vec3 half, Vec3 normal, double u0, double u1, int l0, int l1, int shade
   ) {
      vertex(out, matrix, normals, p0.subtract(half), u0, 1.0, l0, normal, shade);
      vertex(out, matrix, normals, p0.add(half), u0, 0.0, l0, normal, shade);
      vertex(out, matrix, normals, p1.add(half), u1, 0.0, l1, normal, shade);
      vertex(out, matrix, normals, p1.subtract(half), u1, 1.0, l1, normal, shade);
   }

   private static void vertex(VertexConsumer out, Matrix4f matrix, Pose normals, Vec3 p, double u, double v, int light, Vec3 normal, int shade) {
      out.addVertex(matrix, (float)p.x, (float)p.y, (float)p.z)
         .setColor(shade, shade, shade, 255)
         .setUv((float)u, (float)v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(normals, (float)normal.x, (float)normal.y, (float)normal.z);
   }

   static {
      for (int i = 0; i < 5; i++) {
         TEXTURES[i] = Ids.of("concord_deco", "textures/block/fortifications/barbed_wire_" + i + ".png");
      }
   }
}
