package com.atsuishio.superbwarfare.client.animation.block

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState.Builder
import com.maydaymemory.mae.control.statemachine.IAnimationState

public object ContainerBlockStates {
   public final val INIT: SimpleAnimationState<ContainerBlockContext>
   public final val OPEN: SimpleAnimationState<ContainerBlockContext>
   public final val INIT_TRANS: SimpleTransition<ContainerBlockContext>

   @JvmStatic
   fun {
      var var10000: SimpleAnimationState = Builder().evaluatePose({ it: ContainerBlockContext ->
         it.getPose()
      }).build()
      INIT = var10000
      var10000 = Builder().evaluatePose({ it: ContainerBlockContext ->
         it.getPose()
      }).build()
      OPEN = var10000
      val var0: SimpleTransition = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder()
         .predicate({ it: ContainerBlockContext ->
            it.isOpen()
         })
         .target(OPEN as IAnimationState)
         .from(arrayOf(INIT))
         .afterTrigger({ it: ContainerBlockContext ->
            it.playAnimation("animation.container.open", AnimationPlayType.PLAY_ONCE_HOLD)
         })
         .build()
         INIT_TRANS = var0
   }
}
