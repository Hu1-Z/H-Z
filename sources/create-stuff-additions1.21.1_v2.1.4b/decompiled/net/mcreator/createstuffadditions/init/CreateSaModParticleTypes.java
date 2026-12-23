package net.mcreator.createstuffadditions.init;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CreateSaModParticleTypes {
   public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(Registries.PARTICLE_TYPE, "create_sa");
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WATER_CLOUD = REGISTRY.register("water_cloud", () -> new SimpleParticleType(false));
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STEAM_CLOUD = REGISTRY.register("steam_cloud", () -> new SimpleParticleType(false));
}
