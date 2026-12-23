package hz.performance.mixin;

import hz.performance.profile.ClientProfiles;
import hz.performance.profile.VisualProfile;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Throttle only the extra Primal Winter ground snow particle provider.
 * Weather geometry, snow blocks and the physics of allowed particles are preserved.
 */
@Pseudo
@Mixin(targets="com.alcatrazescapee.primalwinter.client.SnowParticle$Provider",remap=false)
abstract class PrimalSnowProfileMixin {
    @Unique private int hz$sequence;
    @Inject(method="createParticle(Lnet/minecraft/core/particles/SimpleParticleType;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDD)Lnet/minecraft/client/particle/Particle;",at=@At("HEAD"),cancellable=true,require=1)
    private void hz$groundSnow(CallbackInfoReturnable<Particle> cir) {
        VisualProfile profile = ClientProfiles.get();
        if (profile != VisualProfile.QUALITY && !profile.allowGroundSnow(hz$sequence++)) {
            hz.performance.Metrics.PROFILE_SNOW_BLOCKED.inc();
            cir.setReturnValue(null);
        }
    }
}
