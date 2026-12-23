package fr.madu59.fwa.utils;

import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class ModelSplitHelper {
   public static final float EPSILON = 1.0E-4F;

   public static boolean is(float value, float target) {
      return Math.abs(value - target) < 1.0E-4F;
   }

   public static boolean gte(float value, float target) {
      return value > target - 1.0E-4F;
   }

   public static boolean lte(float value, float target) {
      return value < target + 1.0E-4F;
   }

   public static boolean isAxisAligned(Vector3fc normal) {
      return Math.abs(normal.x()) > 0.9999F || Math.abs(normal.y()) > 0.9999F || Math.abs(normal.z()) > 0.9999F;
   }

   public static Vector3f middlePoint(BakedQuad quad) {
      Vector3f result = new Vector3f();
      result.add(Backport.getPos(quad, 0));
      result.add(Backport.getPos(quad, 1));
      result.add(Backport.getPos(quad, 2));
      result.add(Backport.getPos(quad, 3));
      result.div(4.0F);
      return result;
   }

   public record FenceGate(List<BakedQuad> postQuadList, List<BakedQuad> leftQuadList, List<BakedQuad> rightQuadList) {
   }

   public record Lever(List<BakedQuad> baseQuadList, List<BakedQuad> handleQuadList, float pivot) {
   }

   public enum splitMethod {
      MODEL,
      TEXTURE;
   }
}
