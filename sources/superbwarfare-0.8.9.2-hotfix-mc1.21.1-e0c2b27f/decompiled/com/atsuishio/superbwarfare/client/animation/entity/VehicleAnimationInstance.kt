package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.entity.vehicle.BasicGeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.maydaymemory.mae.basic.Pose
import net.minecraft.resources.ResourceLocation

public open class VehicleAnimationInstance<T extends VehicleEntity & BasicGeoVehicleEntity>(entity: Any, location: ResourceLocation) {
   public final val context: VehicleAnimationContext<Any>

   init {
      this.context = VehicleAnimationContext<>((T)entity, location)
   }

   public open fun fire(weaponName: String, index: Int) {
      this.context.fire(weaponName, index)
   }

   public open fun tick() {
      this.context.tick()
   }

   public open fun getPose(): Pose {
      return this.context.getPose()
   }

   public companion object {
      public fun <T> create(entity: T): VehicleAnimationInstance<T>? where T : VehicleEntity, T : BasicGeoVehicleEntity {
         val var10000: ResourceLocation = VehicleResource.Companion.compute(entity).animation
         return if (var10000 == null) null else VehicleAnimationInstance<>((T)entity, var10000)
      }
   }
}
