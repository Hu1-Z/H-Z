package com.railwayteam.railways.content.smokestack.particles.legacy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.railwayteam.railways.registry.CRParticleTypes;
import com.simibubi.create.foundation.particle.ICustomParticleDataWithSprite;
import java.util.Locale;
import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class SmokeParticleData implements ParticleOptions, ICustomParticleDataWithSprite<SmokeParticleData> {
   public static final MapCodec<SmokeParticleData> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.BOOL.fieldOf("stationary").forGetter(p -> p.stationary),
            Codec.FLOAT.fieldOf("red").forGetter(p -> p.red),
            Codec.FLOAT.fieldOf("green").forGetter(p -> p.green),
            Codec.FLOAT.fieldOf("blue").forGetter(p -> p.blue)
         )
         .apply(i, SmokeParticleData::new)
   );
   public static final StreamCodec<FriendlyByteBuf, SmokeParticleData> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, SmokeParticleData>() {
      public void encode(FriendlyByteBuf buffer, SmokeParticleData data) {
         buffer.writeBoolean(data.stationary);
         buffer.writeFloat(data.red);
         buffer.writeFloat(data.green);
         buffer.writeFloat(data.blue);
      }

      public SmokeParticleData decode(FriendlyByteBuf buffer) {
         return new SmokeParticleData(buffer.readBoolean(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
      }
   };
   boolean stationary;
   float red;
   float green;
   float blue;

   public SmokeParticleData() {
      this(false);
   }

   public SmokeParticleData(float red, float green, float blue) {
      this(false, red, green, blue);
   }

   public SmokeParticleData(boolean stationary) {
      this(stationary, stationary ? 0.3F : 0.1F);
   }

   public SmokeParticleData(boolean stationary, float brightness) {
      this(stationary, brightness, brightness, brightness);
   }

   public SmokeParticleData(boolean stationary, float red, float green, float blue) {
      this.stationary = stationary;
      this.red = red;
      this.green = green;
      this.blue = blue;
   }

   public ParticleType<?> getType() {
      return CRParticleTypes.SMOKE.get();
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeBoolean(this.stationary);
      buffer.writeFloat(this.red);
      buffer.writeFloat(this.green);
      buffer.writeFloat(this.blue);
   }

   public String writeToString() {
      return String.format(Locale.ROOT, "%s %b %f %f %f", CRParticleTypes.SMOKE.parameter(), this.stationary, this.red, this.green, this.blue);
   }

   public MapCodec<SmokeParticleData> getCodec(ParticleType<SmokeParticleData> type) {
      return CODEC;
   }

   public StreamCodec<FriendlyByteBuf, SmokeParticleData> getStreamCodec() {
      return STREAM_CODEC;
   }

   public SpriteParticleRegistration<SmokeParticleData> getMetaFactory() {
      return SmokeParticle.Factory::new;
   }
}
