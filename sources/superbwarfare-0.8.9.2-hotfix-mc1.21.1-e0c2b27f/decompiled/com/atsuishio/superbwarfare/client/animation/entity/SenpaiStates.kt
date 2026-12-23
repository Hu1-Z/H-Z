package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.entity.living.SenpaiEntity
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleAnimationState.Builder
import com.maydaymemory.mae.control.statemachine.IAnimationState

public object SenpaiStates {
   public final val INIT: SimpleAnimationState<SenpaiContext>
   public final val IDLE: SimpleAnimationState<SenpaiContext>
   public final val WALK: SimpleAnimationState<SenpaiContext>
   public final val RUN: SimpleAnimationState<SenpaiContext>
   public final val DIE: SimpleAnimationState<SenpaiContext>
   public final val INIT_TRANS: SimpleTransition<SenpaiContext>
   public final val TO_IDLE: SimpleTransition<SenpaiContext>
   public final val TO_WALK: SimpleTransition<SenpaiContext>
   public final val TO_RUN: SimpleTransition<SenpaiContext>
   public final val TO_DIE: SimpleTransition<SenpaiContext>

   @JvmStatic
   fun {
      var var10000: SimpleAnimationState = Builder().evaluatePose({ it: SenpaiContext ->
         it.getPose()
      }).build()
      INIT = var10000
      var10000 = Builder().evaluatePose({ it: SenpaiContext ->
         it.getPose()
      }).build()
      IDLE = var10000
      var10000 = Builder().evaluatePose({ it: SenpaiContext ->
         it.getPose()
      }).build()
      WALK = var10000
      var10000 = Builder().evaluatePose({ it: SenpaiContext ->
         it.getPose()
      }).build()
      RUN = var10000
      var10000 = Builder().evaluatePose({ it: SenpaiContext ->
         it.getPose()
      }).build()
      DIE = var10000
      var var0: SimpleTransition = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder().predicate({ it: SenpaiContext ->
         true
      }).target(IDLE as IAnimationState).from(arrayOf(INIT)).afterTrigger({ it: SenpaiContext ->
         it.playAnimation("animation.senpai.idle", AnimationPlayType.LOOP)
      }).build()
      INIT_TRANS = var0
      var0 = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder().predicate({ it: SenpaiContext ->
         !it.isMoving()
      }).target(IDLE as IAnimationState).from(arrayOf(WALK, RUN)).afterTrigger({ it: SenpaiContext ->
         it.playAnimation("animation.senpai.idle", AnimationPlayType.LOOP)
      }).build()
      TO_IDLE = var0
      var0 = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder().predicate({ it: SenpaiContext ->
         val entity: SenpaiEntity = it.getEntity()
         val limbSwingAmount: Float = entity.walkAnimation.speed(it.getPartialTick())
         (it.isMoving() || !(limbSwingAmount > -0.15F) || !(limbSwingAmount < 0.15F)) && !entity.isAggressive()
      }).target(WALK as IAnimationState).from(arrayOf(RUN, IDLE)).afterTrigger({ it: SenpaiContext ->
         it.playAnimation("animation.senpai.walk", AnimationPlayType.LOOP)
      }).build()
      TO_WALK = var0
      var0 = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder().predicate({ it: SenpaiContext ->
         it.getEntity().isAggressive() && it.isMoving()
      }).target(RUN as IAnimationState).from(arrayOf(WALK, IDLE)).afterTrigger({ it: SenpaiContext ->
         if (it.isRunner()) {
            it.playAnimation("animation.senpai.run2", AnimationPlayType.LOOP)
         } else {
            it.playAnimation("animation.senpai.run", AnimationPlayType.LOOP)
         }
      }).build()
      TO_RUN = var0
      var0 = com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.SimpleTransition.Builder().predicate({ it: SenpaiContext ->
         it.getEntity().isDeadOrDying()
      }).target(DIE as IAnimationState).from(arrayOf(RUN, WALK, IDLE)).afterTrigger({ it: SenpaiContext ->
         it.playAnimation("animation.senpai.die", AnimationPlayType.PLAY_ONCE_HOLD)
      }).build()
      TO_DIE = var0
   }
}
