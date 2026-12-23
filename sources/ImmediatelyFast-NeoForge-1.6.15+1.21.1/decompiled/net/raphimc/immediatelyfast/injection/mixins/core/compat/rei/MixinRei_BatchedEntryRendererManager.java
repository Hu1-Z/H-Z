package net.raphimc.immediatelyfast.injection.mixins.core.compat.rei;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "me/shedaniel/rei/impl/client/gui/widget/BatchedEntryRendererManager", remap = false)
@Pseudo
public abstract class MixinRei_BatchedEntryRendererManager {
   @Redirect(
      method = "renderBatched",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderBuffers;bufferSource()Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
      )
   )
   private static BufferSource useCorrectVertexConsumerProvider(RenderBuffers instance, @Local(argsOnly = true) GuiGraphics context) {
      return context.bufferSource();
   }
}
