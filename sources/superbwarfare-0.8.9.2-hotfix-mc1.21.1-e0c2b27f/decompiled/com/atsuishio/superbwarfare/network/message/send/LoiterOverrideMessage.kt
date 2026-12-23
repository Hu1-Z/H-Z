package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext

public object LoiterOverrideMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val var4: Entity = this.sender(`$this$handler`).getVehicle()
      val var10000: VehicleEntity = var4 as? VehicleEntity
      if ((var4 as? VehicleEntity) != null) {
         if (var10000.computed().engineType === EngineType.AIRCRAFT) {
            if (var10000.loiterActive) {
               var10000.loiterActive = false
            }
         }
      }
   }
}
