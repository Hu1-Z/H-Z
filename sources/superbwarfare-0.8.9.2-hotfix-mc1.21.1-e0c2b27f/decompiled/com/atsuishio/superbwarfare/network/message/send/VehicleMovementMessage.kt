package com.atsuishio.superbwarfare.network.message.send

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
public data class VehicleMovementMessage(keys: Short) : ServerPacketPayload {
   public final val keys: Short

   init {
      this.keys = keys
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val entity: Entity = player.getVehicle()
      val stack: ItemStack = player.getMainHandItem()
      val tag: CompoundTag = NBTTool.getTag(stack)
      var var8: VehicleEntity
      if (entity is VehicleEntity && (entity as VehicleEntity).getFirstPassenger() === player) {
         var8 = entity as VehicleEntity
      } else {
         if (!stack.is(ModItems.MONITOR.get() as Item) || !tag.getBoolean("Using") || !tag.getBoolean("Linked")) {
            return
         }

         val var10000: Level = player.level()
         val var10001: java.lang.String = tag.getString("LinkedDrone")
         var8 = EntityFindUtil.findDrone(var10000, var10001)
         if (var8 == null) {
            return
         }

         var8 = var8
      }

      var8.processInput(this.keys)
   }

   public operator fun component1(): Short {
      return this.keys
   }

   public fun copy(keys: Short = this.keys): VehicleMovementMessage {
      return VehicleMovementMessage(keys)
   }

   public override fun toString(): String {
      return "VehicleMovementMessage(keys=${this.keys})"
   }

   public override fun hashCode(): Int {
      return java.lang.Short.hashCode(this.keys)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is VehicleMovementMessage && this.keys == (other as VehicleMovementMessage).keys
      }
   }

   public companion object {
      public fun serializer(): KSerializer<VehicleMovementMessage> {
         return VehicleMovementMessage.$serializer.INSTANCE as KSerializer<VehicleMovementMessage>
      }
   }
}
