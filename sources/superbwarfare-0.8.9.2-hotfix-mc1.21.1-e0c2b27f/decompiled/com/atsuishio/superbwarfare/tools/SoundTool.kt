package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.network.message.receive.SoundClientMessage
import java.util.UUID
import net.minecraft.core.Holder
import net.minecraft.core.Holder.Direct
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

public object SoundTool {
   @JvmOverloads
   @JvmStatic
   public fun playLocalSound(player: Player?, sound: SoundEvent, volume: Float = 1.0F, pitch: Float = 1.0F) {
      if (player is ServerPlayer) {
         playLocalSound(player as ServerPlayer, sound, volume, pitch)
      }
   }

   @JvmOverloads
   @JvmStatic
   public fun playLocalSound(player: ServerPlayer, sound: SoundEvent, volume: Float = 1.0F, pitch: Float = 1.0F) {
      playLocalSound(player, sound, SoundSource.PLAYERS, volume, pitch)
   }

   @JvmStatic
   public fun playLocalSound(player: ServerPlayer, sound: SoundEvent, source: SoundSource, volume: Float, pitch: Float) {
      MinecraftUtil.sendPacketTo(
         player as Player,
         ClientboundSoundPacket(Direct(sound) as Holder, source, player.getX(), player.getY(), player.getZ(), volume, pitch, player.level().random.nextLong()) as Packet<*>
      )
   }

   @JvmOverloads
   @JvmStatic
   public fun stopSound(player: ServerPlayer, sound: ResourceLocation?, source: SoundSource? = SoundSource.PLAYERS) {
      MinecraftUtil.sendPacketTo(player as Player, ClientboundStopSoundPacket(sound, source) as Packet<*>)
   }

   @JvmStatic
   public fun playDistantSound(serverLevel: ServerLevel, soundEvent: SoundEvent, pos: Vec3, radius: Float, pitch: Float, sender: Entity?) {
      for (serverPlayer in serverLevel.getPlayers({ p0: Any ->
         `$tmp0`(p0)
      })) {
         val var10000: Player = serverPlayer as Player
         val var10003: ResourceLocation = soundEvent.getLocation()
         val var10004: Double = pos.x
         val var10005: Double = pos.y
         val var10006: Double = pos.z
         val var9: UUID = if (sender == null) UUID.randomUUID() else sender.getUUID()
         MinecraftUtil.sendPacketTo(var10000, SoundClientMessage(var10003, var10004, var10005, var10006, radius, pitch, var9))
      }
   }

   @JvmOverloads
   @JvmStatic
   fun playLocalSound(player: Player?, sound: SoundEvent, volume: Float) {
      playLocalSound$default(player, sound, volume, 0.0F, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   fun playLocalSound(player: Player?, sound: SoundEvent) {
      playLocalSound$default(player, sound, 0.0F, 0.0F, 12, null)
   }

   @JvmOverloads
   @JvmStatic
   fun playLocalSound(player: ServerPlayer, sound: SoundEvent, volume: Float) {
      playLocalSound$default(player, sound, volume, 0.0F, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   fun playLocalSound(player: ServerPlayer, sound: SoundEvent) {
      playLocalSound$default(player, sound, 0.0F, 0.0F, 12, null)
   }

   @JvmOverloads
   @JvmStatic
   fun stopSound(player: ServerPlayer, sound: ResourceLocation?) {
      stopSound$default(player, sound, null, 4, null)
   }
}
