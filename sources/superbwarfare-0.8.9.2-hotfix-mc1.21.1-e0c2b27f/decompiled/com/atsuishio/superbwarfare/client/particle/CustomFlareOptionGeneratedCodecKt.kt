package com.atsuishio.superbwarfare.client.particle

import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance

public final val CODEC: MapCodec<CustomFlareOption>
   public final get() {
      val var10000: MapCodec = RecordCodecBuilder.mapCodec({ builder: Instance ->
         builder.group(Codec.INT.fieldOf("color").forGetter({ it: CustomFlareOption ->
            it.color
         }) as App, Codec.INT.fieldOf("life").forGetter({ it: CustomFlareOption ->
            it.life
         }) as App, Codec.FLOAT.fieldOf("fade").forGetter({ it: CustomFlareOption ->
            it.fade
         }) as App, Codec.FLOAT.fieldOf("size").forGetter({ it: CustomFlareOption ->
            it.size
         }) as App, Codec.INT.fieldOf("animationSpeed").forGetter({ it: CustomFlareOption ->
            it.animationSpeed
         }) as App, Codec.FLOAT.fieldOf("sizeAdd").forGetter({ it: CustomFlareOption ->
            it.sizeAdd
         }) as App).apply(builder as Applicative, com/atsuishio/superbwarfare/client/particle/CustomFlareOptionGeneratedCodecKt##Lambda_7_171())
      })
      return var10000
   }

