package com.atsuishio.superbwarfare.tools

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Player

public fun Player?.playLocalSound(sound: SoundEvent, volume: Float = 1.0F, pitch: Float = 1.0F) {
   SoundTool.playLocalSound(`$this$playLocalSound`, sound, volume, pitch)
}

public fun ServerPlayer.playLocalSound(sound: SoundEvent, source: SoundSource = SoundSource.PLAYERS, volume: Float = 1.0F, pitch: Float = 1.0F) {
   SoundTool.playLocalSound(`$this$playLocalSound`, sound, source, volume, pitch)
}

public fun ServerPlayer.stopSound(sound: ResourceLocation?, source: SoundSource? = SoundSource.PLAYERS) {
   SoundTool.stopSound(`$this$stopSound`, sound, source)
}
