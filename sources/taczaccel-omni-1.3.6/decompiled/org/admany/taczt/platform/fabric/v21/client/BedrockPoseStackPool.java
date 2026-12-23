package org.admany.taczt.platform.fabric.v21.client;

import java.util.ArrayDeque;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class BedrockPoseStackPool {
   private static final int MAX_RETAINED = 96;
   private static final ThreadLocal<BedrockPoseStackPool.State> STATE = ThreadLocal.withInitial(BedrockPoseStackPool.State::new);

   private BedrockPoseStackPool() {
   }

   public static void enter() {
      BedrockPoseStackPool.State state = STATE.get();
      state.activeDepth++;
   }

   public static void leave() {
      BedrockPoseStackPool.State state = STATE.get();
      if (state.activeDepth > 0) {
         state.activeDepth--;
      }
   }

   public static boolean isActive() {
      return STATE.get().activeDepth > 0;
   }

   public static void clear() {
      BedrockPoseStackPool.State state = STATE.get();
      state.activeDepth = 0;
      state.poseMatrices.clear();
      state.normalMatrices.clear();
   }

   public static Matrix4f borrowPoseMatrix(Matrix4fc source) {
      BedrockPoseStackPool.State state = STATE.get();
      if (state.activeDepth == 0) {
         return new Matrix4f(source);
      }

      Matrix4f matrix = state.poseMatrices.pollFirst();
      if (matrix == null) {
         matrix = new Matrix4f();
      }

      matrix.set(source);
      return matrix;
   }

   public static Matrix3f borrowNormalMatrix(Matrix3fc source) {
      BedrockPoseStackPool.State state = STATE.get();
      if (state.activeDepth == 0) {
         return new Matrix3f(source);
      }

      Matrix3f matrix = state.normalMatrices.pollFirst();
      if (matrix == null) {
         matrix = new Matrix3f();
      }

      matrix.set(source);
      return matrix;
   }

   public static void release(class_4665 pose) {
      BedrockPoseStackPool.State state = STATE.get();
      if (state.activeDepth != 0) {
         if (state.poseMatrices.size() < 96) {
            state.poseMatrices.offerFirst(pose.method_23761());
         }

         if (state.normalMatrices.size() < 96) {
            state.normalMatrices.offerFirst(pose.method_23762());
         }
      }
   }

   private static final class State {
      private int activeDepth;
      private final ArrayDeque<Matrix4f> poseMatrices = new ArrayDeque<>();
      private final ArrayDeque<Matrix3f> normalMatrices = new ArrayDeque<>();
   }
}
