package com.atsuishio.superbwarfare.client.particle

import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance

public final val CODEC: MapCodec<CustomCloudOption>
   public final get() {
      val var10000: MapCodec = RecordCodecBuilder.mapCodec({ builder: Instance ->
         builder.group(Codec.INT.fieldOf("color").forGetter({ it: CustomCloudOption ->
            it.color
         }) as App, Codec.INT.fieldOf("life").forGetter({ it: CustomCloudOption ->
            it.life
         }) as App, Codec.FLOAT.fieldOf("size").forGetter({ it: CustomCloudOption ->
            it.size
         }) as App, Codec.FLOAT.fieldOf("gravity").forGetter({ it: CustomCloudOption ->
            it.gravity
         }) as App, Codec.BOOL.fieldOf("cooldown").forGetter({ it: CustomCloudOption ->
            it.cooldown
         }) as App, Codec.BOOL.fieldOf("light").forGetter({ it: CustomCloudOption ->
            it.light
         }) as App).apply(builder as Applicative, com/atsuishio/superbwarfare/client/particle/CustomCloudOptionGeneratedCodecKt##Lambda_7_182())
      })
      return var10000
   }

