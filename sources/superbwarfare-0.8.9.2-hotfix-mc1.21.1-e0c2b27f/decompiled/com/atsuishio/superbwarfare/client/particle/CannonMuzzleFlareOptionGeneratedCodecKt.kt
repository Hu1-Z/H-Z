package com.atsuishio.superbwarfare.client.particle

import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance

public final val CODEC: MapCodec<CannonMuzzleFlareOption>
   public final get() {
      val var10000: MapCodec = RecordCodecBuilder.mapCodec({ builder: Instance ->
         builder.group(Codec.INT.fieldOf("color").forGetter({ it: CannonMuzzleFlareOption ->
            it.color
         }) as App, Codec.INT.fieldOf("life").forGetter({ it: CannonMuzzleFlareOption ->
            it.life
         }) as App, Codec.FLOAT.fieldOf("fade").forGetter({ it: CannonMuzzleFlareOption ->
            it.fade
         }) as App, Codec.INT.fieldOf("animationSpeed").forGetter({ it: CannonMuzzleFlareOption ->
            it.animationSpeed
         }) as App, Codec.FLOAT.fieldOf("sizeAdd").forGetter({ it: CannonMuzzleFlareOption ->
            it.sizeAdd
         }) as App).apply(builder as Applicative, com/atsuishio/superbwarfare/client/particle/CannonMuzzleFlareOptionGeneratedCodecKt##Lambda_6_161())
      })
      return var10000
   }

