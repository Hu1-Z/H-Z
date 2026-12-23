package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance

public interface BasicGeoVehicleEntity {
   public open fun getAnimationInstance(): VehicleAnimationInstance<*>? {
   }

   public open fun getModelEntries(): List<VehicleModelEntry> {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun getAnimationInstance(`$this`: BasicGeoVehicleEntity): VehicleAnimationInstance<*>? {
         null
      }

      @JvmStatic
      fun getModelEntries(`$this`: BasicGeoVehicleEntity): MutableList<VehicleModelEntry> {
         CollectionsKt.emptyList()
      }
   }
}
