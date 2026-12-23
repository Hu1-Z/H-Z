package hz.performance.mixin;

import hz.performance.map.TopSection;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="xaero.map.MapWriter", remap=false)
abstract class MapHeightMixin {
    @Unique private static final boolean hz$top = Boolean.parseBoolean(System.getProperty("hz.map.topDown","true"));
    @Inject(method="getSectionBasedHeight(Lnet/minecraft/world/level/chunk/LevelChunk;I)I",at=@At("HEAD"),cancellable=true)
    private void hz$highest(LevelChunk chunk, int start, CallbackInfoReturnable<Integer> cir) {
        if (hz$top) cir.setReturnValue(TopSection.height(chunk.getSections(),chunk.getMinBuildHeight(),
            start,LevelChunkSection::hasOnlyAir));
    }
}
