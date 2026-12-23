package com.macatmovie.livingwind.client;

import java.util.Set;
import net.minecraft.client.particle.Particle;
import org.jetbrains.annotations.Nullable;

public final class BuiltinParticleClassBlacklist {
   private static final Set<String> IMMUNE_CLASSES = Set.of(
      "org.orecruncher.dsurround.effects.particles.FireflyParticle",
      "org.orecruncher.dsurround.effects.particles.WaterFoam",
      "org.orecruncher.dsurround.effects.particles.WaterRippleParticle",
      "com.ninni.spawn.client.particles.FlyParticle",
      "com.ninni.spawn.client.particles.WanderingFlyParticle",
      "com.ninni.spawn.client.particles.OrbitingFlyParticle",
      "com.ninni.spawn.client.particles.DragonflyParticle",
      "waves.client.particle.WaveParticleHandler",
      "plus.dragons.visuality.particle.SparkleParticle",
      "plus.dragons.visuality.particle.SlimeParticle",
      "plus.dragons.visuality.particle.SolidFallingParticle",
      "plus.dragons.visuality.particle.FeatherParticle",
      "plus.dragons.visuality.particle.ChargeParticle",
      "plus.dragons.visuality.particle.WaterCircleParticle",
      "visuality.particle.SparkleParticle",
      "visuality.particle.SlimeParticle",
      "visuality.particle.SolidFallingParticle",
      "visuality.particle.FeatherParticle",
      "visuality.particle.ChargeParticle",
      "visuality.particle.WaterCircleParticle",
      "com.rimo.footprintparticle.particle.FootprintParticle",
      "com.rimo.footprintparticle.particle.WatermarkParticle",
      "com.rimo.footprintparticle.particle.SnowDustParticle",
      "com.rimo.footprintparticle.particle.WaterSplashParticle",
      "dev.xylonity.explosiveenhancement.particle.custom.BlastWaveParticle",
      "dev.xylonity.explosiveenhancement.particle.custom.FireballParticle",
      "dev.xylonity.explosiveenhancement.particle.custom.ShockwaveParticle",
      "dev.xylonity.explosiveenhancement.particle.custom.SmokeParticle",
      "dev.xylonity.explosiveenhancement.particle.custom.SparksParticle",
      "dev.xylonity.explosiveenhancement.particle.custom.BubbleParticle",
      "dev.xylonity.explosiveenhancement.particle.custom.UnderwaterBlastwaveParticle",
      "dev.xylonity.explosiveenhancement.particle.custom.UnderwaterSparksParticle"
   );
   private static final ClassValue<Boolean> IMMUNE_BY_CLASS = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> type) {
         String name = type.getName();
         return name.startsWith("com.corosus.watut.particle.") || BuiltinParticleClassBlacklist.IMMUNE_CLASSES.contains(name);
      }
   };

   private BuiltinParticleClassBlacklist() {
   }

   public static boolean contains(@Nullable Particle particle) {
      return particle != null && IMMUNE_BY_CLASS.get(particle.getClass());
   }
}
