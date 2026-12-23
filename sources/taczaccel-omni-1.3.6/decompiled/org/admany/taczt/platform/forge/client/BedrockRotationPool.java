package org.admany.taczt.platform.forge.client;

import com.mojang.math.Axis;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.Map;
import org.joml.Quaternionf;

public final class BedrockRotationPool {
   private static final int MAX_RETAINED = 64;
   private static final ThreadLocal<BedrockRotationPool.State> STATE = ThreadLocal.withInitial(BedrockRotationPool.State::new);

   private BedrockRotationPool() {
   }

   public static Quaternionf borrow(Axis axis, float angle) {
      BedrockRotationPool.State state = STATE.get();
      if (axis != Axis.f_252529_
         && axis != Axis.f_252495_
         && axis != Axis.f_252436_
         && axis != Axis.f_252392_
         && axis != Axis.f_252403_
         && axis != Axis.f_252393_) {
         return axis.m_252961_(angle);
      }

      Quaternionf rotation = state.available.pollFirst();
      if (rotation == null) {
         rotation = new Quaternionf();
      }

      if (axis == Axis.f_252529_) {
         rotation.rotationX(angle);
      } else if (axis == Axis.f_252495_) {
         rotation.rotationX(-angle);
      } else if (axis == Axis.f_252436_) {
         rotation.rotationY(angle);
      } else if (axis == Axis.f_252392_) {
         rotation.rotationY(-angle);
      } else if (axis == Axis.f_252403_) {
         rotation.rotationZ(angle);
      } else if (axis == Axis.f_252393_) {
         rotation.rotationZ(-angle);
      }

      state.borrowed.put(rotation, Boolean.TRUE);
      return rotation;
   }

   public static void release(Quaternionf rotation) {
      BedrockRotationPool.State state = STATE.get();
      if (state.borrowed.remove(rotation) != null && state.available.size() < 64) {
         state.available.offerFirst(rotation);
      }
   }

   public static void clear() {
      BedrockRotationPool.State state = STATE.get();
      state.available.clear();
      state.borrowed.clear();
   }

   private static final class State {
      private final ArrayDeque<Quaternionf> available = new ArrayDeque<>();
      private final Map<Quaternionf, Boolean> borrowed = new IdentityHashMap<>();
   }
}
