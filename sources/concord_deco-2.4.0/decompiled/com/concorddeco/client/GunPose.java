package com.concorddeco.client;

import com.concorddeco.platform.ItemData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class GunPose {
   private static final float AWAY = 10000.0F;
   private static final int MAX_VERTICES = 200000;
   private static final Map<String, GunPose.Shape> SHAPES = new HashMap<>();
   @Nullable
   private static GunPose.Measure measuring;

   private GunPose() {
   }

   @Nullable
   public static VertexConsumer measuring() {
      return measuring;
   }

   static float height(ItemStack gun, double length, double height) {
      GunPose.Shape shape = shape(gun);
      return shape == null ? -1.0F : shape.height() * scale(shape, length, height);
   }

   static boolean render(ItemStack gun, double length, double height, PoseStack pose, MultiBufferSource buffers, int light, int seed) {
      GunPose.Shape shape = shape(gun);
      if (shape == null) {
         return false;
      }

      float scale = scale(shape, length, height);
      pose.pushPose();
      pose.scale(scale, scale, scale);
      pose.mulPose(shape.turn());
      pose.translate(-shape.middle().x(), -shape.middle().y(), -shape.middle().z());
      Minecraft.getInstance()
         .getItemRenderer()
         .renderStatic(gun, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, Minecraft.getInstance().level, seed);
      pose.popPose();
      return true;
   }

   private static float scale(GunPose.Shape shape, double length, double height) {
      return (float)Math.min(length / shape.length(), height / shape.height());
   }

   @Nullable
   private static GunPose.Shape shape(ItemStack gun) {
      String key = gun.getItem() + (ItemData.read(gun) != null && ItemData.read(gun).contains("GunId") ? "/" + ItemData.read(gun).getString("GunId") : "");
      GunPose.Shape known = SHAPES.get(key);
      if (known != null) {
         return known;
      }

      GunPose.Measure measure = new GunPose.Measure();
      PoseStack away = new PoseStack();
      away.translate(0.0F, -10000.0F, 0.0F);
      measuring = measure;

      try {
         Minecraft.getInstance()
            .getItemRenderer()
            .renderStatic(gun, ItemDisplayContext.FIXED, 15728880, OverlayTexture.NO_OVERLAY, away, type -> measure, Minecraft.getInstance().level, 0);
      } catch (RuntimeException var9) {
      } finally {
         measuring = null;
      }

      GunPose.Shape shape = measure.shape();
      if (shape != null) {
         SHAPES.put(key, shape);
      }

      return shape;
   }

   private static final class Measure implements VertexConsumer {
      private final FloatArrayList points = new FloatArrayList();

      @Nullable
      GunPose.Shape shape() {
         int count = this.points.size() / 3;
         if (count < 8) {
            return null;
         }

         float[] p = this.points.elements();
         double mx = 0.0;
         double my = 0.0;
         double mz = 0.0;

         for (int i = 0; i < count; i++) {
            mx += p[i * 3];
            my += p[i * 3 + 1];
            mz += p[i * 3 + 2];
         }

         mx /= count;
         my /= count;
         mz /= count;
         double[][] c = new double[3][3];

         for (int i = 0; i < count; i++) {
            double[] d = new double[]{p[i * 3] - mx, p[i * 3 + 1] - my, p[i * 3 + 2] - mz};

            for (int a = 0; a < 3; a++) {
               for (int b = a; b < 3; b++) {
                  c[a][b] = c[a][b] + d[a] * d[b];
               }
            }
         }

         c[1][0] = c[0][1];
         c[2][0] = c[0][2];
         c[2][1] = c[1][2];
         double[][] axes = eigenvectors(c);
         Vector3f mean = new Vector3f((float)mx, (float)my, (float)mz);
         Vector3f along = vector(axes[0]);
         Vector3f up = vector(axes[1]);
         if (muzzleEnd(p, count, along, up) < 0.0F) {
            along.negate();
         }

         if (undersideOf(p, count, up, mean) > 0.0F) {
            up.negate();
         }

         Vector3f across = new Vector3f(along).cross(up).normalize();
         float[] lo = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
         float[] hi = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
         Vector3f[] frame = new Vector3f[]{along, up, across};

         for (int i = 0; i < count; i++) {
            for (int a = 0; a < 3; a++) {
               float v = frame[a].x() * p[i * 3] + frame[a].y() * p[i * 3 + 1] + frame[a].z() * p[i * 3 + 2];
               lo[a] = Math.min(lo[a], v);
               hi[a] = Math.max(hi[a], v);
            }
         }

         if (hi[0] - lo[0] < 0.001F) {
            return null;
         }

         Matrix3f rows = new Matrix3f(along.x(), up.x(), across.x(), along.y(), up.y(), across.y(), along.z(), up.z(), across.z());
         Quaternionf turn = new Quaternionf().setFromNormalized(rows);
         Vector3f middle = new Vector3f(along)
            .mul((lo[0] + hi[0]) / 2.0F)
            .add(new Vector3f(up).mul((lo[1] + hi[1]) / 2.0F))
            .add(new Vector3f(across).mul((lo[2] + hi[2]) / 2.0F));
         return new GunPose.Shape(turn, middle, hi[0] - lo[0], hi[1] - lo[1], hi[2] - lo[2]);
      }

      private static float muzzleEnd(float[] p, int count, Vector3f along, Vector3f across) {
         float lo = Float.MAX_VALUE;
         float hi = -Float.MAX_VALUE;

         for (int i = 0; i < count; i++) {
            float v = dot(along, p, i);
            lo = Math.min(lo, v);
            hi = Math.max(hi, v);
         }

         float end = (hi - lo) * 0.15F;
         float[] near = new float[]{Float.MAX_VALUE, -Float.MAX_VALUE};
         float[] far = new float[]{Float.MAX_VALUE, -Float.MAX_VALUE};

         for (int i = 0; i < count; i++) {
            float v = dot(along, p, i);
            float h = dot(across, p, i);
            float[] side = v <= lo + end ? near : (v >= hi - end ? far : null);
            if (side != null) {
               side[0] = Math.min(side[0], h);
               side[1] = Math.max(side[1], h);
            }
         }

         return near[1] - near[0] - (far[1] - far[0]);
      }

      private static float undersideOf(float[] p, int count, Vector3f across, Vector3f mean) {
         float lo = Float.MAX_VALUE;
         float hi = -Float.MAX_VALUE;

         for (int i = 0; i < count; i++) {
            float v = dot(across, p, i);
            lo = Math.min(lo, v);
            hi = Math.max(hi, v);
         }

         float centre = across.dot(mean);
         return hi - centre - (centre - lo);
      }

      private static float dot(Vector3f axis, float[] p, int i) {
         return axis.x() * p[i * 3] + axis.y() * p[i * 3 + 1] + axis.z() * p[i * 3 + 2];
      }

      private static Vector3f vector(double[] v) {
         return new Vector3f((float)v[0], (float)v[1], (float)v[2]).normalize();
      }

      private static double[][] eigenvectors(double[][] matrix) {
         double[][] a = new double[][]{(double[])matrix[0].clone(), (double[])matrix[1].clone(), (double[])matrix[2].clone()};
         double[][] v = new double[][]{{1.0, 0.0, 0.0}, {0.0, 1.0, 0.0}, {0.0, 0.0, 1.0}};

         for (int sweep = 0; sweep < 50 && !(Math.abs(a[0][1]) + Math.abs(a[0][2]) + Math.abs(a[1][2]) < 1.0E-12); sweep++) {
            for (int pi = 0; pi < 2; pi++) {
               for (int qi = pi + 1; qi < 3; qi++) {
                  if (!(Math.abs(a[pi][qi]) < 1.0E-15)) {
                     double theta = (a[qi][qi] - a[pi][pi]) / (2.0 * a[pi][qi]);
                     double t = (theta >= 0.0 ? 1.0 : -1.0) / (Math.abs(theta) + Math.sqrt(theta * theta + 1.0));
                     double cos = 1.0 / Math.sqrt(t * t + 1.0);
                     double sin = t * cos;

                     for (int k = 0; k < 3; k++) {
                        double akp = a[k][pi];
                        double akq = a[k][qi];
                        a[k][pi] = cos * akp - sin * akq;
                        a[k][qi] = sin * akp + cos * akq;
                     }

                     for (int k = 0; k < 3; k++) {
                        double apk = a[pi][k];
                        double aqk = a[qi][k];
                        a[pi][k] = cos * apk - sin * aqk;
                        a[qi][k] = sin * apk + cos * aqk;
                     }

                     for (int k = 0; k < 3; k++) {
                        double vkp = v[k][pi];
                        double vkq = v[k][qi];
                        v[k][pi] = cos * vkp - sin * vkq;
                        v[k][qi] = sin * vkp + cos * vkq;
                     }
                  }
               }
            }
         }

         Integer[] order = new Integer[]{0, 1, 2};
         Arrays.sort(order, (x, y) -> Double.compare(a[y][y], a[x][x]));
         double[][] vectors = new double[3][];

         for (int i = 0; i < 3; i++) {
            int column = order[i];
            vectors[i] = new double[]{v[0][column], v[1][column], v[2][column]};
         }

         return vectors;
      }

      public VertexConsumer addVertex(float x, float y, float z) {
         if (this.points.size() < 600000) {
            this.points.add(x);
            this.points.add(y + 10000.0F);
            this.points.add(z);
         }

         return this;
      }

      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         return this;
      }

      public VertexConsumer setUv(float u, float v) {
         return this;
      }

      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }
   }

   private record Shape(Quaternionf turn, Vector3f middle, float length, float height, float thickness) {
   }
}
