package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import hz.performance.foliage.NearestCandidateGate;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Compatibility patch for MC2 Interactive Foliage 2.2.1, by KartO and contributors.
 * No game state, GL calls, or mesh generation is moved off the render thread.
 */
@Mixin(targets = "net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer", remap = false)
abstract class FoliageNearestMixin {
    @Unique
    private static final boolean hz$pruning =
        Boolean.parseBoolean(System.getProperty("hz.foliage.prune", "true"));

    @WrapOperation(
        method = "buildNearest(Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/culling/Frustum;)V",
        at = @At(value = "INVOKE",
            target = "Lnet/karto/mc2/mc2_interactivefoliage/gpu/GpuFoliageRenderer;inView(JLnet/minecraft/client/renderer/culling/Frustum;Ljava/lang/Object;)Z",
            remap = false),
        require = 1,
        remap = false
    )
    private static boolean hz$pruneVisibility(
        long key, Frustum frustum, Object sodium, Operation<Boolean> original,
        @Local(ordinal = 0) double[] distances,
        @Local(ordinal = 0) double rawDistance
    ) {
        if (hz$pruning && distances.length == 16 &&
                NearestCandidateGate.canSkipVisibility(rawDistance, distances[15])) {
            // Even the unpenalized distance cannot enter the top 16. The original
            // loop will discard it. Returning true avoids an unnecessary visibility test.
            hz.performance.Metrics.VISIBILITY_SKIP.inc();
            return true;
        }
        return original.call(key, frustum, sodium);
    }
}
