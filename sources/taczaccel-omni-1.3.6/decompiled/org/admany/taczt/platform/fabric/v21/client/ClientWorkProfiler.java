package org.admany.taczt.platform.fabric.v21.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.Map;

public final class ClientWorkProfiler {
   private static final ThreadLocal<EnumMap<ClientWorkProfiler.Stage, ArrayDeque<Long>>> STARTS = ThreadLocal.withInitial(
      () -> new EnumMap<>(ClientWorkProfiler.Stage.class)
   );
   private static final EnumMap<ClientWorkProfiler.Stage, RenderTimingLane> LANES = new EnumMap<>(ClientWorkProfiler.Stage.class);

   private ClientWorkProfiler() {
   }

   public static void enter(ClientWorkProfiler.Stage stage) {
      STARTS.get().computeIfAbsent(stage, ignored -> new ArrayDeque<>()).push(GunRenderProfiler.begin());
   }

   public static void leave(ClientWorkProfiler.Stage stage) {
      ArrayDeque<Long> starts = STARTS.get().get(stage);
      if (starts != null && !starts.isEmpty()) {
         long started = starts.pop();
         if (started != 0L && RenderSystem.isOnRenderThread()) {
            LANES.computeIfAbsent(stage, ignored -> new RenderTimingLane()).record(started);
         }
      }
   }

   public static Map<ClientWorkProfiler.Stage, GunRenderProfiler.Snapshot> snapshotAndReset() {
      EnumMap<ClientWorkProfiler.Stage, GunRenderProfiler.Snapshot> result = new EnumMap<>(ClientWorkProfiler.Stage.class);
      LANES.forEach(
         (stage, lane) -> {
            RenderTimingLane.Snapshot value = lane.snapshotAndReset();
            result.put(
               stage,
               new GunRenderProfiler.Snapshot(
                  value.renders(), value.totalNanos(), value.maximumNanos(), value.p50Micros(), value.p95Micros(), value.p99Micros()
               )
            );
         }
      );
      return result;
   }

   public enum Stage {
      LUA_UPDATE,
      LUA_TRANSITION,
      ANIMATION_CHANNEL,
      ATTACHMENT_RESOLUTION,
      SCOPE,
      SCOPE_STENCIL;
   }
}
