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
@SourceDebugExtension(["SMAP\nCannonMuzzleFlareOption.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CannonMuzzleFlareOption.kt\ncom/atsuishio/superbwarfare/client/particle/CannonMuzzleFlareOption\n+ 2 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt\n*L\n1#1,45:1\n12#2,12:46\n*S KotlinDebug\n*F\n+ 1 CannonMuzzleFlareOption.kt\ncom/atsuishio/superbwarfare/client/particle/CannonMuzzleFlareOption\n*L\n43#1:46,12\n*E\n"])
public data class CannonMuzzleFlareOption(color: Int, life: Int, fade: Float, animationSpeed: Int, sizeAdd: Float) : ParticleOptions {
   public final val color: Int
   public final val life: Int
   public final val fade: Float
   public final val animationSpeed: Int
   public final val sizeAdd: Float

   init {
      this.color = color
      this.life = life
      this.fade = fade
      this.animationSpeed = animationSpeed
      this.sizeAdd = sizeAdd
   }

   public constructor(r: Float, g: Float, b: Float, life: Int, fade: Float, animationSpeed: Int, sizeAdd: Float) : this(
         MathKt.roundToInt(r * (float)255) shl 16 or MathKt.roundToInt(g * (float)255) shl 8 or MathKt.roundToInt(b * (float)255),
         life,
         fade,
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
      val var10000: Any = ModParticleTypes.CANNON_MUZZLE_FLARE.get()
      return var10000 as ParticleType<*>
   }

   public operator fun component1(): Int {
      return this.color
   }

   public operator fun component2(): Int {
      return this.life
   }

   public operator fun component3(): Float {
      return this.fade
   }

   public operator fun component4(): Int {
      return this.animationSpeed
   }

   public operator fun component5(): Float {
      return this.sizeAdd
   }

   public fun copy(
      color: Int = this.color,
      life: Int = this.life,
      fade: Float = this.fade,
      animationSpeed: Int = this.animationSpeed,
      sizeAdd: Float = this.sizeAdd
   ): CannonMuzzleFlareOption {
      return CannonMuzzleFlareOption(color, life, fade, animationSpeed, sizeAdd)
   }

   public override fun toString(): String {
      return "CannonMuzzleFlareOption(color=${this.color}, life=${this.life}, fade=${this.fade}, animationSpeed=${this.animationSpeed}, sizeAdd=${this.sizeAdd})"
   }

   public override fun hashCode(): Int {
      return (
               ((Integer.hashCode(this.color) * 31 + Integer.hashCode(this.life)) * 31 + java.lang.Float.hashCode(this.fade)) * 31
                  + Integer.hashCode(this.animationSpeed)
            )
            * 31
         + java.lang.Float.hashCode(this.sizeAdd)
      }

   public override operator fun equals(other: Any?): Boolean {
      label46@
      if (this === other) {
         return true
      } else {
         return other is CannonMuzzleFlareOption
            && this.color == (other as CannonMuzzleFlareOption).color
            && this.life == (other as CannonMuzzleFlareOption).life
            && java.lang.Float.compare(this.fade, (other as CannonMuzzleFlareOption).fade) == 0
            && this.animationSpeed == (other as CannonMuzzleFlareOption).animationSpeed
            && java.lang.Float.compare(this.sizeAdd, (other as CannonMuzzleFlareOption).sizeAdd) == 0
         }
   }

   @JvmStatic
   fun {
      val `instance$iv`: Any = (CannonMuzzleFlareOption::class).getObjectInstance()
      val var10000: StreamCodec
      if (`instance$iv` != null) {
         val var2: StreamCodec = StreamCodec.unit(`instance$iv`)
         var10000 = var2
      } else {
         val var4: StreamCodec = StreamCodec.of(
            CannonMuzzleFlareOption$special$$inlined$createStreamCodec$1.INSTANCE, CannonMuzzleFlareOption$special$$inlined$createStreamCodec$2.INSTANCE
         )
         var10000 = var4
      }

      STREAM_CODEC = var10000
   }

   public companion object {
      public final val STREAM_CODEC: StreamCodec<FriendlyByteBuf, CannonMuzzleFlareOption>

      public fun serializer(): KSerializer<CannonMuzzleFlareOption> {
         return CannonMuzzleFlareOption.$serializer.INSTANCE as KSerializer<CannonMuzzleFlareOption>
      }
   }
}
