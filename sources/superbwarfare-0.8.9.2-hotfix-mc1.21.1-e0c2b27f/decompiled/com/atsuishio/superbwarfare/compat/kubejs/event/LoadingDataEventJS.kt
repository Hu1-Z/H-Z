package com.atsuishio.superbwarfare.compat.kubejs.event

import com.atsuishio.superbwarfare.api.event.LoadingDataEvent
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import dev.latvian.mods.kubejs.event.KubeEvent

public abstract class LoadingDataEventJS : KubeEvent {
   public class Gun(event: LoadingDataEvent.Gun) : LoadingDataEventJS {
      public final val event: LoadingDataEvent.Gun

      public final var id: String
         internal set

      public final var data: DefaultGunData
         internal set

      init {
         this.event = event
         this.id = this.event.getId()
         this.data = this.event.getData() as DefaultGunData
      }
   }

   public class Vehicle(event: LoadingDataEvent.Vehicle) : LoadingDataEventJS {
      public final val event: LoadingDataEvent.Vehicle

      public final var id: String
         internal set

      public final var data: DefaultVehicleData
         internal set

      init {
         this.event = event
         this.id = this.event.getId()
         this.data = this.event.getData() as DefaultVehicleData
      }
   }
}
