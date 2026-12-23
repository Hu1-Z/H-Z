package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.event.ClientEventHandler
import kotlin.jvm.internal.SourceDebugExtension

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nMinecraftUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MinecraftUtil.kt\ncom/atsuishio/superbwarfare/tools/MinecraftUtil$queueClientWorkIfDelayed$1\n+ 2 ShakeClientMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ShakeClientMessage\n*L\n1#1,137:1\n42#2,8:138\n*E\n"])
internal class `ShakeClientMessage$handler$$inlined$queueClientWorkIfDelayed$1` : Runnable {
   fun `ShakeClientMessage$handler$$inlined$queueClientWorkIfDelayed$1`(var1: ShakeClientMessage) {
      this.this$0 = var1
   }

   override final fun run() {
      ClientEventHandler.shakeTime = this.this$0.time
      ClientEventHandler.shakeRadius = this.this$0.radius
      ClientEventHandler.shakeAmplitude = this.this$0.amplitude * (float) (Math.PI / 180.0) * ShakeClientMessage.access$getShakeStrength(this.this$0)
      ClientEventHandler.shakePos[0] = this.this$0.x * ShakeClientMessage.access$getShakeStrength(this.this$0)
      ClientEventHandler.shakePos[1] = this.this$0.y * ShakeClientMessage.access$getShakeStrength(this.this$0)
      ClientEventHandler.shakePos[2] = this.this$0.z * ShakeClientMessage.access$getShakeStrength(this.this$0)
      ClientEventHandler.shakeType = 2 * (Math.random() - 0.5)
   }
}
