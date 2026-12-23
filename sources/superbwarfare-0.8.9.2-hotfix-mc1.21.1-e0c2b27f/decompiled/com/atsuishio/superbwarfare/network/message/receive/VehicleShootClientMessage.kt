package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.api.event.ClientVehicleFireEvent
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nVehicleShootClientMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleShootClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/VehicleShootClientMessage\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,34:1\n1#2:35\n*E\n"])
public data class VehicleShootClientMessage(shooter: UUID, vehicle: UUID, index: Int, weaponName: String = "") : ClientPacketPayload {
   public final val shooter: UUID
   public final val vehicle: UUID
   public final val index: Int
   public final val weaponName: String

   init {
      this.shooter = shooter
      this.vehicle = vehicle
      this.index = index
      this.weaponName = weaponName
   }

   public override fun IPayloadContext.handler() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val var9: Level = var10000.level()
         val var10001: java.lang.String = this.shooter.toString()
         val s: Player = EntityFindUtil.findPlayer(var9, var10001)
         val var10: Level = var10000.level()
         val v: Entity = EntityFindUtil.findEntity(var10, this.vehicle.toString())
         if (v is VehicleEntity) {
            val resolvedShooter: java.lang.CharSequence = this.weaponName
            val name: java.lang.String = (if (this.weaponName.length() == 0) null else resolvedShooter) as java.lang.String
            var var12: Player = s
            if (s == null) {
               var12 = var10000 as Player
            }

            MinecraftUtil.postEvent(ClientVehicleFireEvent(v as VehicleEntity, var12 as Entity, this.index, name))
         }
      }
   }

   public operator fun component1(): UUID {
      return this.shooter
   }

   public operator fun component2(): UUID {
      return this.vehicle
   }

   public operator fun component3(): Int {
      return this.index
   }

   public operator fun component4(): String {
      return this.weaponName
   }

   public fun copy(shooter: UUID = this.shooter, vehicle: UUID = this.vehicle, index: Int = this.index, weaponName: String = this.weaponName): VehicleShootClientMessage {
      return VehicleShootClientMessage(shooter, vehicle, index, weaponName)
   }

   public override fun toString(): String {
      return "VehicleShootClientMessage(shooter=${this.shooter}, vehicle=${this.vehicle}, index=${this.index}, weaponName=${this.weaponName})"
   }

   public override fun hashCode(): Int {
      return ((this.shooter.hashCode() * 31 + this.vehicle.hashCode()) * 31 + Integer.hashCode(this.index)) * 31 + this.weaponName.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is VehicleShootClientMessage
            && this.shooter == (other as VehicleShootClientMessage).shooter
            && this.vehicle == (other as VehicleShootClientMessage).vehicle
            && this.index == (other as VehicleShootClientMessage).index
            && this.weaponName == (other as VehicleShootClientMessage).weaponName
         }
   }

   public companion object {
      public fun serializer(): KSerializer<VehicleShootClientMessage> {
         return VehicleShootClientMessage.$serializer.INSTANCE as KSerializer<VehicleShootClientMessage>
      }
   }
}
