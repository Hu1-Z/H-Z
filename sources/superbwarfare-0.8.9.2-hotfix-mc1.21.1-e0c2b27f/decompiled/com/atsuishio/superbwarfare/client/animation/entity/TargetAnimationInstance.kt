package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine
import com.maydaymemory.mae.control.statemachine.IAnimationState

public class TargetAnimationInstance(entity: TargetEntity) {
   public final val context: TargetContext
   private final val stateMachine: AnimationStateMachine<TargetContext>

   init {
      this.context = TargetContext(entity)
      this.stateMachine = AnimationStateMachine(TargetStates.INSTANCE.INIT as IAnimationState, this.context, { 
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
