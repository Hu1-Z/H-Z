package com.alcatrazescapee.primalwinter.platform.client;

import java.util.function.Function;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

@FunctionalInterface
public interface ParticleProviderCallback {
   <T extends ParticleOptions> void accept(ParticleType<T> var1, Function<SpriteSet, ParticleProvider<T>> var2);
}
