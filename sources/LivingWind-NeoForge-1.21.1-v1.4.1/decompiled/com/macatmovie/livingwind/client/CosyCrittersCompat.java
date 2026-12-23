package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.api.ParticleWindApi;

public final class CosyCrittersCompat {
   private static final String CRITTER_PARTICLE_CLASS = "pigcart.cosycritters.particle.CritterParticle";

   private CosyCrittersCompat() {
   }

   public static void register() {
      try {
         ClassLoader loader = CosyCrittersCompat.class.getClassLoader();
         Class<?> critterParticle = Class.forName("pigcart.cosycritters.particle.CritterParticle", false, loader);
         ParticleWindApi.registerImmuneParticleClass(critterParticle);
      } catch (ClassNotFoundException | LinkageError var2) {
      }
   }
}
