package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.init.ModParticleTypes
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec

@Serializable
@SourceDebugExtension(["SMAP\nCustomCloudOption.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CustomCloudOption.kt\ncom/atsuishio/superbwarfare/client/particle/CustomCloudOption\n+ 2 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt\n*L\n1#1,55:1\n12#2,12:56\n*S KotlinDebug\n*F\n+ 1 CustomCloudOption.kt\ncom/atsuishio/superbwarfare/client/particle/CustomCloudOption\n*L\n53#1:56,12\n*E\n"])
public class CustomCloudOption(color: Int, life: Int, size: Float, gravity: Float, cooldown: Boolean, light: Boolean) : ParticleOptions {
   public final val color: Int
   public final val life: Int
   public final val size: Float
   public final val gravity: Float
   public final val cooldown: Boolean
   public final val light: Boolean

   init {
      this.color = color
      this.life = life
      this.size = size
      this.gravity = gravity
      this.cooldown = cooldown
      this.light = light
   }

   public constructor(r: Float, g: Float, b: Float, life: Int, size: Float, gravity: Float, cooldown: Boolean, light: Boolean) : this(
         MathKt.roundToInt(r * (float)255) shl 16 or MathKt.roundToInt(g * (float)255) shl 8 or MathKt.roundToInt(b * (float)255),
         life,
         size,
         gravity,
         cooldown,
         light
      )
   public final val red: Float
      public final get() {
         return (this.color shr 16 and 255) / 255.0F
      }


   public final val green: Float
      public final get() {
         return (this.color shr 8 and 255) / 255.0F
      }


   public final val blue: Float
      public final get() {
         return (this.color and 255) / 255.0F
      }


   public open fun getType(): ParticleType<*> {
      val var10000: Any = ModParticleTypes.CUSTOM_CLOUD.get()
      return var10000 as ParticleType<*>
   }

   @JvmStatic
   fun {
      val `instance$iv`: Any = (CustomCloudOption::class).getObjectInstance()
      val var10000: StreamCodec
      if (`instance$iv` != null) {
         val var2: StreamCodec = StreamCodec.unit(`instance$iv`)
         var10000 = var2
      } else {
         val var4: StreamCodec = StreamCodec.of(
            CustomCloudOption$special$$inlined$createStreamCodec$1.INSTANCE, CustomCloudOption$special$$inlined$createStreamCodec$2.INSTANCE
         )
         var10000 = var4
      }

      STREAM_CODEC = var10000
   }

   public companion object {
      public final val STREAM_CODEC: StreamCodec<FriendlyByteBuf, CustomCloudOption>

      public fun serializer(): KSerializer<CustomCloudOption> {
         return CustomCloudOption.$serializer.INSTANCE as KSerializer<CustomCloudOption>
      }
   }
}
