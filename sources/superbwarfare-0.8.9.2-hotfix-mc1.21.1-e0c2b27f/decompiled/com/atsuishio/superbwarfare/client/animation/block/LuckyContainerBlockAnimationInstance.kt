package com.atsuishio.superbwarfare.client.animation.block

import com.atsuishio.superbwarfare.block.entity.LuckyContainerBlockEntity
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine
import com.maydaymemory.mae.control.statemachine.IAnimationState

public class LuckyContainerBlockAnimationInstance(entity: LuckyContainerBlockEntity) {
   public final val context: LuckyContainerBlockContext
   private final val stateMachine: AnimationStateMachine<LuckyContainerBlockContext>

   init {
      this.context = LuckyContainerBlockContext(entity)
      this.stateMachine = AnimationStateMachine(LuckyContainerBlockStates.INSTANCE.INIT as IAnimationState, this.context, { 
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
