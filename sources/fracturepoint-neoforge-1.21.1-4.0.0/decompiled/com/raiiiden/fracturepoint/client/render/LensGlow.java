package com.raiiiden.fracturepoint.client.render;

import com.raiiiden.fracturepoint.pack.TubeGlow;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoCube;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoQuad;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class LensGlow {
   private static final float LIFT = 0.001875F;
   private static final int CACHE_LIMIT = 256;
   private static final Map<LensGlow.Key, List<float[]>> CACHE = new ConcurrentHashMap<>();

   private LensGlow() {
   }

   static List<float[]> faces(@Nullable GeoModel model, int root, @Nullable BonePose pose, TubeGlow glow) {
      if (model == null) {
         return List.of();
      }

      LensGlow.Key key = new LensGlow.Key(model, glow, root);
      List<float[]> cached = pose == null ? CACHE.get(key) : null;
      if (cached != null) {
         return cached;
      }

      float[][] best = new float[glow.lenses().size()][];
      float[] distance = new float[best.length];
      Arrays.fill(distance, Float.NEGATIVE_INFINITY);
      if (root < 0) {
         for (int bone : model.roots()) {
            walk(model, bone, new Matrix4f(), true, pose, glow, best, distance);
         }
      } else {
         walk(model, root, new Matrix4f(), false, pose, glow, best, distance);
      }

      List<float[]> found = new ArrayList<>();

      for (float[] face : best) {
         if (face != null) {
            found.add(face);
         }
      }

      found = List.copyOf(found);
      if (pose != null) {
         return found;
      }

      if (CACHE.size() > 256) {
         CACHE.clear();
      }

      CACHE.put(key, found);
      return found;
   }

   private static void walk(GeoModel model, int index, Matrix4f parent, boolean posed, @Nullable BonePose pose, TubeGlow glow, float[][] best, float[] distance) {
      GeoBone bone = model.bone(index);
      Matrix4f here = new Matrix4f(parent);
      if (posed) {
         float rotX = pose == null ? bone.rotX : pose.rotX(index);
         float rotY = pose == null ? bone.rotY : pose.rotY(index);
         float rotZ = pose == null ? bone.rotZ : pose.rotZ(index);
         here.translate(bone.pivotX / 16.0F, bone.pivotY / 16.0F, bone.pivotZ / 16.0F);
         if (rotZ != 0.0F) {
            here.rotateZ(rotZ);
         }

         if (rotY != 0.0F) {
            here.rotateY(rotY);
         }

         if (rotX != 0.0F) {
            here.rotateX(rotX);
         }

         here.translate(-bone.pivotX / 16.0F, -bone.pivotY / 16.0F, -bone.pivotZ / 16.0F);
      }

      if (!bone.neverRender) {
         for (GeoCube cube : bone.cubes) {
            Matrix4f matrix = new Matrix4f(here)
               .translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F)
               .rotateZ(cube.rotZ)
               .rotateY(cube.rotY)
               .rotateX(cube.rotX)
               .translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);

            for (GeoQuad quad : cube.quads) {
               if (quad != null && quad.positions.length >= 12) {
                  check(matrix, quad, glow, best, distance);
               }
            }
         }
      }

      for (int i = 0; i < bone.childCount(); i++) {
         walk(model, bone.child(i), here, true, pose, glow, best, distance);
      }
   }

   private static void check(Matrix4f matrix, GeoQuad quad, TubeGlow glow, float[][] best, float[] distance) {
      Vector3f normal = matrix.transformDirection(new Vector3f(quad.normalX, quad.normalY, quad.normalZ));
      if (!(normal.lengthSquared() < 1.0E-8F)) {
         normal.normalize();
         if (!(normal.z < 0.7F)) {
            float[] corners = new float[12];
            Vector3f centre = new Vector3f();
            Vector3f point = new Vector3f();

            for (int v = 0; v < 4; v++) {
               matrix.transformPosition(quad.positions[v * 3], quad.positions[v * 3 + 1], quad.positions[v * 3 + 2], point);
               centre.add(point);
               corners[v * 3] = point.x + normal.x * 0.001875F;
               corners[v * 3 + 1] = point.y + normal.y * 0.001875F;
               corners[v * 3 + 2] = point.z + normal.z * 0.001875F;
            }

            centre.mul(0.25F);
            float reach = glow.size() / 16.0F;

            for (int i = 0; i < best.length; i++) {
               float[] lens = glow.lenses().get(i);
               float dx = centre.x + lens[0] / 16.0F;
               float dy = centre.y - lens[1] / 16.0F;
               if (dx * dx + dy * dy < reach * reach && centre.z > distance[i]) {
                  distance[i] = centre.z;
                  best[i] = corners;
               }
            }
         }
      }
   }

   private record Key(GeoModel model, TubeGlow glow, int root) {
   }
}
