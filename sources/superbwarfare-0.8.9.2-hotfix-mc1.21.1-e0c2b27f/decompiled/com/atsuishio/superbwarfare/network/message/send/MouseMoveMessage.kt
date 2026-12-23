package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class MouseMoveMessage(speedX: Double, speedY: Double) : ServerPacketPayload {
   public final val speedX: Double
   public final val speedY: Double

   init {
      this.speedX = speedX
      this.speedY = speedY
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val entity: Entity = player.getVehicle()
      if (entity is VehicleEntity) {
         (entity as VehicleEntity).mouseInput(this.speedX, this.speedY)
      }

      val stack: ItemStack = player.getMainHandItem()
      val tag: CompoundTag = NBTTool.getTag(stack)
      if (stack.is(ModItems.MONITOR.get() as Item) && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
         val var10000: Level = player.level()
         val var10001: java.lang.String = tag.getString("LinkedDrone")
         val drone: DroneEntity = EntityFindUtil.findDrone(var10000, var10001)
         if (drone != null) {
            drone.mouseInput(this.speedX, this.speedY)
         }
      }
   }

   public operator fun component1(): Double {
      return this.speedX
   }

   public operator fun component2(): Double {
      return this.speedY
   }

   public fun copy(speedX: Double = this.speedX, speedY: Double = this.speedY): MouseMoveMessage {
      return MouseMoveMessage(speedX, speedY)
   }

   public override fun toString(): String {
      return "MouseMoveMessage(speedX=${this.speedX}, speedY=${this.speedY})"
   }

   public override fun hashCode(): Int {
      return java.lang.Double.hashCode(this.speedX) * 31 + java.lang.Double.hashCode(this.speedY)
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is MouseMoveMessage
            && java.lang.Double.compare(this.speedX, (other as MouseMoveMessage).speedX) == 0
            && java.lang.Double.compare(this.speedY, (other as MouseMoveMessage).speedY) == 0
         }
   }

   public companion object {
      public fun serializer(): KSerializer<MouseMoveMessage> {
         return MouseMoveMessage.$serializer.INSTANCE as KSerializer<MouseMoveMessage>
      }
   }
}
