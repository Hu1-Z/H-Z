package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.tools.CodecUtilKt
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KProperty1
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec

@Serializable
@SourceDebugExtension(["SMAP\nBulletDecalOption.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BulletDecalOption.kt\ncom/atsuishio/superbwarfare/client/particle/BulletDecalOption\n+ 2 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt\n*L\n1#1,45:1\n12#2,12:46\n*S KotlinDebug\n*F\n+ 1 BulletDecalOption.kt\ncom/atsuishio/superbwarfare/client/particle/BulletDecalOption\n*L\n43#1:46,12\n*E\n"])
public class BulletDecalOption @JvmOverloads  public constructor(direction: Direction,
      pos: BlockPos,
      red: Float = 0.9F,
      green: Float = 0.0F,
      blue: Float = 0.0F
   ) :
   ParticleOptions {
   public final val direction: Direction
   public final val pos: BlockPos
   public final val red: Float
   public final val green: Float
   public final val blue: Float
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/client/particle/BulletDecalOption##Lambda_3_350()),
      null,
      null,
      null,
      null
   );

   init {
      this.direction = direction
      this.pos = pos
      this.red = red
      this.green = green
      this.blue = blue
   }

   public constructor(dir: Int, pos: Long)  {
      val var10001: Direction = BulletDecalOption.EntriesMappings.entries$0.get(dir) as Direction
      val var10002: BlockPos = BlockPos.of(pos)
      this(var10001, var10002, 0.9F, 0.0F, 0.0F)
   }

   public constructor(dir: Int, pos: Long, r: Float, g: Float, b: Float)  {
      val var10001: Direction = BulletDecalOption.EntriesMappings.entries$0.get(dir) as Direction
      val var10002: BlockPos = BlockPos.of(pos)
      this(var10001, var10002, r, g, b)
   }

   public open fun getType(): ParticleType<BulletDecalOption> {
      val var10000: Any = ModParticleTypes.BULLET_DECAL.get()
      return var10000 as ParticleType<BulletDecalOption>
   }

   @JvmOverloads
   fun BulletDecalOption(direction: Direction, pos: BlockPos, red: Float, green: Float) {
      this(direction, pos, red, green, 0.0F, 16, null)
   }

   @JvmOverloads
   fun BulletDecalOption(direction: Direction, pos: BlockPos, red: Float) {
      this(direction, pos, red, 0.0F, 0.0F, 24, null)
   }

   @JvmOverloads
   fun BulletDecalOption(direction: Direction, pos: BlockPos) {
      this(direction, pos, 0.0F, 0.0F, 0.0F, 28, null)
   }

   @JvmStatic
   fun {
      val var10000: MapCodec = RecordCodecBuilder.mapCodec(
         { builder: Instance ->
            builder.group(
                  Codec.INT.fieldOf("dir").forGetter({ it: BulletDecalOption ->
                     it.direction.ordinal()
                  }) as App,
                  Codec.LONG.fieldOf("pos").forGetter({ it: BulletDecalOption ->
                     it.pos.asLong()
                  }) as App,
                  CodecUtilKt.asFloatCodecField$default(<unrepresentable>.INSTANCE as KProperty1, null, 1, null) as App,
                  CodecUtilKt.asFloatCodecField$default(<unrepresentable>.INSTANCE as KProperty1, null, 1, null) as App,
                  CodecUtilKt.asFloatCodecField$default(<unrepresentable>.INSTANCE as KProperty1, null, 1, null) as App
               )
               .apply(builder as Applicative, com/atsuishio/superbwarfare/client/particle/BulletDecalOption##Lambda_2_304())
            }
      )
      CODEC = var10000
      val `instance$iv`: Any = (BulletDecalOption::class).getObjectInstance()
      val var6: StreamCodec
      if (`instance$iv` != null) {
         val var2: StreamCodec = StreamCodec.unit(`instance$iv`)
         var6 = var2
      } else {
         val var5: StreamCodec = StreamCodec.of(
            BulletDecalOption$special$$inlined$createStreamCodec$1.INSTANCE, BulletDecalOption$special$$inlined$createStreamCodec$2.INSTANCE
         )
         var6 = var5
      }

      STREAM_CODEC = var6
   }

   public companion object {
      public final val CODEC: MapCodec<BulletDecalOption>
      public final val STREAM_CODEC: StreamCodec<FriendlyByteBuf, BulletDecalOption>

      public fun serializer(): KSerializer<BulletDecalOption> {
         return BulletDecalOption.$serializer.INSTANCE as KSerializer<BulletDecalOption>
      }
   }
}
