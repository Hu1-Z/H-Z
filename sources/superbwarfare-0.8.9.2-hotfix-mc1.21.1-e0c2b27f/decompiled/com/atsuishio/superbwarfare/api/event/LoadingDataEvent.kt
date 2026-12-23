package com.atsuishio.superbwarfare.api.event

import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import org.jetbrains.annotations.ApiStatus.AvailableSince

@AvailableSince("0.8.9")
public open class LoadingDataEvent<T> private constructor(id: String, data: Any) : Event, ICancellableEvent {
   public final val id: String

   public final var data: Any
      internal set

   init {
      this.id = id
      this.data = (T)data
   }

   public class Gun(id: String, data: DefaultGunData) : LoadingDataEvent(id, data)

   public class Vehicle(id: String, data: DefaultVehicleData) : LoadingDataEvent(id, data)
}
