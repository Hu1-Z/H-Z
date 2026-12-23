package com.raiiiden.packengine.engine.anim;

import com.raiiiden.packengine.engine.geo.GeoModel;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

public final class AnimController {
   private final AnimController.StateHandler stateHandler;
   private final Map<String, AnimSequence> triggerable = new HashMap<>();
   private ArrayDeque<AnimController.Queued> queue = new ArrayDeque<>();
   private AnimController.Queued current;
   private AnimSequence currentSequence;
   private AnimSequence triggered;
   private AnimController.ClipLibrary library;
   private AnimController.State state = AnimController.State.STOPPED;
   private double tickOffset;
   private double lastPollTime = -1.0;
   private double transitionLength;
   private boolean needsReload;
   private boolean shouldResetTick;
   private boolean justStopped = true;
   private boolean justStartedTransition;
   boolean isJustStarting;
   private float[] savedRot = new float[0];
   private float[] savedPos = new float[0];
   private float[] savedScale = new float[0];
   private boolean[] hasSaved = new boolean[0];
   private final double[] scratch = new double[1];
   private final double[] target = new double[3];

   public AnimController(int transitionTicks, AnimController.StateHandler stateHandler) {
      this.transitionLength = transitionTicks;
      this.stateHandler = stateHandler;
   }

   public AnimController triggerable(String key, AnimSequence sequence) {
      this.triggerable.put(key, sequence);
      return this;
   }

   public void setTransitionLength(double ticks) {
      this.transitionLength = ticks;
   }

   public double transitionLength() {
      return this.transitionLength;
   }

   public AnimController.State state() {
      return this.state;
   }

   public AnimSequence currentSequence() {
      return this.currentSequence;
   }

   public AnimSequence triggeredSequence() {
      return this.triggered;
   }

   public String currentClipName() {
      return this.current == null ? null : this.current.clip().name();
   }

   public void forceAnimationReset() {
      this.needsReload = true;
   }

   public void stop() {
      this.state = AnimController.State.STOPPED;
   }

   public boolean hasAnimationFinished() {
      return this.currentSequence != null && this.state == AnimController.State.STOPPED;
   }

   public void setAnimation(AnimSequence sequence) {
      if (sequence == null || sequence.isEmpty()) {
         this.stop();
      } else if (this.needsReload || !sequence.equals(this.currentSequence)) {
         ArrayDeque<AnimController.Queued> built = this.library == null ? null : this.buildQueue(sequence);
         if (built == null) {
            this.stop();
         } else {
            this.queue = built;
            this.currentSequence = sequence;
            this.shouldResetTick = true;
            this.state = AnimController.State.TRANSITIONING;
            this.justStartedTransition = true;
            this.needsReload = false;
         }
      }
   }

   public boolean tryTriggerAnimation(String key) {
      AnimSequence sequence = this.triggerable.get(key);
      if (sequence == null) {
         return false;
      }

      this.triggered = sequence;
      if (this.state == AnimController.State.STOPPED) {
         this.state = AnimController.State.TRANSITIONING;
         this.shouldResetTick = true;
         this.justStartedTransition = true;
      }

      return true;
   }

   public void triggerSequence(AnimSequence sequence) {
      if (sequence != null) {
         this.triggered = sequence;
         if (this.state == AnimController.State.STOPPED) {
            this.state = AnimController.State.TRANSITIONING;
            this.shouldResetTick = true;
            this.justStartedTransition = true;
         }
      }
   }

   public boolean stopTriggeredAnimation() {
      if (this.triggered == null) {
         return false;
      }

      if (this.currentSequence == this.triggered) {
         this.current = null;
         this.currentSequence = null;
      }

      this.triggered = null;
      this.needsReload = true;
      return true;
   }

   public boolean stopTriggeredAnimation(String key) {
      return key != null && this.triggerable.get(key) != this.triggered ? false : this.stopTriggeredAnimation();
   }

   public AnimSequence triggerable(String key) {
      return this.triggerable.get(key);
   }

