package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.util.LanternParticleFollow;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = ParticleEngine.class, priority = 900)
public abstract class LanternParticleSpawnMixin {
   @ModifyVariable(
      method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private double swinginglanterns$followX(
      double value, ParticleOptions effect, double x, double y, double z, double velocityX, double velocityY, double velocityZ
   ) {
      return LanternParticleFollow.isArmed() ? LanternParticleFollow.component(0, x, y, z) : value;
   }

   @ModifyVariable(
      method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
      at = @At("HEAD"),
      ordinal = 1,
      argsOnly = true
   )
   private double swinginglanterns$followY(
      double value, ParticleOptions effect, double x, double y, double z, double velocityX, double velocityY, double velocityZ
   ) {
      return LanternParticleFollow.isArmed() ? LanternParticleFollow.component(1, x, y, z) : value;
   }

   @ModifyVariable(
      method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
      at = @At("HEAD"),
      ordinal = 2,
      argsOnly = true
   )
   private double swinginglanterns$followZ(
      double value, ParticleOptions effect, double x, double y, double z, double velocityX, double velocityY, double velocityZ
   ) {
      return LanternParticleFollow.isArmed() ? LanternParticleFollow.component(2, x, y, z) : value;
   }
}
