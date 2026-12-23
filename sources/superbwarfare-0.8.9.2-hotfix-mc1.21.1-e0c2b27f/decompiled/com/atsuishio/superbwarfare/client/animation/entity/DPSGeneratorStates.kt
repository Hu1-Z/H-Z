package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState.Builder
import com.maydaymemory.mae.control.statemachine.IAnimationState

public object DPSGeneratorStates {
   public final val INIT: SimpleAnimationState<DPSGeneratorContext>
   public final val IDLE: SimpleAnimationState<DPSGeneratorContext>
   public final val DOWN: SimpleAnimationState<DPSGeneratorContext>
   public final val INIT_TRANS: SimpleTransition<DPSGeneratorContext>
   public final val TO_IDLE: SimpleTransition<DPSGeneratorContext>
   public final val TO_DOWN: SimpleTransition<DPSGeneratorContext>

   @JvmStatic
   fun {
      var var10000: SimpleAnimationState = Builder().evaluatePose({ it: DPSGeneratorContext ->
         it.getPose()
      }).build()
      INIT = var10000
      var10000 = Builder().evaluatePose({ it: DPSGeneratorContext ->
         it.getPose()
      }).build()
      IDLE = var10000
      var10000 = Builder().evaluatePose({ it: DPSGeneratorContext ->
         it.getPose()
      }).build()
      DOWN = var10000
      var var0: SimpleTransition = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder()
         .predicate({ it: DPSGeneratorContext ->
            true
         })
         .target(IDLE as IAnimationState)
         .from(arrayOf(INIT))
         .afterTrigger({ it: DPSGeneratorContext ->
            it.playAnimation("animation.target.idle", AnimationPlayType.LOOP)
         })
         .build()
         INIT_TRANS = var0
      var0 = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder().predicate({ it: DPSGeneratorContext ->
         !it.isDown()
      }).target(IDLE as IAnimationState).from(arrayOf(DOWN)).afterTrigger({ it: DPSGeneratorContext ->
         it.playAnimation("animation.target.idle", AnimationPlayType.LOOP)
      }).build()
      TO_IDLE = var0
      var0 = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder().predicate({ it: DPSGeneratorContext ->
         it.isDown()
      }).target(DOWN as IAnimationState).from(arrayOf(IDLE)).afterTrigger({ it: DPSGeneratorContext ->
         it.playAnimation("animation.target.down", AnimationPlayType.PLAY_ONCE_HOLD)
      }).build()
      TO_DOWN = var0
   }
}
