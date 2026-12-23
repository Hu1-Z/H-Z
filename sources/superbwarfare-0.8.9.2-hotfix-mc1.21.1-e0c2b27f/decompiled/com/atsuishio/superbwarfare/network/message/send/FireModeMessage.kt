package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.SoundTool
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class FireModeMessage(forward: Boolean) : ServerPacketPayload {
   public final val forward: Boolean

   init {
      this.forward = forward
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getMainHandItem()
      if (stack.getItem() is GunItem) {
         val var10000: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
         val selectedFireMode: Int = data.selectedFireMode.get()
         val fireModes: java.util.List = data.get(GunProp.AVAILABLE_FIRE_MODES)
         if (fireModes.size() > 1) {
            data.selectedFireMode.set((selectedFireMode + (if (this.forward) -1 else 1) + fireModes.size()) % fireModes.size())
            val var12: Any = ModSounds.FIRE_RATE.get()
            SoundTool.playLocalSound$default(player, var12 as SoundEvent, 0.0F, 0.0F, 12, null)
         } else {
            if (stack.getItem() === ModItems.SENTINEL.get()
               && !player.isSpectator()
               && !player.getCooldowns().isOnCooldown(stack.getItem())
               && data.reload.time() == 0
               && !data.charging()) {
               val var11: java.util.Iterator = player.getInventory().items.iterator()
               val mode: java.util.Iterator = var11

               while (mode.hasNext()) {
                  val cell: ItemStack = mode.next() as ItemStack
                  if (cell.is(ModItems.CELL.get() as Item)) {
                     val cap: IEnergyStorage = cell.getCapability(EnergyStorage.ITEM) as IEnergyStorage
                     if (cap != null && cap.getEnergyStored() > 0) {
                        data.charge.starter.markStart()
                     }
                  }
               }
            }

            if (stack.getItem() === ModItems.JAVELIN.get()) {
               val var10001: Any = ModSounds.CANNON_ZOOM_OUT.get()
               SoundTool.playLocalSound$default(player, var10001 as SoundEvent, 0.0F, 0.0F, 12, null)
            }

            data.save()
         }
      }
   }

   public operator fun component1(): Boolean {
      return this.forward
   }

   public fun copy(forward: Boolean = this.forward): FireModeMessage {
      return FireModeMessage(forward)
   }

   public override fun toString(): String {
      return "FireModeMessage(forward=${this.forward})"
   }

   public override fun hashCode(): Int {
      return java.lang.Boolean.hashCode(this.forward)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is FireModeMessage && this.forward == (other as FireModeMessage).forward
      }
   }

   public companion object {
      public fun serializer(): KSerializer<FireModeMessage> {
         return FireModeMessage.$serializer.INSTANCE as KSerializer<FireModeMessage>
      }
   }
}
