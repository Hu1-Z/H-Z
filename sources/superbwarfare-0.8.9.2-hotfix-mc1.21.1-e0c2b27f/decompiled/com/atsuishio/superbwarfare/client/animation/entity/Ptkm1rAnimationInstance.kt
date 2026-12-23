package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.projectile.Ptkm1rEntity
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine
import com.maydaymemory.mae.control.statemachine.IAnimationState

public class Ptkm1rAnimationInstance(entity: Ptkm1rEntity) {
   public final val context: Ptkm1rContext
   private final val stateMachine: AnimationStateMachine<BasicEntityContext<Ptkm1rEntity>>

   init {
      this.context = Ptkm1rContext(entity)
      this.stateMachine = AnimationStateMachine(Ptkm1rStates.INSTANCE.INIT as IAnimationState, this.context, { 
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
