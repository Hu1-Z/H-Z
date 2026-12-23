package hz.performance.mixin;

import hz.performance.profile.ClientProfiles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="pigcart.particlerain.config.ParticleData$SpawnPos",remap=false)
abstract class ParticleProfileRadiusMixin {
    @Inject(method="renderDistance()I",at=@At("RETURN"),cancellable=true,require=1)
    private void hz$distance(CallbackInfoReturnable<Integer> cir) {
        int original=cir.getReturnValueI();
        int cap=ClientProfiles.get().distance(original);
        if (cap != original) cir.setReturnValue(cap);
    }
}
