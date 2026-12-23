package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.client.Model2DOutlineCache;
import bin.cnpcplus.perf.client.RenderResourceCaches;
import bin.cnpcplus.perf.client.WeakInvalidationRegistry;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.shared.client.model.Model2DRenderer;
import noppes.npcs.shared.client.model.NopModelPart;
import noppes.npcs.shared.client.model.util.Polygon;
import noppes.npcs.shared.common.util.NopVector2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Model2DRenderer.class, remap = false)
public abstract class MixinModel2DRendererInit implements WeakInvalidationRegistry.Resettable {
   @Shadow
   @Final
   private int width;
   @Shadow
   @Final
   private int height;
   @Shadow
   @Final
   private NopVector2i texPos;
   @Shadow
   @Final
   private float x1;
   @Shadow
   @Final
   private float x2;
   @Shadow
   @Final
   private float y1;
   @Shadow
   @Final
   private float y2;
   @Shadow
   @Final
   private Map<ResourceLocation, Polygon[]> compiled;

   @Unique
   private Model2DOutlineCache.Key cnpcplus$key(ResourceLocation location) {
      NopModelPart part = (NopModelPart)this;
      return new Model2DOutlineCache.Key(
         location, this.texPos.x, this.texPos.y, this.width, this.height, part.xTexSize, part.yTexSize, this.x1, this.x2, this.y1, this.y2
      );
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void cnpcplus$register(CallbackInfo ci) {
      RenderResourceCaches.register(this);
   }

   @Inject(method = "init", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$lookup(ResourceLocation location, CallbackInfoReturnable<Polygon[]> cir) {
      if (RenderResourceCaches.outlineCacheEnabled && location != null) {
         Polygon[] value = Model2DOutlineCache.get(this.cnpcplus$key(location));
         if (value != null) {
            cir.setReturnValue(value);
         }
      }
   }

   @Inject(method = "init", at = @At("RETURN"))
   private void cnpcplus$remember(ResourceLocation location, CallbackInfoReturnable<Polygon[]> cir) {
      if (RenderResourceCaches.outlineCacheEnabled && location != null) {
         Model2DOutlineCache.put(this.cnpcplus$key(location), (Polygon[])cir.getReturnValue());
         this.compiled.clear();
      }
   }

   @Redirect(method = "init", at = @At(value = "INVOKE", target = "Ljavax/imageio/ImageIO;read(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"))
   private BufferedImage cnpcplus$closeStream(InputStream stream) throws IOException {
      try (InputStream input = stream) {
         return ImageIO.read(input);
      }
   }

   @Override
   public void cnpcplus$resetRenderCache() {
      this.compiled.clear();
   }
}
