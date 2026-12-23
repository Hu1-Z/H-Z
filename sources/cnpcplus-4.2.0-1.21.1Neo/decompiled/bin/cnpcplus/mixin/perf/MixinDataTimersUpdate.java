package bin.cnpcplus.mixin.perf;

import java.lang.reflect.Method;
import java.util.Map;
import noppes.npcs.entity.data.DataTimers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DataTimers.class, remap = false)
public abstract class MixinDataTimersUpdate {
   @Shadow
   private Map<Integer, ?> timers;
   @Unique
   private Object[] cnpcplus$scratch;
   @Unique
   private static Method cnpcplus$timerUpdate;

   @Inject(method = "update", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$noAllocUpdate(CallbackInfo ci) {
      Map<Integer, ?> map = this.timers;
      if (map != null && !map.isEmpty()) {
         int count = map.size();
         Object[] buffer = this.cnpcplus$scratch;
         if (buffer == null || buffer.length < count) {
            buffer = new Object[count + (count >> 2) + 1];
            this.cnpcplus$scratch = buffer;
         }

         int filled = 0;

         for (Object timer : map.values()) {
            buffer[filled++] = timer;
         }

         for (int i = 0; i < filled; i++) {
            Object timer = buffer[i];
            buffer[i] = null;
            cnpcplus$callUpdate(timer);
         }

         ci.cancel();
      } else {
         ci.cancel();
      }
   }

   @Unique
   private static void cnpcplus$callUpdate(Object timer) {
      if (timer != null) {
         try {
            Method m = cnpcplus$timerUpdate;
            if (m == null || !m.getDeclaringClass().isInstance(timer)) {
               m = timer.getClass().getDeclaredMethod("update");
               m.setAccessible(true);
               cnpcplus$timerUpdate = m;
            }

            m.invoke(timer);
         } catch (Exception var2) {
         }
      }
   }
}
