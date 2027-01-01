package hz.performance.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Field is declared on WeatherParticle, not on CustomParticle. */
@Mixin(targets = "pigcart.particlerain.particle.WeatherParticle", remap = false)
public interface WeatherParticleAccessor {
    @Accessor(value = "doCollisionAnim", remap = false)
    boolean hz$isCollisionAnimating();
}
