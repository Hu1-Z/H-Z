package com.railwayteam.railways.content.smokestack.particles.puffs;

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
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class PuffSmokeParticleData<T extends PuffSmokeParticleData<T>> implements ParticleOptions, ICustomParticleDataWithSprite<T> {
   boolean stationary;
   float red;
   float green;
   float blue;

   protected static <T extends PuffSmokeParticleData<T>> MapCodec<T> makeCodec(PuffSmokeParticleData.Constructor<T> constructor) {
      return RecordCodecBuilder.mapCodec(
         i -> i.group(
               Codec.BOOL.fieldOf("stationary").forGetter(p -> p.stationary),
               Codec.FLOAT.fieldOf("red").forGetter(p -> p.red),
               Codec.FLOAT.fieldOf("green").forGetter(p -> p.green),
               Codec.FLOAT.fieldOf("blue").forGetter(p -> p.blue)
            )
            .apply(i, constructor::create)
      );
   }

   protected PuffSmokeParticleData() {
      this(false);
   }

   protected PuffSmokeParticleData(float red, float green, float blue) {
      this(false, red, green, blue);
   }

   protected PuffSmokeParticleData(boolean stationary) {
      this(stationary, -1.0F);
   }

   protected PuffSmokeParticleData(boolean stationary, float brightness) {
      this(stationary, brightness, brightness, brightness);
   }

   protected PuffSmokeParticleData(boolean stationary, float red, float green, float blue) {
      this.stationary = stationary;
      this.red = red;
      this.green = green;
      this.blue = blue;
   }

   @NotNull
   protected abstract CRParticleTypes getParticleType();

   @NotNull
   public ParticleType<?> getType() {
      return this.getParticleType().get();
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeBoolean(this.stationary);
      buffer.writeFloat(this.red);
      buffer.writeFloat(this.green);
      buffer.writeFloat(this.blue);
   }

   @NotNull
   public String writeToString() {
      return String.format(Locale.ROOT, "%s %b %f %f %f", this.getParticleType().parameter(), this.stationary, this.red, this.green, this.blue);
   }

   public abstract MapCodec<T> getCodec(ParticleType<T> var1);

   public abstract StreamCodec<FriendlyByteBuf, T> getStreamCodec();

   public abstract SpriteParticleRegistration<T> getMetaFactory();

   public abstract float getQuadSize();

   public static PuffSmokeParticleData<?> create(boolean small, boolean stationary, @NotNull DyeColor color) {
      float idx = -(3 + color.getId());
      return create(small, stationary, idx, idx, idx);
   }

   public static PuffSmokeParticleData<?> create(boolean small, boolean stationary, float red, float green, float blue) {
      return small ? new PuffSmokeParticleData.Small(stationary, red, green, blue) : new PuffSmokeParticleData.Medium(stationary, red, green, blue);
   }

   public static PuffSmokeParticleData<?> create(boolean small, boolean stationary) {
      return small ? new PuffSmokeParticleData.Small(stationary) : new PuffSmokeParticleData.Medium(stationary);
   }

   @FunctionalInterface
   protected interface Constructor<T extends PuffSmokeParticleData<T>> {
      @Contract("_, _, _, _ -> new")
      T create(boolean var1, float var2, float var3, float var4);
   }

   public static class Medium extends PuffSmokeParticleData<PuffSmokeParticleData.Medium> {
      public static final MapCodec<PuffSmokeParticleData.Medium> CODEC = makeCodec(PuffSmokeParticleData.Medium::new);
      public static final StreamCodec<FriendlyByteBuf, PuffSmokeParticleData.Medium> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, PuffSmokeParticleData.Medium>() {
         public void encode(FriendlyByteBuf buffer, PuffSmokeParticleData.Medium data) {
            buffer.writeBoolean(data.stationary);
            buffer.writeFloat(data.red);
            buffer.writeFloat(data.green);
            buffer.writeFloat(data.blue);
         }

         public PuffSmokeParticleData.Medium decode(FriendlyByteBuf buffer) {
            return new PuffSmokeParticleData.Medium(buffer.readBoolean(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
         }
      };

      public Medium() {
      }

      public Medium(float red, float green, float blue) {
         super(red, green, blue);
      }

      public Medium(boolean stationary) {
         super(stationary);
      }

      public Medium(boolean stationary, float brightness) {
         super(stationary, brightness);
      }

      public Medium(boolean stationary, float red, float green, float blue) {
         super(stationary, red, green, blue);
      }

      @NotNull
      @Override
      protected CRParticleTypes getParticleType() {
         return CRParticleTypes.SMOKE_PUFF_MEDIUM;
      }

      @Override
      public MapCodec<PuffSmokeParticleData.Medium> getCodec(ParticleType<PuffSmokeParticleData.Medium> type) {
         return CODEC;
      }

      @Override
      public StreamCodec<FriendlyByteBuf, PuffSmokeParticleData.Medium> getStreamCodec() {
         return STREAM_CODEC;
      }

      @Override
      public SpriteParticleRegistration<PuffSmokeParticleData.Medium> getMetaFactory() {
         return PuffSmokeParticle.Factory::new;
      }

      @Override
      public float getQuadSize() {
         return 1.0F;
      }
   }

   public static class Small extends PuffSmokeParticleData<PuffSmokeParticleData.Small> {
      public static final MapCodec<PuffSmokeParticleData.Small> CODEC = makeCodec(PuffSmokeParticleData.Small::new);
      public static final StreamCodec<FriendlyByteBuf, PuffSmokeParticleData.Small> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, PuffSmokeParticleData.Small>() {
         public void encode(FriendlyByteBuf buffer, PuffSmokeParticleData.Small data) {
            buffer.writeBoolean(data.stationary);
            buffer.writeFloat(data.red);
            buffer.writeFloat(data.green);
            buffer.writeFloat(data.blue);
         }

         public PuffSmokeParticleData.Small decode(FriendlyByteBuf buffer) {
            return new PuffSmokeParticleData.Small(buffer.readBoolean(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
         }
      };

      public Small() {
      }

      public Small(float red, float green, float blue) {
         super(red, green, blue);
      }

      public Small(boolean stationary) {
         super(stationary);
      }

      public Small(boolean stationary, float brightness) {
         super(stationary, brightness);
      }

      public Small(boolean stationary, float red, float green, float blue) {
         super(stationary, red, green, blue);
      }

      @NotNull
      @Override
      protected CRParticleTypes getParticleType() {
         return CRParticleTypes.SMOKE_PUFF_SMALL;
      }

      @Override
      public MapCodec<PuffSmokeParticleData.Small> getCodec(ParticleType<PuffSmokeParticleData.Small> type) {
         return CODEC;
      }

      @Override
      public StreamCodec<FriendlyByteBuf, PuffSmokeParticleData.Small> getStreamCodec() {
         return STREAM_CODEC;
      }

      @Override
      public SpriteParticleRegistration<PuffSmokeParticleData.Small> getMetaFactory() {
         return PuffSmokeParticle.Factory::new;
      }

      @Override
      public float getQuadSize() {
         return 0.5F;
      }
   }
}
