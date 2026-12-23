package com.atsuishio.superbwarfare.client.animation.block

import com.atsuishio.superbwarfare.block.entity.SmallContainerBlockEntity
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine
import com.maydaymemory.mae.control.statemachine.IAnimationState

public class SmallContainerBlockAnimationInstance(entity: SmallContainerBlockEntity) {
   public final val context: SmallContainerBlockContext
   private final val stateMachine: AnimationStateMachine<SmallContainerBlockContext>

   init {
      this.context = SmallContainerBlockContext(entity)
      this.stateMachine = AnimationStateMachine(SmallContainerBlockStates.INSTANCE.INIT as IAnimationState, this.context, { 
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
