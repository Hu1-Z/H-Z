package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.ParticleWaterProtection;
import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.thebeyond.client.particle.WindParticle", remap = false)
public abstract class BeyondWindParticleMixin {
   private static final ResourceLocation WIND_ID = ResourceLocation.fromNamespaceAndPath("the_beyond", "wind");

   @Inject(method = "move()V", at = @At("TAIL"), require = 0, remap = false)
   private void livingwind$steerBeyondWind(CallbackInfo ci) {
      if ((Boolean)ClientWindConfig.BEYOND_WIND_PARTICLE_COMPAT.get() && ClientWindState.hasServerState() && !ClientWindState.dimensionWindDisabled()) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null && level.dimension() == Level.END) {
            Particle self = (Particle)this;
            if (self instanceof WindParticleAccess a && WIND_ID.equals(a.livingwind$getParticleType()) && ParticleWindFilter.allowsBeyondWindSteering(self)) {
               double x = a.livingwind$getPositionX();
               double y = a.livingwind$getPositionY();
               double z = a.livingwind$getPositionZ();
               if (!ParticleWaterProtection.isSubmerged(x, y, z)) {
                  float strength = ClientWindState.strengthAt(x, y, z);
                  if (!(strength < 0.02F)) {
                     float speed = Math.min(0.22F, Math.max(0.0F, strength) * 0.09F);
                     a.livingwind$setHorizontalVelocity(
                        WindMath.windX(speed, ClientWindState.directionDegrees()), WindMath.windZ(speed, ClientWindState.directionDegrees())
                     );
                  }
               }
            }
         }
      }
   }
}
