package com.atsuishio.superbwarfare.client.model.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import software.bernie.geckolib.animation.AnimationState
import software.bernie.geckolib.cache.object.GeoBone

public class DroneModel : VehicleModel<DroneEntity> {
   public override fun collectTransform(boneName: String): TransformContext<DroneEntity>? {
      when (boneName.hashCode()) {
         -787750507 -> {
            if (boneName.equals("wingBL")) {
               return { bone: GeoBone, var1: DroneEntity, var2: AnimationState ->
                  bone.setRotY((float)(System.currentTimeMillis() % (long)36000000) / 12.0F)
               }
            }
         }
         -787750501 -> {
            if (boneName.equals("wingBR")) {
               return { bone: GeoBone, var1: DroneEntity, var2: AnimationState ->
                  bone.setRotY((float)(System.currentTimeMillis() % (long)36000000) / 12.0F)
               }
            }
         }
         -787750383 -> {
            if (boneName.equals("wingFL")) {
               return { bone: GeoBone, var1: DroneEntity, var2: AnimationState ->
                  bone.setRotY((float)(System.currentTimeMillis() % (long)36000000) / 12.0F)
               }
            }
         }
         -787750377 -> {
            if (boneName.equals("wingFR")) {
               return { bone: GeoBone, var1: DroneEntity, var2: AnimationState ->
                  bone.setRotY((float)(System.currentTimeMillis() % (long)36000000) / 12.0F)
               }
            }
         }
         else -> {}
      }

      return super.collectTransform(boneName)
   }
}
