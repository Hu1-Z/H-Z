package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.projectile.BasicGeoProjectileEntity
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine
import com.maydaymemory.mae.control.statemachine.IAnimationState
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

public open class BasicProjectileAnimationInstance<T extends Entity & BasicGeoProjectileEntity>(entity: Any, loop: Boolean = ...) {
   public final val context: BasicProjectileContext<Any>
   private final val stateMachine: AnimationStateMachine<BasicProjectileContext<*>>

   init {
      this.context = BasicProjectileContext<>((T)entity, this.getAnimationLocation((T)entity), loop)
      this.stateMachine = AnimationStateMachine(BasicProjectileStates.INSTANCE.INIT as IAnimationState, this.context, { 
         System.nanoTime()
      })
   }

   public fun tick() {
      this.context.tick()
      this.stateMachine.tick()
   }

   public fun getPose(): Pose {
      val var10000: Pose = this.stateMachine.getPose()
      return var10000
   }

   public open fun getAnimationLocation(entity: Any): ResourceLocation {
      val var10000: java.lang.String = entity.getType().getDescriptionId()
      val var2: java.util.List = StringsKt.split$default(var10000, arrayOf("."), false, 0, 6, null)
      val var7: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
         var2.get(1) as java.lang.String, "animations/bedrock/projectile/${var2.get(2) as java.lang.String}.animation.json"
      )
      return var7
   }
}
