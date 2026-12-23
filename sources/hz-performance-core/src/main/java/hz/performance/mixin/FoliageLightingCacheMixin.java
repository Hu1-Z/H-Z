package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import hz.performance.foliage.SectionLightingCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.minecraft.client.renderer.block.ModelBlockRenderer$Cache", remap = false)
abstract class FoliageLightingCacheMixin {
    @WrapMethod(method = "getLightColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I", require = 1)
    private int hz$light(BlockState state, BlockAndTintGetter level, BlockPos pos, Operation<Integer> original) {
        SectionLightingCache cache = SectionLightingCache.current();
        if (cache == null) return original.call(state,level,pos);
        return cache.light(level,state,pos.asLong(),() -> original.call(state,level,pos));
    }

    @WrapMethod(method = "getShadeBrightness(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)F", require = 1)
    private float hz$shade(BlockState state, BlockAndTintGetter level, BlockPos pos, Operation<Float> original) {
        SectionLightingCache cache = SectionLightingCache.current();
        if (cache == null) return original.call(state,level,pos);
        return cache.shade(level,state,pos.asLong(),() -> original.call(state,level,pos));
    }
}
