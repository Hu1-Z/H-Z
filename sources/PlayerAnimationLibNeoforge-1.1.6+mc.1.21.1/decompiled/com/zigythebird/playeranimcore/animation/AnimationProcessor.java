package com.zigythebird.playeranimcore.animation;

import com.zigythebird.playeranimcore.animation.layered.AnimationStack;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import it.unimi.dsi.fastutil.Pair;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public abstract class AnimationProcessor {
   public abstract void handleAnimations(float var1, boolean var2);

   public void tickAnimation(AnimationStack playerAnimManager, AnimationData state) {
      playerAnimManager.getLayers().removeIf(pairx -> pairx.right() == null || ((IAnimation)pairx.right()).canRemove());

      for (Pair<Integer, IAnimation> pair : playerAnimManager.getLayers()) {
         IAnimation animation = (IAnimation)pair.right();
         if (animation.isActive()) {
            animation.setupAnim(state.copy());
         }
      }
   }

   public record QueuedAnimation(Animation animation, Animation.LoopType loopType) {
   }
}
