package org.admany.taczt.platform.fabric.v21.client;

import java.util.Arrays;

public final class AnimationKeyframeCursor {
   private int previous;

   public int find(float[] times, float time) {
      int index = this.previous;
      if (!inside(times, time, index)) {
         if (inside(times, time, index + 1)) {
            index++;
         } else if (inside(times, time, index - 1)) {
            index--;
         } else {
            int found = Arrays.binarySearch(times, time);
            index = found >= 0 ? found : Math.max(0, -found - 2);
         }
      }

      this.previous = index;
      return index;
   }

   private static boolean inside(float[] times, float time, int index) {
      return index >= 0 && index < times.length - 1 && times[index] < time && time < times[index + 1];
   }
}
