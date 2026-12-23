package net.raphimc.immediatelyfast.injection.mixins.core.compat.kupe;

import java.util.function.Function;
import net.lenni0451.reflect.accessor.FieldAccessor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "cc/cosmetica/kupe/impl/text/FormattedCharSeqRenderer", remap = false)
@Pseudo
public abstract class MixinKupe_FormattedCharSeqRenderer {
   @Unique
   private static final Function<Object, GuiGraphics> DRAW_CONTEXT_EXTRACTOR;
   @Unique
   private Object immediatelyFast$canvas;

   @Inject(method = "render", at = @At("HEAD"))
   private void captureCanvas(@Coerce Object canvas, int x, int y, int colour, CallbackInfo ci) {
      this.immediatelyFast$canvas = canvas;
   }

   @Redirect(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderBuffers;bufferSource()Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
      )
   )
   private BufferSource useCorrectVertexConsumerProvider(RenderBuffers instance) {
      return DRAW_CONTEXT_EXTRACTOR.apply(this.immediatelyFast$canvas).bufferSource;
   }

   static {
      try {
         Class<?> poseCanvasClass = Class.forName("cc.cosmetica.kupe.impl.PoseCanvas");
         DRAW_CONTEXT_EXTRACTOR = (Function<Object, GuiGraphics>)FieldAccessor.makeDynamicGetter(Function.class, poseCanvasClass.getDeclaredField("graphics"));
      } catch (Throwable t) {
         throw new RuntimeException("Failed to initialize Kupe compatibility. Try updating Kupe and ImmediatelyFast before reporting this on GitHub", t);
      }
   }
}
