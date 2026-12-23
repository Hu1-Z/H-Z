package net.karto.mc2.mc2_interactivefoliage.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageSplit;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSection.class)
public abstract class SectionMeshSwapMixin {
   @Inject(method = "setCompiled", at = @At("RETURN"))
   private void mc2$foliageChunkMeshSwapped(CompiledSection compiled, CallbackInfo ci) {
      BlockPos origin = ((RenderSection)this).getOrigin();
      this.mc2$reportSwap(
         SectionPos.blockToSectionCoord(origin.getX()), SectionPos.blockToSectionCoord(origin.getY()), SectionPos.blockToSectionCoord(origin.getZ())
      );
   }

   @Unique
   private void mc2$reportSwap(int sectionX, int sectionY, int sectionZ) {
      if (RenderSystem.isOnRenderThread()) {
         GpuFoliageSplit.onChunkMeshSwapped(sectionX, sectionY, sectionZ);
      } else {
         GpuFoliageSplit.onChunkMeshSwappedElsewhere(sectionX, sectionY, sectionZ);
      }
   }
}
