package com.railwayteam.railways.mixin;

import com.railwayteam.railways.base.datafixerapi.DataFixesInternals;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.IOWorker;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IOWorker.class)
public class MixinIOWorker {
   @Inject(method = "store", at = @At("HEAD"))
   private void storeDFUVersion(ChunkPos chunkPos, @Nullable CompoundTag chunkData, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
      if (chunkData != null) {
         DataFixesInternals.get().addModDataVersions(chunkData);
      }
   }
}
