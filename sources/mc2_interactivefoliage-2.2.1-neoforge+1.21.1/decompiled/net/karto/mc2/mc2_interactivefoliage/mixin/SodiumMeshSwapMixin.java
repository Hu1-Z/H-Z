package net.karto.mc2.mc2_interactivefoliage.mixin;

import java.util.Collection;
import net.karto.mc2.mc2_interactivefoliage.gpu.SodiumBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegionManager", remap = false)
public abstract class SodiumMeshSwapMixin {
   @Inject(
      method = "uploadResults(Lnet/caffeinemc/mods/sodium/client/gl/device/CommandList;Ljava/util/Collection;)V",
      at = @At("RETURN"),
      require = 0,
      remap = false
   )
   private void mc2$foliageChunkMeshesSwapped(@Coerce Object commandList, Collection<?> results, CallbackInfo ci) {
      SodiumBridge.onResultsUploaded(results);
   }
}
