package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.SoundToolKt
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.joml.Vector3f

@Serializable
public data class DroneFireMessage(pos: Vector3f) : ServerPacketPayload {
   public final val pos: Vector3f

   init {
      this.pos = pos
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getMainHandItem()
      val mainTag: CompoundTag = NBTTool.getTag(stack)
      if (stack.is(ModItems.MONITOR.get() as Item) && mainTag.getBoolean("Using") && mainTag.getBoolean("Linked")) {
         val var10000: Level = player.level()
         val var10001: java.lang.String = mainTag.getString("LinkedDrone")
         val var12: DroneEntity = EntityFindUtil.findDrone(var10000, var10001)
         if (var12 == null) {
            return
         }

         val var13: ItemStack = player.getOffhandItem()
         if (MinecraftUtil.is(var13, ModItems.FIRING_PARAMETERS, ModItems.ARTILLERY_INDICATOR)) {
            val var11: ItemStack = player.getOffhandItem()
            val var7: FiringParametersItem.Parameters = firingParameters
            firingParameters = var11
            player.displayClientMessage(
               Component.translatable("tips.superbwarfare.mortar.target_pos")
                  .withStyle(ChatFormatting.GRAY)
                  .append(Component.literal("[${this.pos.x()}, ${this.pos.y()}, ${this.pos.z()}]") as Component) as Component,
               true
            )
            val var14: Player = player as Player
            val var15: Any = ModSounds.CANNON_ZOOM_IN.get()
            SoundToolKt.playLocalSound(var14, var15 as SoundEvent, 2.0F, 1.0F)
            val item: Item = var11.getItem()
            if (item is ArtilleryIndicatorItem) {
               (item as ArtilleryIndicatorItem).setTarget(var11, player as Player)
            }
         } else {
            var12.fire = true
         }
      }
   }

   public operator fun component1(): Vector3f {
      return this.pos
   }

   public fun copy(pos: Vector3f = this.pos): DroneFireMessage {
      return DroneFireMessage(pos)
   }

   public override fun toString(): String {
      return "DroneFireMessage(pos=${this.pos})"
   }

   public override fun hashCode(): Int {
      return this.pos.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is DroneFireMessage && this.pos == (other as DroneFireMessage).pos
      }
   }

   public companion object {
      public fun serializer(): KSerializer<DroneFireMessage> {
         return DroneFireMessage.$serializer.INSTANCE as KSerializer<DroneFireMessage>
      }
   }
}
