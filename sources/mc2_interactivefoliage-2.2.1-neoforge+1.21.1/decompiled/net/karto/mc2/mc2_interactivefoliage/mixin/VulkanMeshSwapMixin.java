package net.karto.mc2.mc2_interactivefoliage.mixin;

import net.karto.mc2.mc2_interactivefoliage.gpu.VulkanBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.vulkanmod.render.chunk.build.task.TaskDispatcher", remap = false)
public abstract class VulkanMeshSwapMixin {
   @Inject(method = "doSectionUpdate", at = @At("RETURN"), require = 0, remap = false)
   private void mc2$foliageChunkMeshSwapped(@Coerce Object result, CallbackInfo ci) {
      VulkanBridge.onSectionUpdated(result);
   }
}
