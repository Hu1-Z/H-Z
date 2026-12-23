package com.tryken.trydeas_meleez.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class BloodParticleType extends ParticleType<BloodParticleType.BloodParticleData> {
   public BloodParticleType() {
      super(false);
   }

   public MapCodec<BloodParticleType.BloodParticleData> codec() {
      return BloodParticleType.BloodParticleData.CODEC;
   }

   public StreamCodec<? super RegistryFriendlyByteBuf, BloodParticleType.BloodParticleData> streamCodec() {
      return BloodParticleType.BloodParticleData.STREAM_CODEC;
   }

   public static class BloodParticleData implements ParticleOptions {
      public static final BloodParticleType.BloodParticleData INSTANCE = new BloodParticleType.BloodParticleData();
      public static final MapCodec<BloodParticleType.BloodParticleData> CODEC = MapCodec.unit(INSTANCE);
      public static final StreamCodec<RegistryFriendlyByteBuf, BloodParticleType.BloodParticleData> STREAM_CODEC = StreamCodec.unit(INSTANCE);

      public ParticleType<?> getType() {
         return (ParticleType<?>)ModParticles.BLOOD_PARTICLE.get();
      }
   }
}
