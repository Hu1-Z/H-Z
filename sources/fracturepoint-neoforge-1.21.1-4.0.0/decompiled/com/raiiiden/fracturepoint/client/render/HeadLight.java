package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.packengine.client.armor.ArmorBonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoCube;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoQuad;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class HeadLight {
   private static final float RADIUS = 0.19F;
   private static final float FRONT = 0.3F;
   private static final float BEHIND = 0.3F;
   private static final float WASH = 0.25F;
   private static final ResourceLocation WHITE = FracturePoint.id("textures/misc/lens_glow.png");

   private HeadLight() {
   }

   static void draw(
      GeoModel model,
      ResourceLocation texture,
      Map<String, ArmorBonePose> poses,
      Set<String> skip,
      List<float[]> lights,
      int rgb,
      float strength,
      MultiBufferSource buffers
   ) {
      if (!lights.isEmpty()) {
         VertexConsumer buffer = buffers.getBuffer(BacklightType.onModel(texture));
         List<float[]> washed = new ArrayList<>();
         float r = (rgb >> 16 & 0xFF) / 255.0F * strength;
         float g = (rgb >> 8 & 0xFF) / 255.0F * strength;
         float b = (rgb & 0xFF) / 255.0F * strength;
         float wr = r * 0.25F;
         float wg = g * 0.25F;
         float wb = b * 0.25F;
         Vector3f point = new Vector3f();
         Vector3f normal = new Vector3f();
         float[] lit = new float[4];
         float[] corners = new float[12];

         for (ArmorBonePose pose : poses.values()) {
            GeoBone bone = pose.bone();
            if (!bone.neverRender && !under(model, bone, skip)) {
               for (GeoCube cube : bone.cubes) {
                  Matrix4f matrix = new Matrix4f(pose.pose())
                     .translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F)
                     .rotateZ(cube.rotZ)
                     .rotateY(cube.rotY)
                     .rotateX(cube.rotX)
                     .translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);
                  Matrix3f normals = new Matrix3f(pose.normal()).rotateZ(cube.rotZ).rotateY(cube.rotY).rotateX(cube.rotX);
                  boolean flatX = cube.sizeX == 0.0;
                  boolean flatY = cube.sizeY == 0.0;
                  boolean flatZ = cube.sizeZ == 0.0;

                  for (GeoQuad quad : cube.quads) {
                     if (quad != null && quad.positions.length >= 12) {
                        normals.transform(quad.normalX, quad.normalY, quad.normalZ, normal);
                        if (normal.x < 0.0F && (flatY || flatZ)) {
                           normal.x = -normal.x;
                        }

                        if (normal.y < 0.0F && (flatX || flatZ)) {
                           normal.y = -normal.y;
                        }

                        if (normal.z < 0.0F && (flatX || flatY)) {
                           normal.z = -normal.z;
                        }

                        if (!(normal.lengthSquared() < 1.0E-8F)) {
                           normal.normalize();
                           float most = 0.0F;

                           for (int v = 0; v < 4; v++) {
                              matrix.transformPosition(quad.positions[v * 3], quad.positions[v * 3 + 1], quad.positions[v * 3 + 2], point);
                              corners[v * 3] = point.x;
                              corners[v * 3 + 1] = point.y;
                              corners[v * 3 + 2] = point.z;
                              lit[v] = light(point, normal, lights);
                              most = Math.max(most, lit[v]);
                           }

                           if (!(most < 0.01F)) {
                              boolean solid = TextureAlpha.at(
                                    texture,
                                    (quad.uvs[0] + quad.uvs[2] + quad.uvs[4] + quad.uvs[6]) / 4.0F,
                                    (quad.uvs[1] + quad.uvs[3] + quad.uvs[5] + quad.uvs[7]) / 4.0F
                                 )
                                 >= 0.5F;

                              for (int v = 0; v < 4; v++) {
                                 float k = lit[v];
                                 int argb = 0xFF000000
                                    | Math.round(Math.min(1.0F, r * k) * 255.0F) << 16
                                    | Math.round(Math.min(1.0F, g * k) * 255.0F) << 8
                                    | Math.round(Math.min(1.0F, b * k) * 255.0F);
                                 buffer.addVertex(
                                    corners[v * 3],
                                    corners[v * 3 + 1],
                                    corners[v * 3 + 2],
                                    argb,
                                    quad.uvs[v * 2],
                                    quad.uvs[v * 2 + 1],
                                    OverlayTexture.NO_OVERLAY,
                                    15728880,
                                    normal.x,
                                    normal.y,
                                    normal.z
                                 );
                              }

                              if (solid) {
                                 float[] q = new float[19];

                                 for (int v = 0; v < 4; v++) {
                                    q[v * 4] = corners[v * 3];
                                    q[v * 4 + 1] = corners[v * 3 + 1];
                                    q[v * 4 + 2] = corners[v * 3 + 2];
                                    q[v * 4 + 3] = lit[v];
                                 }

                                 q[16] = normal.x;
                                 q[17] = normal.y;
                                 q[18] = normal.z;
                                 washed.add(q);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (!washed.isEmpty()) {
            VertexConsumer wash = buffers.getBuffer(BacklightType.onModel(WHITE));

            for (float[] q : washed) {
               for (int v = 0; v < 4; v++) {
                  float k = q[v * 4 + 3];
                  int wargb = 0xFF000000
                     | Math.round(Math.min(1.0F, wr * k) * 255.0F) << 16
                     | Math.round(Math.min(1.0F, wg * k) * 255.0F) << 8
                     | Math.round(Math.min(1.0F, wb * k) * 255.0F);
                  wash.addVertex(q[v * 4], q[v * 4 + 1], q[v * 4 + 2], wargb, 0.5F, 0.5F, OverlayTexture.NO_OVERLAY, 15728880, q[16], q[17], q[18]);
               }
            }
         }
      }
   }

   private static float light(Vector3f point, Vector3f normal, List<float[]> lights) {
      float sum = 0.0F;

      for (float[] light : lights) {
         float fx = -light[3];
         float fy = -light[4];
         float fz = -light[5];
         float facing = normal.x * fx + normal.y * fy + normal.z * fz;
         if (!(facing <= 0.2F)) {
            float rx = point.x - light[0];
            float ry = point.y - light[1];
            float rz = point.z - light[2];
            float along = rx * fx + ry * fy + rz * fz;
            if (!(along > 0.3F) && !(along < -0.3F)) {
               float lx = rx - along * fx;
               float ly = ry - along * fy;
               float lz = rz - along * fz;
               float d = (float)Math.sqrt(lx * lx + ly * ly + lz * lz) / 0.19F;
               if (!(d >= 1.0F)) {
                  float t = 1.0F - d;
                  sum += Math.min(1.0F, (facing - 0.2F) / 0.5F) * t * t * (3.0F - 2.0F * t);
               }
            }
         }
      }

      return Math.min(1.0F, sum);
   }

   private static boolean under(GeoModel model, GeoBone bone, Set<String> skip) {
      if (skip.isEmpty()) {
         return false;
      }

      GeoBone at = bone;

      while (at != null) {
         if (skip.contains(at.name)) {
            return true;
         }

         at = at.parent < 0 ? null : model.bone(at.parent);
      }

      return false;
   }
}
