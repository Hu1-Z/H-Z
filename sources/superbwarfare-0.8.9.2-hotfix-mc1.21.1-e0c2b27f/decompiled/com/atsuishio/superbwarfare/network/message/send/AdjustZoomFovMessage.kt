package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunDataKt
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.SoundTool
import kotlin.math.MathKt
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.Mth
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class AdjustZoomFovMessage(scroll: Double) : ServerPacketPayload {
   public final val scroll: Double

   init {
      this.scroll = scroll
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getMainHandItem()
      val var10000: GunData = GunDataKt.toGunData(stack)
      if (var10000 != null) {
         val data: CompoundTag = var10000.data()
         if (stack.is(ModItems.MINIGUN.get() as Item)) {
            val customZoom: Int = data.getInt("CustomRPM")
            val targetCustomRPM: Int = (int)Mth.clamp((double)customZoom + (double)50 * this.scroll, -900.0, 1200.0)
            data.putInt("CustomRPM", if (targetCustomRPM == -50) -55 else MathKt.roundToInt((double)targetCustomRPM / 50.0) * 50)
            player.displayClientMessage(Component.literal("RPM: ${FormatTool.format0D$default((double)(customZoom + 1200), null, 2, null)}") as Component, true)
            if (customZoom > -900.0 && customZoom < 1200.0) {
               val var10001: Any = ModSounds.ADJUST_FOV.get()
               SoundTool.playLocalSound(player, var10001 as SoundEvent, 1.0F, 0.7F)
            }
         } else {
            val var12: Double = var10000.minZoom() - 1.25
            val var13: Double = var10000.maxZoom() - 1.25
            val var14: Double = data.getDouble("CustomZoom")
            data.putDouble("CustomZoom", Mth.clamp(var14 + 0.5 * this.scroll, var12, var13))
            if (var14 > var12 && var14 < var13) {
               val var16: Any = ModSounds.ADJUST_FOV.get()
               SoundTool.playLocalSound(player, var16 as SoundEvent, 1.0F, 0.7F)
            }
         }

         var10000.nbtVersion.invalidateStructural()
         var10000.save()
      }
   }

   public operator fun component1(): Double {
      return this.scroll
   }

   public fun copy(scroll: Double = this.scroll): AdjustZoomFovMessage {
      return AdjustZoomFovMessage(scroll)
   }

   public override fun toString(): String {
      return "AdjustZoomFovMessage(scroll=${this.scroll})"
   }

   public override fun hashCode(): Int {
      return java.lang.Double.hashCode(this.scroll)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is AdjustZoomFovMessage && java.lang.Double.compare(this.scroll, (other as AdjustZoomFovMessage).scroll) == 0
      }
   }

   public companion object {
      public fun serializer(): KSerializer<AdjustZoomFovMessage> {
         return AdjustZoomFovMessage.$serializer.INSTANCE as KSerializer<AdjustZoomFovMessage>
      }
   }
}