   private ArrayDeque<AnimController.Queued> buildQueue(AnimSequence sequence) {
      ArrayDeque<AnimController.Queued> built = new ArrayDeque<>();

      for (AnimStage stage : sequence.stages()) {
         AnimationClip clip = "internal.wait".equals(stage.animation()) ? AnimationClip.waitFor(stage.waitTicks()) : this.library.get(stage.animation());
         if (clip == null) {
            return null;
         }

         built.add(new AnimController.Queued(clip, stage.loop()));
      }

      return built;
   }

   private double adjustTick(double tick) {
      if (!this.shouldResetTick) {
         return Math.max(tick - this.tickOffset, 0.0);
      }

      if (this.state != AnimController.State.STOPPED) {
         this.tickOffset = tick;
      }

      this.shouldResetTick = false;
      return 0.0;
   }

   private boolean handleAnimationState() {
      if (this.triggered != null) {
         if (this.currentSequence != this.triggered) {
            this.current = null;
         }

         this.setAnimation(this.triggered);
         if (!this.hasAnimationFinished()) {
            return true;
         }

         this.triggered = null;
         this.needsReload = true;
      }

      return this.stateHandler.handle(this);
   }

   void ensureCapacity(int bones) {
      if (this.hasSaved.length < bones) {
         this.savedRot = new float[bones * 3];
         this.savedPos = new float[bones * 3];
         this.savedScale = new float[bones * 3];
         this.hasSaved = new boolean[bones];
      }
   }

   void process(AnimInstance out, GeoModel model, AnimController.ClipLibrary library, double seekTime) {
      this.library = library;
      this.ensureCapacity(model.boneCount());
      double adjusted = this.adjustTick(seekTime);
      if (this.state == AnimController.State.TRANSITIONING && adjusted >= this.transitionLength) {
         this.shouldResetTick = true;
         this.state = AnimController.State.RUNNING;
         adjusted = this.adjustTick(seekTime);
      }

      boolean play = this.handleAnimationState();
      if (play && (this.current != null || !this.queue.isEmpty())) {
         if (this.justStartedTransition && (this.shouldResetTick || this.justStopped)) {
            this.justStopped = false;
            adjusted = this.adjustTick(seekTime);
            if (this.current == null) {
               this.state = AnimController.State.TRANSITIONING;
            }
         } else if (this.current == null) {
            this.shouldResetTick = true;
            this.state = AnimController.State.TRANSITIONING;
            this.justStartedTransition = true;
            this.needsReload = false;
            adjusted = this.adjustTick(seekTime);
         } else if (this.state != AnimController.State.TRANSITIONING) {
            this.state = AnimController.State.RUNNING;
         }

         if (this.state == AnimController.State.RUNNING) {
            this.processCurrent(out, model, adjusted, seekTime);
         } else if (this.state == AnimController.State.TRANSITIONING) {
            if (this.lastPollTime != seekTime && (adjusted == 0.0 || this.isJustStarting)) {
               this.justStartedTransition = false;
               this.lastPollTime = seekTime;
               this.current = this.queue.poll();
               if (this.current == null) {
                  return;
               }

               this.saveSnapshots(out, model);
            }

            if (this.current != null) {
               this.blendIn(out, model, adjusted);
            }
         }
      } else {
         this.state = AnimController.State.STOPPED;
         this.justStopped = true;
      }
   }

