package com.atsuishio.superbwarfare.client.animation

import java.util.function.Function
import net.minecraft.util.Mth

public open class AnimationTimer(forwardDuration: Long, backwardDuration: Long = forwardDuration) {
   private final val forwardDuration: Long
   private final val backwardDuration: Long
   private final var startTime: Long
   private final var forwardDirection: Boolean
   private final var initialized: Boolean
   private final var playFromStart: Boolean

   public final var forwardAnimationCurve: Function<Double, Double>
      private set

   public final var backwardAnimationCurve: Function<Double, Double>
      private set

   init {
      this.forwardDuration = forwardDuration
      this.backwardDuration = backwardDuration
      this.forwardDirection = true
      this.forwardAnimationCurve = AnimationCurves.LINEAR
      this.backwardAnimationCurve = AnimationCurves.LINEAR
   }

   public fun animation(animationCurve: Function<Double, Double>): AnimationTimer {
      val `$this$animation_u24lambda_u240`: AnimationTimer = this
      this.forwardAnimationCurve = animationCurve
      `$this$animation_u24lambda_u240`.backwardAnimationCurve = animationCurve
      return this
   }

   public fun forwardAnimation(animationCurve: Function<Double, Double>): AnimationTimer {
      this.forwardAnimationCurve = animationCurve
      return this
   }

   public fun backwardAnimation(animationCurve: Function<Double, Double>): AnimationTimer {
      this.backwardAnimationCurve = animationCurve
      return this
   }

   public final val isForward: Boolean
      public final get() {
         return this.forwardDirection
      }


   public fun getProgress(currentTime: Long): Float {
      return if (this.forwardDirection)
         (float)this.forwardAnimationCurve.apply(Mth.clamp((double)this.getElapsedTime(currentTime) / (double)this.forwardDuration, 0.0, 1.0)).doubleValue()
         else
         1
            - (float)this.backwardAnimationCurve
               .apply(Mth.clamp((double)1 - (double)this.getElapsedTime(currentTime) / (double)this.backwardDuration, 0.0, 1.0))
               .doubleValue()
            }

   private fun getElapsedTime(currentTime: Long): Long {
      if (!this.initialized) {
         return if (this.playFromStart) 0L else (if (this.forwardDirection) this.forwardDuration else this.backwardDuration)
      } else {
         return if (this.forwardDirection)
            Math.min(this.forwardDuration, currentTime - this.startTime)
            else
            Math.min(this.backwardDuration, Math.max(0L, this.startTime - currentTime))
         }
   }

   public fun finished(currentTime: Long): Boolean {
      return this.getElapsedTime(currentTime) >= (if (this.forwardDirection) this.forwardDuration else this.backwardDuration)
   }

   public fun begin() {
      this.initialized = false
      this.playFromStart = true
   }

   public fun end() {
      this.initialized = false
      this.playFromStart = false
   }

   public fun forward(currentTime: Long) {
      if (!this.initialized) {
         this.initialized = true
         this.startTime = currentTime + (if (this.playFromStart) 0L else this.forwardDuration)
      } else if (!this.forwardDirection) {
         this.startTime = (long)(currentTime - (double)this.getElapsedTime(currentTime) / this.backwardDuration * this.forwardDuration)
      }

      this.forwardDirection = true
   }

   public fun beginForward(currentTime: Long) {
      this.begin()
      this.forward(currentTime)
   }

   public fun endForward(currentTime: Long) {
      this.end()
      this.forward(currentTime)
   }

   public fun backward(currentTime: Long) {
      if (!this.initialized) {
         this.initialized = true
         this.startTime = currentTime + (if (this.playFromStart) this.backwardDuration else 0L)
      } else if (this.forwardDirection) {
         this.startTime = (long)(currentTime + (double)this.getElapsedTime(currentTime) / this.forwardDuration * this.backwardDuration)
      }

      this.forwardDirection = false
   }

   public fun beginBackward(currentTime: Long) {
      this.begin()
      this.backward(currentTime)
   }

   public fun endBackward(currentTime: Long) {
      this.end()
      this.backward(currentTime)
   }

   public fun lerp(start: Float, end: Float, currentTime: Long): Float {
      return Mth.lerp(this.getProgress(currentTime), start, end)
   }

   public companion object {
      public fun createTimers(size: Int, duration: Long): Array<AnimationTimer> {
         return this.createTimers(size, duration, AnimationCurves.LINEAR)
      }

      public fun createTimers(size: Int, duration: Long, animationCurve: Function<Double, Double>): Array<AnimationTimer> {
         return this.createTimers(size, duration, animationCurve, animationCurve)
      }

      public fun createTimers(size: Int, duration: Long, forwardAnimationCurve: Function<Double, Double>, backwardAnimationCurve: Function<Double, Double>): Array<
            AnimationTimer
         > {
         return this.createTimers(size, duration, duration, forwardAnimationCurve, backwardAnimationCurve)
      }

      public fun createTimers(
         size: Int,
         forwardDuration: Long,
         backwardDuration: Long,
         forwardAnimationCurve: Function<Double, Double>,
         backwardAnimationCurve: Function<Double, Double>
      ): Array<AnimationTimer> {
         val timers: Array<AnimationTimer> = arrayOfNulls(size)
         val currentTime: Long = System.currentTimeMillis()

         repeat(size) { i ->
            timers[i] = AnimationTimer(forwardDuration, backwardDuration).forwardAnimation(forwardAnimationCurve).backwardAnimation(backwardAnimationCurve)
            val var10000: AnimationTimer = timers[i]
            var10000.endBackward(currentTime)
         }

         return timers
      }
   }
}
