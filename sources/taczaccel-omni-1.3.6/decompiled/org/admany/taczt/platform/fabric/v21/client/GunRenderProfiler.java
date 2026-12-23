package org.admany.taczt.platform.fabric.v21.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class GunRenderProfiler {
   private static final RenderTimingLane FIRST_PERSON = new RenderTimingLane();
   private static final RenderTimingLane ITEM = new RenderTimingLane();
   private static final RenderTimingLane ANIMATION = new RenderTimingLane();
   private static final RenderTimingLane TRANSFORM = new RenderTimingLane();
   private static final RenderTimingLane MODEL = new RenderTimingLane();
   private static final RenderTimingLane MODEL_GEOMETRY = new RenderTimingLane();
   private static final RenderTimingLane MODEL_FLUSH = new RenderTimingLane();
   private static final RenderTimingLane MODEL_DELEGATES = new RenderTimingLane();
   private static final RenderTimingLane CUBE_VANILLA = new RenderTimingLane();
   private static final RenderTimingLane CUBE_SCALAR = new RenderTimingLane();
   private static final RenderTimingLane ATTACHMENT_MODEL = new RenderTimingLane();
   private static final RenderTimingLane ATTACHMENT_FALLBACK = new RenderTimingLane();
   private static final RenderTimingLane ATTACHMENT_DEFERRED = new RenderTimingLane();
   private static final RenderTimingLane FUNCTIONAL_ATTACHMENT = new RenderTimingLane();
   private static final RenderTimingLane FUNCTIONAL_HAND = new RenderTimingLane();
   private static final RenderTimingLane FUNCTIONAL_TEXT = new RenderTimingLane();
   private static final RenderTimingLane FUNCTIONAL_EFFECT = new RenderTimingLane();
   private static final RenderTimingLane FUNCTIONAL_OTHER = new RenderTimingLane();
   private static final Map<String, RenderTimingLane> OTHER_BY_CLASS = new LinkedHashMap<>();

   private GunRenderProfiler() {
   }

   public static long begin() {
      return TacztClientBenchmark.isProfilingActive() ? System.nanoTime() : 0L;
   }

   public static void endFirstPerson(long started) {
      FIRST_PERSON.record(started);
   }

   public static void endItem(long started) {
      ITEM.record(started);
   }

   public static void endAnimation(long started) {
      ANIMATION.record(started);
   }

   public static void endTransform(long started) {
      TRANSFORM.record(started);
   }

   public static void endModel(long started) {
      MODEL.record(started);
   }

   public static void endModelGeometry(long started) {
      MODEL_GEOMETRY.record(started);
   }

   public static void endModelFlush(long started) {
      MODEL_FLUSH.record(started);
   }

   public static void endModelDelegates(long started) {
      MODEL_DELEGATES.record(started);
   }

   public static void endCubeVanilla(long started) {
      CUBE_VANILLA.record(started);
   }

   public static void endCubeScalar(long started) {
      CUBE_SCALAR.record(started);
   }

   public static void endAttachmentModel(long started) {
      ATTACHMENT_MODEL.record(started);
   }

   public static void endAttachmentFallback(long started) {
      ATTACHMENT_FALLBACK.record(started);
   }

   public static void endAttachmentDeferred(long started) {
      ATTACHMENT_DEFERRED.record(started);
   }

   public static void endFunctionalAttachment(long started) {
      FUNCTIONAL_ATTACHMENT.record(started);
   }

   public static void endFunctionalHand(long started) {
      FUNCTIONAL_HAND.record(started);
   }

   public static void endFunctionalText(long started) {
      FUNCTIONAL_TEXT.record(started);
   }

   public static void endFunctionalEffect(long started) {
      FUNCTIONAL_EFFECT.record(started);
   }

   public static void endFunctionalOther(long started) {
      FUNCTIONAL_OTHER.record(started);
   }

   public static void endFunctionalOther(long started, String className) {
      FUNCTIONAL_OTHER.record(started);
      if (started != 0L) {
         RenderTimingLane lane = OTHER_BY_CLASS.get(className);
         if (lane == null && OTHER_BY_CLASS.size() < 16) {
            lane = new RenderTimingLane();
            OTHER_BY_CLASS.put(className, lane);
         }

         if (lane != null) {
            lane.record(started);
         }
      }
   }

   public static GunRenderProfiler.Snapshot snapshotFirstPersonAndReset() {
      return snapshot(FIRST_PERSON);
   }

   public static GunRenderProfiler.Snapshot snapshotItemAndReset() {
      return snapshot(ITEM);
   }

   public static GunRenderProfiler.Snapshot snapshotAnimationAndReset() {
      return snapshot(ANIMATION);
   }

   public static GunRenderProfiler.Snapshot snapshotTransformAndReset() {
      return snapshot(TRANSFORM);
   }

   public static GunRenderProfiler.Snapshot snapshotModelAndReset() {
      return snapshot(MODEL);
   }

   public static GunRenderProfiler.Snapshot snapshotModelGeometryAndReset() {
      return snapshot(MODEL_GEOMETRY);
   }

   public static GunRenderProfiler.Snapshot snapshotModelFlushAndReset() {
      return snapshot(MODEL_FLUSH);
   }

   public static GunRenderProfiler.Snapshot snapshotModelDelegatesAndReset() {
      return snapshot(MODEL_DELEGATES);
   }

   public static GunRenderProfiler.Snapshot snapshotCubeVanillaAndReset() {
      return snapshot(CUBE_VANILLA);
   }

   public static GunRenderProfiler.Snapshot snapshotCubeScalarAndReset() {
      return snapshot(CUBE_SCALAR);
   }

   public static GunRenderProfiler.Snapshot snapshotAttachmentModelAndReset() {
      return snapshot(ATTACHMENT_MODEL);
   }

   public static GunRenderProfiler.Snapshot snapshotAttachmentFallbackAndReset() {
      return snapshot(ATTACHMENT_FALLBACK);
   }

   public static GunRenderProfiler.Snapshot snapshotAttachmentDeferredAndReset() {
      return snapshot(ATTACHMENT_DEFERRED);
   }

   public static GunRenderProfiler.Snapshot snapshotFunctionalAttachmentAndReset() {
      return snapshot(FUNCTIONAL_ATTACHMENT);
   }

   public static GunRenderProfiler.Snapshot snapshotFunctionalHandAndReset() {
      return snapshot(FUNCTIONAL_HAND);
   }

   public static GunRenderProfiler.Snapshot snapshotFunctionalTextAndReset() {
      return snapshot(FUNCTIONAL_TEXT);
   }

   public static GunRenderProfiler.Snapshot snapshotFunctionalEffectAndReset() {
      return snapshot(FUNCTIONAL_EFFECT);
   }

   public static GunRenderProfiler.Snapshot snapshotFunctionalOtherAndReset() {
      return snapshot(FUNCTIONAL_OTHER);
   }

   public static List<GunRenderProfiler.ClassSnapshot> snapshotOtherClassesAndReset() {
      List<GunRenderProfiler.ClassSnapshot> snapshots = new ArrayList<>(OTHER_BY_CLASS.size());

      for (Entry<String, RenderTimingLane> entry : OTHER_BY_CLASS.entrySet()) {
         snapshots.add(new GunRenderProfiler.ClassSnapshot(entry.getKey(), snapshot(entry.getValue())));
      }

      OTHER_BY_CLASS.clear();
      snapshots.sort(Comparator.<GunRenderProfiler.ClassSnapshot>comparingDouble(snapshot -> snapshot.timing().totalMillis()).reversed());
      return snapshots;
   }

   private static GunRenderProfiler.Snapshot snapshot(RenderTimingLane lane) {
      RenderTimingLane.Snapshot snapshot = lane.snapshotAndReset();
      return new GunRenderProfiler.Snapshot(
         snapshot.renders(), snapshot.totalNanos(), snapshot.maximumNanos(), snapshot.p50Micros(), snapshot.p95Micros(), snapshot.p99Micros()
      );
   }

   public record ClassSnapshot(String className, GunRenderProfiler.Snapshot timing) {
   }

   public record Snapshot(long renders, long totalNanos, long maximumNanos, double p50Micros, double p95Micros, double p99Micros) {
      public double averageMicros() {
         return this.renders == 0L ? 0.0 : this.totalNanos / 1000.0 / this.renders;
      }

      public double totalMillis() {
         return this.totalNanos / 1000000.0;
      }

      public double maximumMicros() {
         return this.maximumNanos / 1000.0;
      }
   }
}
