package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine
import com.maydaymemory.mae.control.statemachine.IAnimationState

public class DPSGeneratorAnimationInstance(entity: DPSGeneratorEntity) {
   public final val context: DPSGeneratorContext
   private final val stateMachine: AnimationStateMachine<DPSGeneratorContext>

   init {
      this.context = DPSGeneratorContext(entity)
      this.stateMachine = AnimationStateMachine(DPSGeneratorStates.INSTANCE.INIT as IAnimationState, this.context, { 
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
