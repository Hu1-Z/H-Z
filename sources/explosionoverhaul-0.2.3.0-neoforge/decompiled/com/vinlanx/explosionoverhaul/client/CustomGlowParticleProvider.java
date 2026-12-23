package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.CustomGlowParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;

public class CustomGlowParticleProvider implements ParticleProvider<CustomGlowParticleOptions> {
   public CustomGlowParticleProvider(SpriteSet pSprites) {
   }

   public Particle createParticle(
      CustomGlowParticleOptions options, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed
   ) {
      return new CustomGlowParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, options);
   }
}
