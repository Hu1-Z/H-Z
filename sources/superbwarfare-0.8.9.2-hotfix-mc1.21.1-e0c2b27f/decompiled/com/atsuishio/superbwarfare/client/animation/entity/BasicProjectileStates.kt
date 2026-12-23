package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState.Builder
import com.maydaymemory.mae.control.statemachine.IAnimationState

public object BasicProjectileStates {
   public final val INIT: SimpleAnimationState<BasicProjectileContext<*>>
   public final val IDLE: SimpleAnimationState<BasicProjectileContext<*>>
   public final val START: SimpleAnimationState<BasicProjectileContext<*>>
   public final val TO_IDLE: SimpleTransition<BasicProjectileContext<*>>
   public final val TO_START: SimpleTransition<BasicProjectileContext<*>>

   @JvmStatic
   fun {
      var var10000: SimpleAnimationState = Builder().evaluatePose({ it: BasicProjectileContext ->
         it.getPose()
      }).build()
      INIT = var10000
      var10000 = Builder().evaluatePose({ it: BasicProjectileContext ->
         it.getPose()
      }).build()
      IDLE = var10000
      var10000 = Builder().evaluatePose({ it: BasicProjectileContext ->
         it.getPose()
      }).build()
      START = var10000
      var var0: SimpleTransition = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder()
         .predicate({ it: BasicProjectileContext ->
            it.loop
         })
         .target(IDLE as IAnimationState)
         .from(arrayOf(INIT))
         .afterTrigger({ it: BasicProjectileContext ->
            it.playAnimation("animation.projectile.idle", AnimationPlayType.LOOP)
         })
         .build()
         TO_IDLE = var0
      var0 = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder().predicate({ it: BasicProjectileContext ->
         !it.loop
      }).target(START as IAnimationState).from(arrayOf(INIT)).afterTrigger({ it: BasicProjectileContext ->
         it.playAnimation("animation.projectile.start", AnimationPlayType.PLAY_ONCE_HOLD)
      }).build()
      TO_START = var0
   }
}
