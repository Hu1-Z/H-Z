package dev.acoustics.mixin;

import com.tacz.guns.sound.SoundManager;
import dev.acoustics.Acoustics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SoundManager.class, remap = false)
abstract class ShotMixin {
   @Inject(method = "sendSoundToNearby", at = @At("HEAD"), cancellable = true)
   private static void acoustics$send(
      LivingEntity var0, int var1, ResourceLocation var2, ResourceLocation var3, String var4, float var5, float var6, CallbackInfo var7
   ) {
      if (Acoustics.broadcast(var0, var2, var3, var4, var5, var6)) {
         var7.cancel();
      }
   }
}
