package com.atsuishio.superbwarfare.client.animation.block

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState.Builder
import com.maydaymemory.mae.control.statemachine.IAnimationState

public object SmallContainerBlockStates {
   public final val INIT: SimpleAnimationState<SmallContainerBlockContext>
   public final val OPEN: SimpleAnimationState<SmallContainerBlockContext>
   public final val INIT_TRANS: SimpleTransition<SmallContainerBlockContext>

   @JvmStatic
   fun {
      var var10000: SimpleAnimationState = Builder().evaluatePose({ it: SmallContainerBlockContext ->
         it.getPose()
      }).build()
      INIT = var10000
      var10000 = Builder().evaluatePose({ it: SmallContainerBlockContext ->
         it.getPose()
      }).build()
      OPEN = var10000
      val var0: SimpleTransition = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder()
         .predicate({ it: SmallContainerBlockContext ->
            it.isOpen()
         })
         .target(OPEN as IAnimationState)
         .from(arrayOf(INIT))
         .afterTrigger({ it: SmallContainerBlockContext ->
            it.playAnimation("animation.container.open", AnimationPlayType.PLAY_ONCE_HOLD)
         })
         .build()
         INIT_TRANS = var0
   }
}
