package net.conczin.immersive_furniture.client;

import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.ModelUtils;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor.ABGR32;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class Utils {
   public static Utils.Ray inverseTransformRay(float mouseX, float mouseY, Matrix4f modelViewMatrix, FurnitureData.Element element) {
      Vector4f rayStart = new Vector4f(mouseX, mouseY, 1.0F, 1.0F);
      Vector4f rayEnd = new Vector4f(rayStart.x, rayStart.y, -1.0F, 1.0F);
      Matrix4f inverseModelView = new Matrix4f(modelViewMatrix).invert();
      Vector4f rayStartModel = inverseModelView.transform(rayStart);
      Vector4f rayEndModel = inverseModelView.transform(rayEnd);
      rayStartModel.div(rayStartModel.w);
      rayEndModel.div(rayEndModel.w);
      Vector3f rayStartPos = new Vector3f(rayStartModel.x, rayStartModel.y, rayStartModel.z);
      ModelUtils.applyInverseElementRotation(rayStartPos, element.getRotation());
      Vector3f rayEndPos = new Vector3f(rayEndModel.x, rayEndModel.y, rayEndModel.z);
      ModelUtils.applyInverseElementRotation(rayEndPos, element.getRotation());
      Vector3f origin = new Vector3f(rayStartPos.x, rayStartPos.y, rayStartPos.z);
      Vector3f direction = new Vector3f(rayEndPos.x - rayStartPos.x, rayEndPos.y - rayStartPos.y, rayEndPos.z - rayStartPos.z).normalize();
      return new Utils.Ray(origin, direction);
   }

   public static Utils.RaycastResult raycast(Utils.Ray ray, FurnitureData.Element element) {
      Vector3f min = new Vector3f(element.from.x() / 16.0F, element.from.y() / 16.0F, element.from.z() / 16.0F);
      Vector3f max = new Vector3f(element.to.x() / 16.0F, element.to.y() / 16.0F, element.to.z() / 16.0F);
      float tMinX = (min.x - ray.origin.x) / ray.direction.x;
      float tMaxX = (max.x - ray.origin.x) / ray.direction.x;
      if (tMinX > tMaxX) {
         float temp = tMinX;
         tMinX = tMaxX;
         tMaxX = temp;
      }

      float tMinY = (min.y - ray.origin.y) / ray.direction.y;
      float tMaxY = (max.y - ray.origin.y) / ray.direction.y;
      if (tMinY > tMaxY) {
         float temp = tMinY;
         tMinY = tMaxY;
         tMaxY = temp;
      }

      float tMinZ = (min.z - ray.origin.z) / ray.direction.z;
      float tMaxZ = (max.z - ray.origin.z) / ray.direction.z;
      if (tMinZ > tMaxZ) {
         float temp = tMinZ;
         tMinZ = tMaxZ;
         tMaxZ = temp;
      }

      float tMin = Math.max(Math.max(tMinX, tMinY), tMinZ);
      float tMax = Math.min(Math.min(tMaxX, tMaxY), tMaxZ);
      if (tMin > tMax) {
         return null;
      }

      Vector3f intersection = new Vector3f(ray.origin.x + ray.direction.x * tMin, ray.origin.y + ray.direction.y * tMin, ray.origin.z + ray.direction.z * tMin);
      Direction face = getDirection(intersection, min, max);
      return face == null ? null : new Utils.RaycastResult(element, face, -tMin, intersection);
   }

   private static Direction getDirection(Vector3f intersection, Vector3f min, Vector3f max) {
      float epsilon = 1.0E-4F;
      if (Math.abs(intersection.x - min.x) < epsilon) {
         return Direction.WEST;
      } else if (Math.abs(intersection.x - max.x) < epsilon) {
         return Direction.EAST;
      } else if (Math.abs(intersection.y - min.y) < epsilon) {
         return Direction.DOWN;
      } else if (Math.abs(intersection.y - max.y) < epsilon) {
         return Direction.UP;
      } else if (Math.abs(intersection.z - min.z) < epsilon) {
         return Direction.NORTH;
      } else {
         return Math.abs(intersection.z - max.z) < epsilon ? Direction.SOUTH : null;
      }
   }

   public static float[] rgbToHsv(int color) {
      float r = ABGR32.red(color) / 255.0F;
      float g = ABGR32.green(color) / 255.0F;
      float b = ABGR32.blue(color) / 255.0F;
      return rgbToHsv(r, g, b);
   }

   public static float[] rgbToHsv(float r, float g, float b) {
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      float delta = max - min;
      float h;
      if (delta == 0.0F) {
         h = 0.0F;
      } else if (max == r) {
         h = 60.0F * ((g - b) / delta % 6.0F);
      } else if (max == g) {
         h = 60.0F * ((b - r) / delta + 2.0F);
      } else {
         h = 60.0F * ((r - g) / delta + 4.0F);
      }

      if (h < 0.0F) {
         h += 360.0F;
      }

      float s = max == 0.0F ? 0.0F : delta / max;
      return new float[]{h, s, max};
   }

   public static float[] hsvToRgbRaw(float h, float s, float v) {
      float c = v * s;
      float x = c * (1.0F - Math.abs(h / 60.0F % 2.0F - 1.0F));
      float m = v - c;
      float r;
      float g;
      float b;
      if (h < 60.0F) {
         r = c;
         g = x;
         b = 0.0F;
      } else if (h < 120.0F) {
         r = x;
         g = c;
         b = 0.0F;
      } else if (h < 180.0F) {
         r = 0.0F;
         g = c;
         b = x;
      } else if (h < 240.0F) {
         r = 0.0F;
         g = x;
         b = c;
      } else if (h < 300.0F) {
         r = x;
         g = 0.0F;
         b = c;
      } else {
         r = c;
         g = 0.0F;
         b = x;
      }

      return new float[]{r + m, g + m, b + m};
   }

   public static int hsvToRgb(float h, float s, float v) {
      float[] rgb = hsvToRgbRaw(h, s, v);
      return ABGR32.color(255, (int)(rgb[0] * 255.0F), (int)(rgb[1] * 255.0F), (int)(rgb[2] * 255.0F));
   }

   public record Ray(Vector3f origin, Vector3f direction) {
   }

   public record RaycastResult(FurnitureData.Element element, Direction face, float distance, Vector3f intersection) {
   }
}
