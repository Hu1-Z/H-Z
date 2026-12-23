package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.base.datafixerapi.DataFixesInternals;
import net.minecraft.client.HotbarManager;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HotbarManager.class)
public abstract class HotbarStorageMixin {
   @Inject(
      method = "save",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NbtIo;write(Lnet/minecraft/nbt/CompoundTag;Ljava/nio/file/Path;)V"),
      require = 0
   )
   private void addModDataVersions(CallbackInfo ci, @Local CompoundTag compound) {
      DataFixesInternals.get().addModDataVersions(compound);
   }
}
