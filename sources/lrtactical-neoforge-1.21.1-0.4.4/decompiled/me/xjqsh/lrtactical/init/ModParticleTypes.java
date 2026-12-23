package me.xjqsh.lrtactical.init;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticleTypes {
   public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "lrtactical");
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SMOKE_CLOUD = PARTICLE_TYPES.register(
      "smoke_cloud", () -> new SimpleParticleType(true)
   );
}