   private void processCurrent(AnimInstance out, GeoModel model, double adjusted, double seekTime) {
      if (adjusted >= this.current.clip().length()) {
         if (this.shouldPlayAgain(this.current)) {
            if (this.state != AnimController.State.PAUSED) {
               this.shouldResetTick = true;
               adjusted = this.adjustTick(seekTime);
            }
         } else {
            AnimController.Queued next = this.queue.peek();
            if (next == null) {
               this.state = AnimController.State.STOPPED;
               return;
            }

            this.state = AnimController.State.TRANSITIONING;
            this.shouldResetTick = true;
            adjusted = this.adjustTick(seekTime);
            this.current = this.queue.poll();
         }
      }

      AnimationClip clip = this.current.clip();
      BoneTrack[] tracks = clip.tracks();
      int[] indices = clip.boneIndices(model);

      for (int i = 0; i < tracks.length; i++) {
         int bone = indices[i];
         if (bone >= 0) {
            BoneTrack track = tracks[i];
            if (!track.rotation().isEmpty()) {
               track.rotation().sample(adjusted, out.chRot, bone * 3, this.scratch);
               out.chHasRot[bone] = true;
            }

            if (!track.position().isEmpty()) {
               track.position().sample(adjusted, out.chPos, bone * 3, this.scratch);
               out.chHasPos[bone] = true;
            }

            if (!track.scale().isEmpty()) {
               track.scale().sample(adjusted, out.chScale, bone * 3, this.scratch);
               out.chHasScale[bone] = true;
            }
         }
      }

      if (this.transitionLength == 0.0 && this.shouldResetTick && this.state == AnimController.State.TRANSITIONING) {
         this.current = this.queue.poll();
      }
   }

   private boolean shouldPlayAgain(AnimController.Queued queued) {
      LoopType loop = queued.loop() == LoopType.DEFAULT ? queued.clip().loop() : queued.loop();

      return switch (loop) {
         case LOOP -> true;
         case HOLD_ON_LAST_FRAME -> {
            this.state = AnimController.State.PAUSED;
            yield true;
         }
         default -> false;
      };
   }

   private void saveSnapshots(AnimInstance out, GeoModel model) {
      AnimationClip clip = this.current.clip();
      int[] indices = clip.boneIndices(model);

      for (int bone : indices) {
         if (bone >= 0) {
            int o = bone * 3;
            System.arraycopy(out.snapRot, o, this.savedRot, o, 3);
            System.arraycopy(out.snapPos, o, this.savedPos, o, 3);
            System.arraycopy(out.snapScale, o, this.savedScale, o, 3);
            this.hasSaved[bone] = true;
         }
      }
   }

   private void blendIn(AnimInstance out, GeoModel model, double adjusted) {
      AnimationClip clip = this.current.clip();
      BoneTrack[] tracks = clip.tracks();
      int[] indices = clip.boneIndices(model);

      for (int i = 0; i < tracks.length; i++) {
         int bone = indices[i];
         if (bone >= 0 && this.hasSaved[bone]) {
            BoneTrack track = tracks[i];
            int o = bone * 3;
            if (!track.rotation().isEmpty()) {
               track.rotation().firstStart(this.target, 0, this.scratch);

               for (int a = 0; a < 3; a++) {
                  float start = this.savedRot[o + a] - out.initRot[o + a];
                  out.chRot[o + a] = Easing.LINEAR.apply(null, adjusted, this.transitionLength, start, this.target[a]);
               }

               out.chHasRot[bone] = true;
            }

            if (!track.position().isEmpty()) {
               track.position().firstStart(this.target, 0, this.scratch);

               for (int a = 0; a < 3; a++) {
                  out.chPos[o + a] = Easing.LINEAR.apply(null, adjusted, this.transitionLength, this.savedPos[o + a], this.target[a]);
               }

               out.chHasPos[bone] = true;
            }

            if (!track.scale().isEmpty()) {
               track.scale().firstStart(this.target, 0, this.scratch);

               for (int a = 0; a < 3; a++) {
                  out.chScale[o + a] = Easing.LINEAR.apply(null, adjusted, this.transitionLength, this.savedScale[o + a], this.target[a]);
               }

               out.chHasScale[bone] = true;
            }
         }
      }
   }

   @FunctionalInterface
   public interface ClipLibrary {
      AnimationClip get(String var1);
   }

   private record Queued(AnimationClip clip, LoopType loop) {
   }

   public enum State {
      RUNNING,
      TRANSITIONING,
      PAUSED,
      STOPPED;
   }

   @FunctionalInterface
   public interface StateHandler {
      boolean handle(AnimController var1);
   }
}
