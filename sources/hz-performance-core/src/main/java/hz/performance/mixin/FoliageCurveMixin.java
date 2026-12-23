package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hz.performance.foliage.CurveCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets="net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer$SwayAnchor", remap=false)
abstract class FoliageCurveMixin {
    @Unique private static final boolean hz$curve = Boolean.parseBoolean(System.getProperty("hz.foliage.curve","true"));
    @WrapOperation(method="weightAt(F)F", at=@At(value="INVOKE",
        target="Lnet/karto/mc2/mc2_interactivefoliage/gpu/GpuFoliageRenderer$SwayAnchor;curveAt(FIZ)F"),require=1)
    private float hz$weight(float distance, int length, boolean hanging, Operation<Float> original) {
        if (!hz$curve) return original.call(distance,length,hanging);
        CurveCache cache = CurveCache.current();
        float result = cache.lookup(distance,length,hanging);
        if (Float.isNaN(result)) {
            result = original.call(distance,length,hanging);
            cache.put(distance,length,hanging,result);
        }
        return result;
    }
}
