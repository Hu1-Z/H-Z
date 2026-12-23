package hz.performance.mixin;

import hz.performance.animation.SquadPrecompute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="com.tacz.guns.client.resource.InternalAssetLoader", remap=false)
abstract class TaczReloadMixin {
    @Inject(method="onResourceReload()V", at=@At("HEAD"), require=1, remap=false)
    private static void hz$resetAnimationCache(CallbackInfo ci) {
        SquadPrecompute.reset();
    }
}
