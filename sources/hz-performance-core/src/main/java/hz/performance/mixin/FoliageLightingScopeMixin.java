package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hz.performance.foliage.SectionLightingCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer", remap = false)
abstract class FoliageLightingScopeMixin {
    @WrapOperation(method = "rebuild(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/ClientLevel;J)V",
        at = @At(value = "INVOKE", target = "Lnet/karto/mc2/mc2_interactivefoliage/gpu/GpuFoliageRenderer;meshSection(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/ClientLevel;J)V", remap = false),
        require = 1, remap = false)
    private static void hz$cacheSectionLighting(Minecraft minecraft, ClientLevel level, long key, Operation<Void> original) {
        long start = hz.performance.Metrics.ON ? System.nanoTime() : 0;
        try {
            SectionLightingCache.during(() -> original.call(minecraft,level,key));
        } finally {
            if (hz.performance.Metrics.ON) {
                hz.performance.Metrics.SECTIONS.inc();
                hz.performance.Metrics.SECTION_NS.add(System.nanoTime() - start);
            }
        }
    }
}
