package com.moulberry.axiom.mixin.compat;

import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded(value = "sodium", minVersion = "0.7.0")
@Mixin(RenderSectionManager.class)
public class MixinSodiumRenderSectionManager {
   @Shadow
   @Final
   private RenderRegionManager regions;

   @Inject(method = "prepareFrame", at = @At("HEAD"), require = 0)
   public void prepareFrame(CallbackInfo ci) {
      if (ChunkRenderOverrider.hasOverridenChunksChanged()) {
         for (RenderRegion region : this.regions.getLoadedRegions()) {
            region.clearAllCachedBatches();
         }
      }
   }
}
