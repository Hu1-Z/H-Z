package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.client.animation.AnimationChannelContent;
import hz.performance.animation.SquadCache;
import hz.performance.animation.SquadPrecompute;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="com.tacz.guns.api.client.animation.interpolator.CustomInterpolator", remap=false)
abstract class TaczSquadMixin {
    @Inject(method="compile(Lcom/tacz/guns/api/client/animation/AnimationChannelContent;)V",
        at=@At("RETURN"), require=1, remap=false)
    private void hz$prewarm(AnimationChannelContent content, CallbackInfo ci) {
        SquadPrecompute.schedule(content);
    }

    @WrapOperation(method="squad([F[F[F[FF)[F", at=@At(value="INVOKE",
        target="Lcom/tacz/guns/api/client/animation/interpolator/CustomInterpolator;intermediate(Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;)[F",
        remap=false), require=2, remap=false)
    private static float[] hz$reuseControlPoint(Quaternionf a, Quaternionf b, Quaternionf c,
                                                Operation<float[]> original) {
        if (!hz.performance.RuntimeSwitch.enabled() || !SquadPrecompute.ENABLED) return original.call(a,b,c);
        SquadCache cache = SquadPrecompute.current();
        SquadCache.Key key = SquadCache.Key.of(a,b,c);
        float[] cached = cache.get(key);
        if (cached != null) { SquadPrecompute.hit(); return cached; }
        SquadPrecompute.miss();
        float[] result = original.call(a,b,c);
        cache.put(key,result);
        return result;
    }
}
