package com.atsuishio.superbwarfare.network.message.receive

import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.player.LocalPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Player

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nMinecraftUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MinecraftUtil.kt\ncom/atsuishio/superbwarfare/tools/MinecraftUtil$queueClientWorkIfDelayed$1\n+ 2 SoundClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/SoundClientMessage\n*L\n1#1,137:1\n36#2,2:138\n*E\n"])
internal class `SoundClientMessage$handler$$inlined$queueClientWorkIfDelayed$1` : Runnable {
   fun `SoundClientMessage$handler$$inlined$queueClientWorkIfDelayed$1`(var1: LocalPlayer, var2: SoundClientMessage, var3: SoundEvent) {
      this.$player$inlined = var1
      this.this$0 = var2
      this.$sound$inlined = var3
   }

   override final fun run() {
      this.$player$inlined
         .level()
         .playSound(
            this.$player$inlined as Player,
            this.this$0.x,
            this.this$0.y,
            this.this$0.z,
            this.$sound$inlined,
            SoundSource.BLOCKS,
            this.this$0.radius,
            this.this$0.pitch
         )
      }
}
