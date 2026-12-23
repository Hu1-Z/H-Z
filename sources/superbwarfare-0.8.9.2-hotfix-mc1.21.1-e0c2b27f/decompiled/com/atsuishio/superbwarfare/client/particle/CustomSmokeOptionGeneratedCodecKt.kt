package com.atsuishio.superbwarfare.client.particle

import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance

public final val CODEC: MapCodec<CustomSmokeOption>
   public final get() {
      val var10000: MapCodec = RecordCodecBuilder.mapCodec({ builder: Instance ->
         builder.group(Codec.FLOAT.fieldOf("red").forGetter({ it: CustomSmokeOption ->
            it.red
         }) as App, Codec.FLOAT.fieldOf("green").forGetter({ it: CustomSmokeOption ->
            it.green
         }) as App, Codec.FLOAT.fieldOf("blue").forGetter({ it: CustomSmokeOption ->
            it.blue
         }) as App).apply(builder as Applicative, com/atsuishio/superbwarfare/client/particle/CustomSmokeOptionGeneratedCodecKt##Lambda_4_130())
      })
      return var10000
   }

