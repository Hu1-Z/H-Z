package com.euphoriapatches.euphoria_patcher.neoforge.mixin;

import com.euphoriapatches.euphoria_patcher.features.steganography.NativeImageEmbedHelper;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.nio.file.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NativeImage.class)
public class NativeImageMixin {
   @Inject(method = "writeToFile(Ljava/io/File;)V", at = @At("HEAD"))
   private void euphoriaPatcher$onWriteToFile(File file, CallbackInfo ci) {
      NativeImageEmbedHelper.embed(this, file);
   }

   @Inject(method = "writeToFile(Ljava/io/File;)V", at = @At("RETURN"))
   private void euphoriaPatcher$onWriteToFileReturn(File file, CallbackInfo ci) {
      NativeImageEmbedHelper.createDebugScreenshot(this, file);
   }

   @Inject(method = "writeToFile(Ljava/nio/file/Path;)V", at = @At("HEAD"), require = 0)
   private void euphoriaPatcher$onWriteToPath(Path path, CallbackInfo ci) {
      NativeImageEmbedHelper.embed(this, path);
   }

   @Inject(method = "writeToFile(Ljava/nio/file/Path;)V", at = @At("RETURN"), require = 0)
   private void euphoriaPatcher$onWriteToPathReturn(Path path, CallbackInfo ci) {
      NativeImageEmbedHelper.createDebugScreenshot(this, path);
   }
}
