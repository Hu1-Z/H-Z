package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.init.ModParticleTypes
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec

@Serializable
@SourceDebugExtension(["SMAP\nCustomSmokeOption.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CustomSmokeOption.kt\ncom/atsuishio/superbwarfare/client/particle/CustomSmokeOption\n+ 2 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt\n*L\n1#1,18:1\n12#2,12:19\n*S KotlinDebug\n*F\n+ 1 CustomSmokeOption.kt\ncom/atsuishio/superbwarfare/client/particle/CustomSmokeOption\n*L\n16#1:19,12\n*E\n"])
public class CustomSmokeOption(red: Float, green: Float, blue: Float) : ParticleOptions {
   public final val red: Float
   public final val green: Float
   public final val blue: Float

   init {
      this.red = red
      this.green = green
      this.blue = blue
   }

   public open fun getType(): ParticleType<*> {
      val var10000: Any = ModParticleTypes.CUSTOM_SMOKE.get()
      return var10000 as ParticleType<*>
   }

   @JvmStatic
   fun {
      val `instance$iv`: Any = (CustomSmokeOption::class).getObjectInstance()
      val var10000: StreamCodec
      if (`instance$iv` != null) {
         val var2: StreamCodec = StreamCodec.unit(`instance$iv`)
         var10000 = var2
      } else {
         val var4: StreamCodec = StreamCodec.of(
            CustomSmokeOption$special$$inlined$createStreamCodec$1.INSTANCE, CustomSmokeOption$special$$inlined$createStreamCodec$2.INSTANCE
         )
         var10000 = var4
      }

      STREAM_CODEC = var10000
   }

   public companion object {
      public final val STREAM_CODEC: StreamCodec<FriendlyByteBuf, CustomSmokeOption>

      public fun serializer(): KSerializer<CustomSmokeOption> {
         return CustomSmokeOption.$serializer.INSTANCE as KSerializer<CustomSmokeOption>
      }
   }
}
