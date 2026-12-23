package com.railwayteam.railways.content.smokestack.particles.chimneypush;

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

public abstract class ChimneyPushParticleData<T extends ChimneyPushParticleData<T>> implements ParticleOptions, ICustomParticleDataWithSprite<T> {
   boolean leadOnly;
   float red;
   float green;
   float blue;

   protected static <T extends ChimneyPushParticleData<T>> MapCodec<T> makeCodec(ChimneyPushParticleData.Constructor<T> constructor) {
      return RecordCodecBuilder.mapCodec(
         i -> i.group(
               Codec.BOOL.fieldOf("leadOnly").forGetter(p -> p.leadOnly),
               Codec.FLOAT.fieldOf("red").forGetter(p -> p.red),
               Codec.FLOAT.fieldOf("green").forGetter(p -> p.green),
               Codec.FLOAT.fieldOf("blue").forGetter(p -> p.blue)
            )
            .apply(i, constructor::create)
      );
   }

   protected ChimneyPushParticleData() {
      this(false);
   }

   protected ChimneyPushParticleData(float red, float green, float blue) {
      this(false, red, green, blue);
   }

   protected ChimneyPushParticleData(boolean leadOnly) {
      this(leadOnly, -1.0F);
   }

   protected ChimneyPushParticleData(boolean leadOnly, float brightness) {
      this(leadOnly, brightness, brightness, brightness);
   }

   protected ChimneyPushParticleData(boolean leadOnly, float red, float green, float blue) {
      this.leadOnly = leadOnly;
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
      buffer.writeBoolean(this.leadOnly);
      buffer.writeFloat(this.red);
      buffer.writeFloat(this.green);
      buffer.writeFloat(this.blue);
   }

   @NotNull
   public String writeToString() {
      return String.format(Locale.ROOT, "%s %b %f %f %f", this.getParticleType().parameter(), this.leadOnly, this.red, this.green, this.blue);
   }

   public abstract MapCodec<T> getCodec(ParticleType<T> var1);

   public abstract StreamCodec<FriendlyByteBuf, T> getStreamCodec();

   public abstract SpriteParticleRegistration<T> getMetaFactory();

   public abstract float getQuadSize();

   public static ChimneyPushParticleData<?> create(boolean small, boolean leadOnly, @NotNull DyeColor color) {
      float idx = -(2 + color.getId());
      return create(small, leadOnly, idx, idx, idx);
   }

   public static ChimneyPushParticleData<?> create(boolean small, boolean leadOnly, float red, float green, float blue) {
      return small ? new ChimneyPushParticleData.Small(leadOnly, red, green, blue) : new ChimneyPushParticleData.Medium(leadOnly, red, green, blue);
   }

   public static ChimneyPushParticleData<?> create(boolean small, boolean leadOnly) {
      return small ? new ChimneyPushParticleData.Small(leadOnly) : new ChimneyPushParticleData.Medium(leadOnly);
   }

   @FunctionalInterface
   protected interface Constructor<T extends ChimneyPushParticleData<T>> {
      @Contract("_, _, _, _ -> new")
      T create(boolean var1, float var2, float var3, float var4);
   }

   public static class Medium extends ChimneyPushParticleData<ChimneyPushParticleData.Medium> {
      public static final MapCodec<ChimneyPushParticleData.Medium> CODEC = makeCodec(ChimneyPushParticleData.Medium::new);
      public static final StreamCodec<FriendlyByteBuf, ChimneyPushParticleData.Medium> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, ChimneyPushParticleData.Medium>() {
         public void encode(FriendlyByteBuf buffer, ChimneyPushParticleData.Medium data) {
            buffer.writeBoolean(data.leadOnly);
            buffer.writeFloat(data.red);
            buffer.writeFloat(data.green);
            buffer.writeFloat(data.blue);
         }

         public ChimneyPushParticleData.Medium decode(FriendlyByteBuf buffer) {
            return new ChimneyPushParticleData.Medium(buffer.readBoolean(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
         }
      };

      public Medium() {
      }

      public Medium(float red, float green, float blue) {
         super(red, green, blue);
      }

      public Medium(boolean leadOnly) {
         super(leadOnly);
      }

      public Medium(boolean leadOnly, float brightness) {
         super(leadOnly, brightness);
      }

      public Medium(boolean leadOnly, float red, float green, float blue) {
         super(leadOnly, red, green, blue);
      }

      @NotNull
      @Override
      protected CRParticleTypes getParticleType() {
         return CRParticleTypes.CHIMNEYPUSH_MEDIUM;
      }

      @Override
      public MapCodec<ChimneyPushParticleData.Medium> getCodec(ParticleType<ChimneyPushParticleData.Medium> type) {
         return CODEC;
      }

      @Override
      public StreamCodec<FriendlyByteBuf, ChimneyPushParticleData.Medium> getStreamCodec() {
         return STREAM_CODEC;
      }

      @Override
      public SpriteParticleRegistration<ChimneyPushParticleData.Medium> getMetaFactory() {
         return ChimneyPushParticle.Factory::new;
      }

      @Override
      public float getQuadSize() {
         return 1.25F;
      }
   }

   public static class Small extends ChimneyPushParticleData<ChimneyPushParticleData.Small> {
      public static final MapCodec<ChimneyPushParticleData.Small> CODEC = makeCodec(ChimneyPushParticleData.Small::new);
      public static final StreamCodec<FriendlyByteBuf, ChimneyPushParticleData.Small> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, ChimneyPushParticleData.Small>() {
         public void encode(FriendlyByteBuf buffer, ChimneyPushParticleData.Small data) {
            buffer.writeBoolean(data.leadOnly);
            buffer.writeFloat(data.red);
            buffer.writeFloat(data.green);
            buffer.writeFloat(data.blue);
         }

         public ChimneyPushParticleData.Small decode(FriendlyByteBuf buffer) {
            return new ChimneyPushParticleData.Small(buffer.readBoolean(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
         }
      };

      public Small() {
      }

      public Small(float red, float green, float blue) {
         super(red, green, blue);
      }

      public Small(boolean leadOnly) {
         super(leadOnly);
      }

      public Small(boolean leadOnly, float brightness) {
         super(leadOnly, brightness);
      }

      public Small(boolean leadOnly, float red, float green, float blue) {
         super(leadOnly, red, green, blue);
      }

      @NotNull
      @Override
      protected CRParticleTypes getParticleType() {
         return CRParticleTypes.CHIMNEYPUSH_SMALL;
      }

      @Override
      public MapCodec<ChimneyPushParticleData.Small> getCodec(ParticleType<ChimneyPushParticleData.Small> type) {
         return CODEC;
      }

      @Override
      public StreamCodec<FriendlyByteBuf, ChimneyPushParticleData.Small> getStreamCodec() {
         return STREAM_CODEC;
      }

      @Override
      public SpriteParticleRegistration<ChimneyPushParticleData.Small> getMetaFactory() {
         return ChimneyPushParticle.Factory::new;
      }

      @Override
      public float getQuadSize() {
         return 0.5F;
      }
   }
}
