package org.admany.taczt.platform.fabric.v21.mixin;

import com.tacz.guns.resource.manager.LazyJsonDataManager;
import java.io.BufferedReader;
import java.io.IOException;
import net.minecraft.class_2960;
import net.minecraft.class_3298;
import net.minecraft.class_3300;
import net.minecraft.class_3695;
import org.admany.taczt.platform.fabric.v21.core.cache.CompressedResourceCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LazyJsonDataManager.class, remap = false)
public abstract class LazyJsonDataManagerMixin {
   @Inject(method = "prepare", at = @At("HEAD"), require = 1)
   private void taczt$beginResourceGeneration(class_3300 manager, class_3695 profiler, CallbackInfoReturnable<?> callback) {
      CompressedResourceCache.beginGeneration(this);
   }

   @Inject(method = "readResourceElement", at = @At("HEAD"), require = 1)
   private void taczt$beginResourceRead(class_3300 manager, class_2960 resourcePath, CallbackInfoReturnable<?> callback) {
      CompressedResourceCache.beginRead(this, resourcePath);
   }

   @Inject(method = "readResourceElement", at = @At("RETURN"), require = 1)
   private void taczt$endResourceRead(class_3300 manager, class_2960 resourcePath, CallbackInfoReturnable<?> callback) {
      CompressedResourceCache.endRead();
   }

   @Redirect(
      method = "openReader",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/Resource;openAsReader()Ljava/io/BufferedReader;", remap = true),
      require = 1,
      remap = true
   )
   private BufferedReader taczt$openCachedReader(class_3298 resource) throws IOException {
      return CompressedResourceCache.openReader(resource);
   }
}
