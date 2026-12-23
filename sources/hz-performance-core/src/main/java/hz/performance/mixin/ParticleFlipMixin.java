package hz.performance.mixin;

import com.mojang.math.Axis;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="pigcart.particlerain.particle.WeatherParticle",remap=false)
abstract class ParticleFlipMixin {
    @Unique private static final boolean hz$flip = Boolean.parseBoolean(System.getProperty("hz.particle.flip","true"));
    @Unique private static final ThreadLocal<Vector3f> hz$normal = ThreadLocal.withInitial(Vector3f::new);
    @Unique private static final Quaternionf hz$rotation = Axis.YP.rotation((float)Math.PI);
    @Inject(method="turnBackfaceFlipways",at=@At("HEAD"),cancellable=true)
    private void hz$turn(Quaternionf q, Vector3f offset, CallbackInfoReturnable<Quaternionf> cir) {
        if (!hz$flip) return;
        float dot = hz$normal.get().set(0,0,1).rotate(q).normalize().dot(offset);
        hz.performance.Metrics.PARTICLE_FLIP.inc();
        cir.setReturnValue(dot > 0 ? q.mul(hz$rotation) : q);
    }
}
