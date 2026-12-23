package com.atsuishio.superbwarfare.client.animation.block

import com.atsuishio.superbwarfare.block.entity.ContainerBlockEntity
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine
import com.maydaymemory.mae.control.statemachine.IAnimationState

public class ContainerBlockAnimationInstance(entity: ContainerBlockEntity) {
   public final val context: ContainerBlockContext
   private final val stateMachine: AnimationStateMachine<ContainerBlockContext>

   init {
      this.context = ContainerBlockContext(entity)
      this.stateMachine = AnimationStateMachine(ContainerBlockStates.INSTANCE.INIT as IAnimationState, this.context, { 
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
