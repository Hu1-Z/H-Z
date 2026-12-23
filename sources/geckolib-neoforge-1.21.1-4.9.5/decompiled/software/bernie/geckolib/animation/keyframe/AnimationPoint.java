package software.bernie.geckolib.animation.keyframe;

import org.jetbrains.annotations.Nullable;

public record AnimationPoint(@Nullable Keyframe<?> keyFrame, double currentTick, double transitionLength, double animationStartValue, double animationEndValue) {
   @Override
   public String toString() {
      return "Tick: "
         + this.currentTick
         + " | Transition Length: "
         + this.transitionLength
         + " | Start Value: "
         + this.animationStartValue
         + " | End Value: "
         + this.animationEndValue;
   }
}
