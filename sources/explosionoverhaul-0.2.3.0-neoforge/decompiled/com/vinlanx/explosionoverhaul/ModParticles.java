package com.vinlanx.explosionoverhaul;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticles {
   public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "explosionoverhaul");
   public static final Supplier<ParticleType<CustomGlowParticleOptions>> CUSTOM_GLOW = PARTICLE_TYPES.register(
      "custom_glow", () -> new ParticleType<CustomGlowParticleOptions>(true) {
         public MapCodec<CustomGlowParticleOptions> codec() {
            return CustomGlowParticleOptions.CODEC;
         }

         public StreamCodec<? super RegistryFriendlyByteBuf, CustomGlowParticleOptions> streamCodec() {
            return CustomGlowParticleOptions.STREAM_CODEC;
         }
      }
   );
   public static final Supplier<ParticleType<PlasmaParticleOptions>> PLASMA = PARTICLE_TYPES.register(
      "plasma", () -> new ParticleType<PlasmaParticleOptions>(false) {
         public MapCodec<PlasmaParticleOptions> codec() {
            return PlasmaParticleOptions.CODEC;
         }

         public StreamCodec<? super RegistryFriendlyByteBuf, PlasmaParticleOptions> streamCodec() {
            return PlasmaParticleOptions.STREAM_CODEC;
         }
      }
   );
   public static final Supplier<ParticleType<SmokeParticleOptions>> CUSTOM_SMOKE = PARTICLE_TYPES.register(
      "smoke", () -> new ParticleType<SmokeParticleOptions>(false) {
         public MapCodec<SmokeParticleOptions> codec() {
            return SmokeParticleOptions.CODEC;
         }

         public StreamCodec<? super RegistryFriendlyByteBuf, SmokeParticleOptions> streamCodec() {
            return SmokeParticleOptions.STREAM_CODEC;
         }
      }
   );
   public static final Supplier<SimpleParticleType> LINE_SPARK = PARTICLE_TYPES.register("line_spark", () -> new SimpleParticleType(true));

   public static void register(IEventBus eventBus) {
      PARTICLE_TYPES.register(eventBus);
   }
}
