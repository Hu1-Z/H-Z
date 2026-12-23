package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.living.SenpaiEntity
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine
import com.maydaymemory.mae.control.statemachine.IAnimationState

public class SenpaiAnimationInstance(entity: SenpaiEntity) {
   public final val context: SenpaiContext
   private final val stateMachine: AnimationStateMachine<SenpaiContext>

   init {
      this.context = SenpaiContext(entity)
      this.stateMachine = AnimationStateMachine(SenpaiStates.INSTANCE.INIT as IAnimationState, this.context, { 
         System.nanoTime()
      })
   }

   public fun tick() {
      this.stateMachine.tick()
      this.context.tick()
   }

   public fun getPose(): Pose {
      val var10000: Pose = this.stateMachine.getPose()
      return var10000
   }
}
