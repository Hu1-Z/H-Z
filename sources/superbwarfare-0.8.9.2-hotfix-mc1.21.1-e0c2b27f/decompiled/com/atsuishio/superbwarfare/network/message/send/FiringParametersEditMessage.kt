package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class FiringParametersEditMessage(x: Int, y: Int, z: Int, radius: Int, isDepressed: Boolean, mainHand: Boolean) : ServerPacketPayload {
   public final val x: Int
   public final val y: Int
   public final val z: Int
   public final val radius: Int
   public final val isDepressed: Boolean
   public final val mainHand: Boolean

   init {
      this.x = x
      this.y = y
      this.z = z
      this.radius = radius
      this.isDepressed = isDepressed
      this.mainHand = mainHand
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = if (this.mainHand) player.getMainHandItem() else player.getOffhandItem()
      if (MinecraftUtil.is(stack, ModItems.FIRING_PARAMETERS, ModItems.ARTILLERY_INDICATOR)) {
         firingParameters = stack
         val var5: Item = stack.getItem()
         if (var5 is ArtilleryIndicatorItem) {
            (var5 as ArtilleryIndicatorItem).setTarget(stack, player as Player)
         }
      }
   }

   public operator fun component1(): Int {
      return this.x
   }

   public operator fun component2(): Int {
      return this.y
   }

   public operator fun component3(): Int {
      return this.z
   }

   public operator fun component4(): Int {
      return this.radius
   }

   public operator fun component5(): Boolean {
      return this.isDepressed
   }

   public operator fun component6(): Boolean {
      return this.mainHand
   }

   public fun copy(
      x: Int = this.x,
      y: Int = this.y,
      z: Int = this.z,
      radius: Int = this.radius,
      isDepressed: Boolean = this.isDepressed,
      mainHand: Boolean = this.mainHand
   ): FiringParametersEditMessage {
      return FiringParametersEditMessage(x, y, z, radius, isDepressed, mainHand)
   }

   public override fun toString(): String {
      return "FiringParametersEditMessage(x=${this.x}, y=${this.y}, z=${this.z}, radius=${this.radius}, isDepressed=${this.isDepressed}, mainHand=${this.mainHand})"
   }

   public override fun hashCode(): Int {
      return (
               (((Integer.hashCode(this.x) * 31 + Integer.hashCode(this.y)) * 31 + Integer.hashCode(this.z)) * 31 + Integer.hashCode(this.radius)) * 31
                  + java.lang.Boolean.hashCode(this.isDepressed)
            )
            * 31
         + java.lang.Boolean.hashCode(this.mainHand)
      }

   public override operator fun equals(other: Any?): Boolean {
      label52@
      if (this === other) {
         return true
      } else {
         return other is FiringParametersEditMessage
            && this.x == (other as FiringParametersEditMessage).x
            && this.y == (other as FiringParametersEditMessage).y
            && this.z == (other as FiringParametersEditMessage).z
            && this.radius == (other as FiringParametersEditMessage).radius
            && this.isDepressed == (other as FiringParametersEditMessage).isDepressed
            && this.mainHand == (other as FiringParametersEditMessage).mainHand
         }
   }

   public companion object {
      public fun serializer(): KSerializer<FiringParametersEditMessage> {
         return FiringParametersEditMessage.$serializer.INSTANCE as KSerializer<FiringParametersEditMessage>
      }
   }
}
