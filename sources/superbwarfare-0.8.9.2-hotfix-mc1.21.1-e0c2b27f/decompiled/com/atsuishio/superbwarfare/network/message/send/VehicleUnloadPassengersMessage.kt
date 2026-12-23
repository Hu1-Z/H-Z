package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.google.common.collect.ImmutableList
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nVehicleUnloadPassengersMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleUnloadPassengersMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/VehicleUnloadPassengersMessage\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,39:1\n543#2,6:40\n*S KotlinDebug\n*F\n+ 1 VehicleUnloadPassengersMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/VehicleUnloadPassengersMessage\n*L\n34#1:40,6\n*E\n"])
public data class VehicleUnloadPassengersMessage(unloadAll: Boolean = false) : ServerPacketPayload {
   public final val unloadAll: Boolean

   init {
      this.unloadAll = unloadAll
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      var lastPassenger: Entity = player.getVehicle()
      val var10000: VehicleEntity = lastPassenger as? VehicleEntity
      if ((lastPassenger as? VehicleEntity) != null) {
         if (var10000.getFirstPassenger() == player) {
            if (this.unloadAll) {
               val var16: ImmutableList = var10000.passengers

               for (`$this$lastOrNull$iv` in CollectionsKt.toList(var16 as java.lang.Iterable)) {
                  if (!(`$this$lastOrNull$iv` == player)) {
                     `$this$lastOrNull$iv`.stopRiding()
                  }
               }
            } else {
               val var17: ImmutableList = var10000.passengers
               val var15: java.util.List = CollectionsKt.toList(var17 as java.lang.Iterable)
               val `iterator$iv`: java.util.ListIterator = var15.listIterator(var15.size())

               run label66@{
                  while (`iterator$iv`.hasPrevious()) {
                     val `element$iv`: Any = `iterator$iv`.previous()
                     if (!(`element$iv` as Entity == player)) {
                        var18 = `element$iv`
                        return@label66
                     }
                  }

                  var18 = null
               }

               lastPassenger = var18 as Entity
               if (var18 as Entity != null) {
                  lastPassenger.stopRiding()
               }
            }
         }
      }
   }

   public operator fun component1(): Boolean {
      return this.unloadAll
   }

   public fun copy(unloadAll: Boolean = this.unloadAll): VehicleUnloadPassengersMessage {
      return VehicleUnloadPassengersMessage(unloadAll)
   }

   public override fun toString(): String {
      return "VehicleUnloadPassengersMessage(unloadAll=${this.unloadAll})"
   }

   public override fun hashCode(): Int {
      return java.lang.Boolean.hashCode(this.unloadAll)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is VehicleUnloadPassengersMessage && this.unloadAll == (other as VehicleUnloadPassengersMessage).unloadAll
      }
   }

   fun VehicleUnloadPassengersMessage() {
      this(false, 1, null)
   }

   public companion object {
      public fun serializer(): KSerializer<VehicleUnloadPassengersMessage> {
         return VehicleUnloadPassengersMessage.$serializer.INSTANCE as KSerializer<VehicleUnloadPassengersMessage>
      }
   }
}
