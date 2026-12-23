package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.sound.SoundLimit;
import com.mojang.blaze3d.audio.Library;
import com.mojang.logging.LogUtils;
import net.minecraft.util.Mth;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Library.class)
public class LibraryMixin {
   private static final Logger LOGGER = LogUtils.getLogger();

   @Inject(method = "init(Ljava/lang/String;Z)V", at = @At("HEAD"))
   private void onInitHead(String deviceSpecifier, boolean enableHrtf, CallbackInfo ci) {
      LOGGER.info("LibraryMixin: init called, will patch sound limits (static={}, streaming={})", SoundLimit.maxSourcesCount, SoundLimit.maxStreamingSources);
   }

   @Redirect(method = "init(Ljava/lang/String;Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I", ordinal = 0))
   private int redirectStreamingClamp(int value, int min, int max) {
      return Mth.clamp(value, min, SoundLimit.maxStreamingSources);
   }

   @Redirect(method = "init(Ljava/lang/String;Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I", ordinal = 1))
   private int redirectStaticClamp(int value, int min, int max) {
      return Mth.clamp(value, min, SoundLimit.maxSourcesCount);
   }
}
