package hz.performance.mixin;

import hz.performance.particle.CollisionGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Particle Rain 4.0.4: skip an unused raycast after collision animation begins. */
@Mixin(targets = "pigcart.particlerain.particle.CustomParticle", remap = false)
abstract class ParticleCollisionMixin {
    @Unique
    private static final boolean hz$skipFinishedCollision =
        Boolean.parseBoolean(System.getProperty("hz.particle.skipFinishedCollision", "true"));

    @Inject(method = "tickCollisions()V", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void hz$skipUnusedRaycast(CallbackInfo ci) {
        if (CollisionGate.skipRaycast(hz$skipFinishedCollision,
                ((WeatherParticleAccessor) (Object) this).hz$isCollisionAnimating())) {
            hz.performance.Metrics.PARTICLE_SKIP.inc();
            ci.cancel();
        }
    }
}
