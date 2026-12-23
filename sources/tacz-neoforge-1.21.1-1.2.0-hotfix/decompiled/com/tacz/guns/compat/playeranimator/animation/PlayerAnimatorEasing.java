package com.tacz.guns.compat.playeranimator.animation;

import dev.kosmx.playerAnim.core.data.AnimationFormat;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation.AnimationBuilder;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation.KeyFrame;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation.StateCollection;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation.StateCollection.State;
import dev.kosmx.playerAnim.core.util.Ease;
import java.util.Arrays;
import java.util.Objects;

public final class PlayerAnimatorEasing {
   private PlayerAnimatorEasing() {
   }

   public static KeyframeAnimation restoreLegacyEasing(KeyframeAnimation animation) {
      if (animation.animationFormat == AnimationFormat.JSON_MC_ANIM
         && !animation.getBodyParts()
            .values()
            .stream()
            .flatMap(partx -> Arrays.stream(channels(partx)))
            .filter(Objects::nonNull)
            .flatMap(statex -> statex.getKeyFrames().stream())
            .noneMatch(framex -> framex.ease == Ease.CATMULLROM)) {
         AnimationBuilder builder = animation.mutableCopy();

         for (StateCollection part : builder.getBodyParts().values()) {
            for (State state : channels(part)) {
               if (state != null) {
                  for (int index = 0; index < state.length(); index++) {
                     KeyFrame frame = (KeyFrame)state.getKeyFrames().get(index);
                     if (frame.ease == Ease.CATMULLROM) {
                        state.replace(new KeyFrame(frame.tick, frame.value, Ease.INOUTSINE, frame.easingArg), index);
                     }
                  }
               }
            }
         }

         return builder.build();
      } else {
         return animation;
      }
   }

   private static State[] channels(StateCollection part) {
      return new State[]{part.x, part.y, part.z, part.pitch, part.yaw, part.roll, part.bend, part.bendDirection, part.scaleX, part.scaleY, part.scaleZ};
   }
}
