package org.admany.taczt.platform.fabric.v21.mixin.client;

import java.lang.reflect.Field;
import org.admany.taczt.platform.fabric.v21.client.RenderPassProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.CompositeRenderer", remap = false)
public abstract class IrisCompositeProfileMixin {
   @Unique
   private String taczt$label;
   @Unique
   private int taczt$query = -1;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void taczt$label(CallbackInfo ci) {
      try {
         Field field = this.getClass().getDeclaredField("textureStage");
         field.setAccessible(true);
         this.taczt$label = "iris/" + field.get(this);
      } catch (ReflectiveOperationException failure) {
         throw new IllegalStateException("Cannot identify Iris composite stage", failure);
      }
   }

   @Inject(method = "renderAll", at = @At("HEAD"))
   private void taczt$begin(CallbackInfo ci) {
      this.taczt$query = RenderPassProfiler.begin(this.taczt$label);
   }

   @Inject(method = "renderAll", at = @At("RETURN"))
   private void taczt$end(CallbackInfo ci) {
      RenderPassProfiler.end(this.taczt$query);
      this.taczt$query = -1;
   }
}
