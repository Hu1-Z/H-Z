package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.event.GunEventHandler
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class FireKeyMessage(type: Int, power: Double, zoom: Boolean) : ServerPacketPayload {
   public final val type: Int
   public final val power: Double
   public final val zoom: Boolean

   init {
      this.type = type
      this.power = power
      this.zoom = zoom
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      if (!player.isSpectator()) {
         val stack: ItemStack = player.getMainHandItem()
         if (stack.getItem() is GunItem) {
            val var10000: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
            if (this.type == 0) {
               data.item.onFireKeyPress(data, player as Player, this.zoom)
            } else if (this.type == 1) {
               data.item.onFireKeyRelease(data, player as Player, this.power, this.zoom)
               Mod.Companion.queueServerWork(4, { 
                  val var10001: Player = `$player` as Player
                  `this$0`.handleGunBolt(var10001, `$stack`)
               })
            }

            data.save()
         }
      }
   }

   private fun handleGunBolt(player: Player, stack: ItemStack) {
      if (stack.getItem() is GunItem) {
         val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
         if (data.get(GunProp.BOLT_ACTION_TIME).intValue() > 0
            && data.hasEnoughAmmoToShoot(player as Entity)
            && data.bolt.actionTimer.get() == 0
            && !data.reloading()
            && !data.charging()
            && !player.getCooldowns().isOnCooldown(stack.getItem())
            && data.bolt.needed.get()) {
            data.startBolt()
            GunEventHandler.INSTANCE.playGunBoltSounds(player as Entity, data)
         }
      }
   }

   public operator fun component1(): Int {
      return this.type
   }

   public operator fun component2(): Double {
      return this.power
   }

   public operator fun component3(): Boolean {
      return this.zoom
   }

   public fun copy(type: Int = this.type, power: Double = this.power, zoom: Boolean = this.zoom): FireKeyMessage {
      return FireKeyMessage(type, power, zoom)
   }

   public override fun toString(): String {
      return "FireKeyMessage(type=${this.type}, power=${this.power}, zoom=${this.zoom})"
   }

   public override fun hashCode(): Int {
      return (Integer.hashCode(this.type) * 31 + java.lang.Double.hashCode(this.power)) * 31 + java.lang.Boolean.hashCode(this.zoom)
   }

   public override operator fun equals(other: Any?): Boolean {
      label34@
      if (this === other) {
         return true
      } else {
         return other is FireKeyMessage
            && this.type == (other as FireKeyMessage).type
            && java.lang.Double.compare(this.power, (other as FireKeyMessage).power) == 0
            && this.zoom == (other as FireKeyMessage).zoom
         }
   }

   public companion object {
      public fun serializer(): KSerializer<FireKeyMessage> {
         return FireKeyMessage.$serializer.INSTANCE as KSerializer<FireKeyMessage>
      }
   }
}
