package com.atsuishio.superbwarfare.compat.coldsweat

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.momosoftworks.coldsweat.api.util.Temperature
import com.momosoftworks.coldsweat.api.util.Temperature.Trait
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.neoforged.fml.ModList
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre

public object ColdSweatCompatHandler {
   @JvmStatic
   public fun onPlayerInVehicle(event: Pre) {
      val var10000: Player = event.getEntity()
      if (var10000 != null) {
         val vehicle: Entity = var10000.getVehicle()
         if (vehicle is VehicleEntity
            && (vehicle as VehicleEntity).hasEnergyStorage()
            && (vehicle as VehicleEntity).isEnclosed((vehicle as VehicleEntity).getSeatIndex(var10000 as Entity))
            && (vehicle as VehicleEntity).energy > 0) {
            Temperature.set(var10000 as LivingEntity, Trait.CORE, 1.0)
         }
      }
   }

   public fun hasMod(): Boolean {
      return ModList.get().isLoaded("cold_sweat")
   }
}
