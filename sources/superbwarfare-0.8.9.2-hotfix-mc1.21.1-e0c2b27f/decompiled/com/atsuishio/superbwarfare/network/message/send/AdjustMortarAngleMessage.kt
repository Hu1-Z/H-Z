package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.SoundTool
import com.atsuishio.superbwarfare.tools.TraceTool
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class AdjustMortarAngleMessage(scroll: Double) : ServerPacketPayload {
   public final val scroll: Double

   init {
      this.scroll = scroll
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var4: Entity = TraceTool.findLookingEntity(player as Entity, 6.0)
      val var10000: MortarEntity = var4 as? MortarEntity
      if ((var4 as? MortarEntity) != null) {
         var10000.getEntityData()
            .set(
               MortarEntity.TARGET_PITCH,
               (float)Mth.clamp((var10000.getEntityData().get(MortarEntity.TARGET_PITCH) as java.lang.Number).doubleValue() + 0.5 * this.scroll, -89.0, -20.0)
            )
            val var10001: Any = ModSounds.ADJUST_FOV.get()
         SoundTool.playLocalSound(player, var10001 as SoundEvent, 1.0F, 0.7F)
      }
   }

   public operator fun component1(): Double {
      return this.scroll
   }

   public fun copy(scroll: Double = this.scroll): AdjustMortarAngleMessage {
      return AdjustMortarAngleMessage(scroll)
   }

   public override fun toString(): String {
      return "AdjustMortarAngleMessage(scroll=${this.scroll})"
   }

   public override fun hashCode(): Int {
      return java.lang.Double.hashCode(this.scroll)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is AdjustMortarAngleMessage && java.lang.Double.compare(this.scroll, (other as AdjustMortarAngleMessage).scroll) == 0
      }
   }

   public companion object {
      public fun serializer(): KSerializer<AdjustMortarAngleMessage> {
         return AdjustMortarAngleMessage.$serializer.INSTANCE as KSerializer<AdjustMortarAngleMessage>
      }
   }
}
