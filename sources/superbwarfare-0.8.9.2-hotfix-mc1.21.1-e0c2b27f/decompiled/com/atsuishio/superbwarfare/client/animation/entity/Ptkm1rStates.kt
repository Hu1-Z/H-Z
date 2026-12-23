package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.entity.projectile.Ptkm1rEntity
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState.Builder
import com.maydaymemory.mae.control.statemachine.IAnimationState

public object Ptkm1rStates {
   public final val INIT: SimpleAnimationState<BasicEntityContext<Ptkm1rEntity>>
   public final val DEPLOYED: SimpleAnimationState<BasicEntityContext<Ptkm1rEntity>>
   public final val INIT_TRANS: SimpleTransition<BasicEntityContext<Ptkm1rEntity>>

   @JvmStatic
   fun {
      var var10000: SimpleAnimationState = Builder().evaluatePose({ it: BasicEntityContext ->
         it.getPose()
      }).build()
      INIT = var10000
      var10000 = Builder().evaluatePose({ it: BasicEntityContext ->
         it.getPose()
      }).build()
      DEPLOYED = var10000
      val var0: SimpleTransition = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder()
         .predicate({ it: BasicEntityContext ->
            true
         })
         .target(DEPLOYED as IAnimationState)
         .from(arrayOf(INIT))
         .afterTrigger({ it: BasicEntityContext ->
            it.playAnimation("animation.ptkm_1r.deploy", AnimationPlayType.PLAY_ONCE_HOLD)
         })
         .build()
         INIT_TRANS = var0
   }
}
