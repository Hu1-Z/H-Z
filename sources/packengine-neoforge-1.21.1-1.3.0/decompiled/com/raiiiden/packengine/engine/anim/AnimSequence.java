package com.raiiiden.packengine.engine.anim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AnimSequence {
   private final List<AnimStage> stages = new ArrayList<>();

   private AnimSequence() {
   }

   public static AnimSequence begin() {
      return new AnimSequence();
   }

   public AnimSequence thenPlay(String animation) {
      this.stages.add(new AnimStage(animation, LoopType.DEFAULT, 0));
      return this;
   }

   public AnimSequence thenLoop(String animation) {
      this.stages.add(new AnimStage(animation, LoopType.LOOP, 0));
      return this;
   }

   public AnimSequence thenPlayAndHold(String animation) {
      this.stages.add(new AnimStage(animation, LoopType.HOLD_ON_LAST_FRAME, 0));
      return this;
   }

   public AnimSequence thenWait(int ticks) {
      this.stages.add(new AnimStage("internal.wait", LoopType.PLAY_ONCE, ticks));
      return this;
   }

   public List<AnimStage> stages() {
      return Collections.unmodifiableList(this.stages);
   }

   public boolean isEmpty() {
      return this.stages.isEmpty();
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof AnimSequence other && this.stages.equals(other.stages);
   }

   @Override
   public int hashCode() {
      return this.stages.hashCode();
   }
}
