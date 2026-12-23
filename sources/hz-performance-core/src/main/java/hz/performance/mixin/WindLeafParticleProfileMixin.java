package hz.performance.mixin;

import hz.performance.profile.ClientProfiles;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="com.macatmovie.livingwind.client.particle.WindLeafParticle",remap=false)
abstract class WindLeafParticleProfileMixin {
    @Inject(method="tick()V",at=@At("HEAD"),cancellable=true,require=1)
    private void hz$expireDecorativeLeaves(CallbackInfo ci) {
        if (!ClientProfiles.get().leaves()) {
            ((Particle)(Object)this).remove();
            hz.performance.Metrics.PROFILE_LEAF_REMOVED.inc();
            ci.cancel();
        }
    }
}
