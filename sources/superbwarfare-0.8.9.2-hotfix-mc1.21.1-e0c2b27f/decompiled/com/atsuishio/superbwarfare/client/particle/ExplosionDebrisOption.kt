package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec

@Serializable
@SourceDebugExtension(["SMAP\nExplosionDebrisOption.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ExplosionDebrisOption.kt\ncom/atsuishio/superbwarfare/client/particle/ExplosionDebrisOption\n+ 2 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt\n*L\n1#1,69:1\n12#2,12:70\n*S KotlinDebug\n*F\n+ 1 ExplosionDebrisOption.kt\ncom/atsuishio/superbwarfare/client/particle/ExplosionDebrisOption\n*L\n66#1:70,12\n*E\n"])
public class ExplosionDebrisOption(color: Int, life: Int, fade: Float, size: Float, animationSpeed: Int, sizeAdd: Float) : ParticleOptions {
   private final val color: Int
   public final val life: Int
   public final val fade: Float
   public final val size: Float
   public final val animationSpeed: Int
   public final val sizeAdd: Float

   init {
      this.color = color
      this.life = life
      this.fade = fade
      this.size = size
      this.animationSpeed = animationSpeed
      this.sizeAdd = sizeAdd
   }

   public constructor(r: Float, g: Float, b: Float, life: Int, fade: Float, animationSpeed: Int, sizeAdd: Float, size: Float = 1.0F) : this(
         MathKt.roundToInt(r * (float)255) shl 16 or MathKt.roundToInt(g * (float)255) shl 8 or MathKt.roundToInt(b * (float)255),
         life,
         fade,
         size,
         animationSpeed,
         sizeAdd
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
      val var10000: Any = ModParticleTypes.EXPLOSION_DEBRIS.get()
      return var10000 as ParticleType<*>
   }

   @JvmStatic
   fun {
      val var10000: MapCodec = RecordCodecBuilder.mapCodec({ builder: Instance ->
         builder.group(Codec.INT.fieldOf("color").forGetter({ it: ExplosionDebrisOption ->
            it.color
         }) as App, Codec.INT.fieldOf("life").forGetter({ it: ExplosionDebrisOption ->
            it.life
         }) as App, Codec.FLOAT.fieldOf("fade").forGetter({ it: ExplosionDebrisOption ->
            it.fade
         }) as App, Codec.FLOAT.fieldOf("size").forGetter({ it: ExplosionDebrisOption ->
            it.size
         }) as App, Codec.INT.fieldOf("animationSpeed").forGetter({ it: ExplosionDebrisOption ->
            it.animationSpeed
         }) as App, Codec.FLOAT.fieldOf("sizeAdd").forGetter({ it: ExplosionDebrisOption ->
            it.sizeAdd
         }) as App).apply(builder as Applicative, com/atsuishio/superbwarfare/client/particle/ExplosionDebrisOption##Lambda_6_232())
      })
      CODEC = var10000
      val `instance$iv`: Any = (ExplosionDebrisOption::class).getObjectInstance()
      val var5: StreamCodec
      if (`instance$iv` != null) {
         val var2: StreamCodec = StreamCodec.unit(`instance$iv`)
         var5 = var2
      } else {
         val var4: StreamCodec = StreamCodec.of(
            ExplosionDebrisOption$special$$inlined$createStreamCodec$1.INSTANCE, ExplosionDebrisOption$special$$inlined$createStreamCodec$2.INSTANCE
         )
         var5 = var4
      }

      STREAM_CODEC = var5
   }

   public companion object {
      public final val CODEC: MapCodec<ExplosionDebrisOption>
      public final val STREAM_CODEC: StreamCodec<FriendlyByteBuf, ExplosionDebrisOption>

      public fun serializer(): KSerializer<ExplosionDebrisOption> {
         return ExplosionDebrisOption.$serializer.INSTANCE as KSerializer<ExplosionDebrisOption>
      }
   }
}
