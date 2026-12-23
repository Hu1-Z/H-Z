package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.gossip.GossipType
import net.minecraft.world.entity.npc.AbstractVillager
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.schedule.Activity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class AimVillagerMessage(villagerId: Int) : ServerPacketPayload {
   public final val villagerId: Int

   init {
      this.villagerId = villagerId
   }

   public override fun IPayloadContext.handler() {
      val sender: ServerPlayer = this.sender(`$this$handler`)
      val var4: Entity = sender.level().getEntity(this.villagerId)
      val var10000: AbstractVillager = var4 as? AbstractVillager
      if ((var4 as? AbstractVillager) != null) {
         if (var10000 is Villager) {
            (var10000 as Villager).getGossips().add(sender.getUUID(), GossipType.MINOR_NEGATIVE, 10)
         }

         var10000.getBrain().setActiveActivityIfPossible(Activity.PANIC)
      }
   }

   public operator fun component1(): Int {
      return this.villagerId
   }

   public fun copy(villagerId: Int = this.villagerId): AimVillagerMessage {
      return AimVillagerMessage(villagerId)
   }

   public override fun toString(): String {
      return "AimVillagerMessage(villagerId=${this.villagerId})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.villagerId)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is AimVillagerMessage && this.villagerId == (other as AimVillagerMessage).villagerId
      }
   }

   public companion object {
      public fun serializer(): KSerializer<AimVillagerMessage> {
         return AimVillagerMessage.$serializer.INSTANCE as KSerializer<AimVillagerMessage>
      }
   }
}
