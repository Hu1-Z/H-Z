package org.admany.taczt.platform.fabric.v21.client;

import java.util.ArrayDeque;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class FunctionalMatrixPool {
   private static final int MAX_RETAINED = 96;
   private static final ThreadLocal<FunctionalMatrixPool.State> LOCAL = ThreadLocal.withInitial(FunctionalMatrixPool.State::new);

   private FunctionalMatrixPool() {
   }

   public static Matrix3f borrow(Matrix3fc source) {
      FunctionalMatrixPool.State state = LOCAL.get();
      Matrix3f matrix = state.matrices3.pollFirst();
      if (matrix == null) {
         matrix = new Matrix3f();
      }

      return matrix.set(source);
   }

   public static Matrix4f borrow(Matrix4fc source) {
      FunctionalMatrixPool.State state = LOCAL.get();
      Matrix4f matrix = state.matrices4.pollFirst();
      if (matrix == null) {
         matrix = new Matrix4f();
      }

      return matrix.set(source);
   }

   public static void release(Matrix3f matrix) {
      FunctionalMatrixPool.State state = LOCAL.get();
      if (state.matrices3.size() < 96) {
         state.matrices3.offerFirst(matrix);
      }
   }

   public static void release(Matrix4f matrix) {
      FunctionalMatrixPool.State state = LOCAL.get();
      if (state.matrices4.size() < 96) {
         state.matrices4.offerFirst(matrix);
      }
   }

   public static void clear() {
      LOCAL.remove();
   }

   private static final class State {
      private final ArrayDeque<Matrix3f> matrices3 = new ArrayDeque<>();
      private final ArrayDeque<Matrix4f> matrices4 = new ArrayDeque<>();
   }
}
