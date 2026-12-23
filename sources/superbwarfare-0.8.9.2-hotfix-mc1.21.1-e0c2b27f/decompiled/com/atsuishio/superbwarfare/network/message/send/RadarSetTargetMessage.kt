package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.LevelEntityGetter
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nRadarSetTargetMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 RadarSetTargetMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/RadarSetTargetMessage\n+ 2 _Sequences.kt\nkotlin/sequences/SequencesKt___SequencesKt\n*L\n1#1,28:1\n477#2:29\n1321#2,2:30\n*S KotlinDebug\n*F\n+ 1 RadarSetTargetMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/RadarSetTargetMessage\n*L\n23#1:29\n25#1:30,2\n*E\n"])
public data class RadarSetTargetMessage(target: UUID) : ServerPacketPayload {
   public final val target: UUID

   init {
      this.target = target
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var5: AbstractContainerMenu = player.containerMenu
      val var10000: FuMO25Menu = player.containerMenu as? FuMO25Menu
      if ((player.containerMenu as? FuMO25Menu) != null) {
         if (var10000.stillValid(player as Player)) {
            val var6: Level = player.level()
            val var7: LevelEntityGetter = EntityFindUtil.getEntities(var6)
            if (var7 != null) {
               var10000.selfPos.ifPresent({ p0: Any ->
                  `$tmp0`(p0)
               })
            }
         }
      }
   }

   public operator fun component1(): UUID {
      return this.target
   }

   public fun copy(target: UUID = this.target): RadarSetTargetMessage {
      return RadarSetTargetMessage(target)
   }

   public override fun toString(): String {
      return "RadarSetTargetMessage(target=${this.target})"
   }

   public override fun hashCode(): Int {
      return this.target.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is RadarSetTargetMessage && this.target == (other as RadarSetTargetMessage).target
      }
   }

   public companion object {
      public fun serializer(): KSerializer<RadarSetTargetMessage> {
         return RadarSetTargetMessage.$serializer.INSTANCE as KSerializer<RadarSetTargetMessage>
      }
   }
}
