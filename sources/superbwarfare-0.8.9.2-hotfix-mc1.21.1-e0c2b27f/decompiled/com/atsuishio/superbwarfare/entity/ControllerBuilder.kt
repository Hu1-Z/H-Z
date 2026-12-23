package com.atsuishio.superbwarfare.entity

import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.animation.AnimationController
import software.bernie.geckolib.animation.AnimationState
import software.bernie.geckolib.animation.PlayState
import software.bernie.geckolib.animation.RawAnimation
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar

public class ControllerBuilder<T extends GeoAnimatable>(animatable: Any, data: ControllerRegistrar) {
   public final val animatable: Any
   public final val data: ControllerRegistrar

   init {
      this.animatable = (T)animatable
      this.data = data
   }

   public operator fun String.invoke(transitionTickTime: Int = 0, animationHandler: (AnimationState<Any>) -> PlayState) {
      this.add(`$this$invoke`, transitionTickTime, animationHandler)
   }

   public fun add(name: String, transitionTickTime: Int = 0, animationHandler: (AnimationState<Any>) -> PlayState) {
      this.data.add(AnimationController(this.animatable, name, transitionTickTime, { it: AnimationState ->
         `$animationHandler`(it) as PlayState
      }))
   }

   public fun <T : GeoAnimatable> AnimationState<T>.thenPlay(name: String): PlayState {
      val var10000: PlayState = `$this$thenPlay`.setAndContinue(RawAnimation.begin().thenPlay(name))
      return var10000
   }

   public fun <T : GeoAnimatable> AnimationState<T>.thenLoop(name: String): PlayState {
      val var10000: PlayState = `$this$thenLoop`.setAndContinue(RawAnimation.begin().thenLoop(name))
      return var10000
   }
}
