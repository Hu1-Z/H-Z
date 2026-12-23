package org.admany.taczt.platform.fabric.v21.client;

import java.util.Arrays;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class FixedModelCulling {
   private static volatile boolean enabled = Boolean.parseBoolean(System.getProperty("taczt.render.frameCulling", "true"));
   private static final ThreadLocal<FixedModelCulling.State> LOCAL = ThreadLocal.withInitial(FixedModelCulling.State::new);

   private FixedModelCulling() {
   }

   public static void use(boolean requested) {
      enabled = requested;
   }

   public static void enter(boolean fixed, Matrix4fc projection) {
      FixedModelCulling.State state = LOCAL.get();
      if (state.depth == state.scopes.length) {
         state.scopes = Arrays.copyOf(state.scopes, state.scopes.length * 2);
      }

      FixedModelCulling.Scope scope = state.scopes[state.depth];
      if (scope == null) {
         scope = new FixedModelCulling.Scope();
         state.scopes[state.depth] = scope;
      }

      scope.enabled = enabled && fixed;
      if (scope.enabled) {
         scope.projection.set(projection);
      }

      state.depth++;
   }

   public static void leave() {
      FixedModelCulling.State state = LOCAL.get();
      if (state.depth > 0) {
         state.depth--;
      }
   }

   public static void reset() {
      LOCAL.get().depth = 0;
   }

   public static boolean outside(Matrix4fc pose, float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
      FixedModelCulling.State state = LOCAL.get();
      if (state.depth == 0) {
         return false;
      }

      FixedModelCulling.Scope scope = state.scopes[state.depth - 1];
      return scope.enabled && outside(scope.projection, pose, state.combined, minX, minY, minZ, maxX, maxY, maxZ);
   }

   static boolean outside(Matrix4fc projection, Matrix4fc pose, Matrix4f combined, float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
      projection.mul(pose, combined);
      if (combined.isFinite() && Float.isFinite(minX + minY + minZ + maxX + maxY + maxZ)) {
         float padding = 1.0E-4F;
         return !combined.testAab(minX - padding, minY - padding, minZ - padding, maxX + padding, maxY + padding, maxZ + padding);
      } else {
         return false;
      }
   }

   private static final class Scope {
      final Matrix4f projection = new Matrix4f();
      boolean enabled;
   }

   private static final class State {
      FixedModelCulling.Scope[] scopes = new FixedModelCulling.Scope[4];
      final Matrix4f combined = new Matrix4f();
      int depth;
   }
}
