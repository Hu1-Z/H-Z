package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3

public object VehicleMiscUtils {
   @JvmStatic
   public fun isAmphibious(vehicle: VehicleEntity): Boolean {
      val type: VehicleType = vehicle.vehicleType
      return type === VehicleType.TANK || type === VehicleType.APC || type === VehicleType.AA || type === VehicleType.CAR || type === VehicleType.BOAT
   }

   @JvmStatic
   public fun getDismountOffset(vehicle: VehicleEntity, vehicleWidth: Double, passengerWidth: Double): Vec3 {
      val offset: Double = (vehicleWidth + passengerWidth + 1.0E-5) / 1.75
      val yaw: Float = vehicle.getYRot() + 90.0F
      val x: Float = -Mth.sin(yaw * (float) (Math.PI / 180.0))
      val z: Float = Mth.cos(yaw * (float) (Math.PI / 180.0))
      val n: Float = org.joml.Math.max(org.joml.Math.abs(x), org.joml.Math.abs(z))
      return Vec3(x * offset / n, 0.0, z * offset / n)
   }
}
