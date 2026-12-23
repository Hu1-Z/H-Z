package com.atsuishio.superbwarfare.compat.kubejs.event

import com.atsuishio.superbwarfare.api.event.LoadingJsonEvent
import com.atsuishio.superbwarfare.api.event.LoadingDataEvent.Gun
import com.atsuishio.superbwarfare.api.event.LoadingDataEvent.Vehicle
import dev.latvian.mods.kubejs.event.EventGroup
import dev.latvian.mods.kubejs.event.EventHandler
import net.neoforged.bus.api.SubscribeEvent

public object SbwKJSEventHandler {
   public final val GROUP: EventGroup
   public final val LOADING_DATA_GUN: EventHandler
   public final val LOADING_DATA_VEHICLE: EventHandler
   public final val LOADING_JSON: EventHandler

   @SubscribeEvent
   public fun fireLoadingDataGunEvent(event: Gun) {
      if (LOADING_DATA_GUN.hasListeners()) {
         LOADING_DATA_GUN.post(LoadingDataEventJS.Gun(event)).applyCancel(event)
      }
   }

   @SubscribeEvent
   public fun fireLoadingDataVehicleEvent(event: Vehicle) {
      if (LOADING_DATA_VEHICLE.hasListeners()) {
         LOADING_DATA_VEHICLE.post(LoadingDataEventJS.Vehicle(event)).applyCancel(event)
      }
   }

   @SubscribeEvent
   public fun fireLoadingDataEvent(event: LoadingJsonEvent) {
      if (LOADING_JSON.hasListeners()) {
         LOADING_JSON.post(LoadingJsonEventJS(event)).applyCancel(event)
      }
   }

   @JvmStatic
   fun {
      val var10000: EventGroup = EventGroup.of("SuperbWarfareEvents")
      GROUP = var10000
      val var0: EventHandler = GROUP.server("loadingDataGun", { 
         LoadingDataEventJS.Gun::class.java
      })
      LOADING_DATA_GUN = var0
      val var1: EventHandler = GROUP.server("loadingDataVehicle", { 
         LoadingDataEventJS.Vehicle::class.java
      })
      LOADING_DATA_VEHICLE = var1
      val var2: EventHandler = GROUP.server("loadingJson", { 
         LoadingJsonEventJS::class.java
      })
      LOADING_JSON = var2
   }
}
