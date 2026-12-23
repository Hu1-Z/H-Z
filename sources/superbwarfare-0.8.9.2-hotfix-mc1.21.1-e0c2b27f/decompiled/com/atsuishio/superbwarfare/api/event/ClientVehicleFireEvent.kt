package com.atsuishio.superbwarfare.api.event

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.neoforged.bus.api.Event
import org.jetbrains.annotations.ApiStatus.AvailableSince

@AvailableSince("0.8.9.1")
public open class ClientVehicleFireEvent(vehicle: VehicleEntity, shooter: Entity, index: Int, weaponName: String? = null) : Event {
   public final val vehicle: VehicleEntity
   public final val shooter: Entity
   public final val index: Int
   public final val weaponName: String?

   init {
      this.vehicle = vehicle
      this.shooter = shooter
      this.index = index
      this.weaponName = weaponName
   }
}
