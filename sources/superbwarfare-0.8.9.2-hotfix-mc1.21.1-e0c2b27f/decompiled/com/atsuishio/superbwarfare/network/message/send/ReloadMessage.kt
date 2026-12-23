package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.GunEventHandler
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

public object ReloadMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val vehicle: Entity = player.getVehicle()
      if (vehicle is VehicleEntity && (vehicle as VehicleEntity).hasWeapon((vehicle as VehicleEntity).getSeatIndex(player as Entity))) {
         (vehicle as VehicleEntity).modifyGunData((vehicle as VehicleEntity).getSeatIndex(player as Entity), { data: GunData ->
            GunEventHandler.tryStartReload$default(GunEventHandler.INSTANCE, (`$vehicle` as VehicleEntity).ammoSupplier, data, false, 4, null)
         })
      } else {
         val stack: ItemStack = player.getMainHandItem()
         if (stack.getItem() is GunItem) {
            val var10000: GunEventHandler = GunEventHandler.INSTANCE
            val var10001: Entity = player as Entity
            val var10002: GunData.Companion = GunData.Companion
            GunEventHandler.tryStartReload$default(var10000, var10001, GunData.Companion.from$default(var10002, stack, null, 2, null), false, 4, null)
         }
      }
   }
}
