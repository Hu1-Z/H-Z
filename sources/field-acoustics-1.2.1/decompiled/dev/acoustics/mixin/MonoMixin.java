package dev.acoustics.mixin;

import com.mojang.blaze3d.audio.SoundBuffer;
import dev.acoustics.client.Mono;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundBufferLibrary.class)
abstract class MonoMixin {
   @Shadow
   @Final
   private Map<ResourceLocation, CompletableFuture<SoundBuffer>> cache;
   @Shadow
   @Final
   private ResourceProvider resourceManager;

   @Inject(method = "getCompleteBuffer", at = @At("HEAD"), cancellable = true)
   private void acoustics$buffer(ResourceLocation var1, CallbackInfoReturnable<CompletableFuture<SoundBuffer>> var2) {
      String var3 = var1.getPath();
      ResourceLocation var4;
      if (var1.getNamespace().equals("acoustics") && var3.startsWith("mono/")) {
         int var5 = var3.indexOf(47, 5);
         if (var5 <= 5) {
            return;
         }

         var4 = ResourceLocation.fromNamespaceAndPath(var3.substring(5, var5), var3.substring(var5 + 1));
      } else {
         if (!var1.getNamespace().equals("fracturepoint")
            || !var3.equals("sounds/item/armor/warborn_plate_insert.ogg") && !var3.equals("sounds/item/armor/warborn_plate_remove.ogg")) {
            return;
         }

         var4 = var1;
      }

      var2.setReturnValue(
         this.cache.computeIfAbsent(var1, var2x -> CompletableFuture.supplyAsync(() -> Mono.decode(this.resourceManager, var4), Util.nonCriticalIoPool()))
      );
   }
}
