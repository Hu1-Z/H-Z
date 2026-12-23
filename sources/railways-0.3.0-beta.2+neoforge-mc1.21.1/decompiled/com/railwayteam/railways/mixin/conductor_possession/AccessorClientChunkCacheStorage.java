package com.railwayteam.railways.mixin.conductor_possession;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.multiplayer.ClientChunkCache$Storage")
public interface AccessorClientChunkCacheStorage {
   @Accessor("viewCenterX")
   int railways$getViewCenterX();

   @Accessor("viewCenterX")
   void railways$setViewCenterX(int var1);

   @Accessor("viewCenterZ")
   int railways$getViewCenterZ();

   @Accessor("viewCenterZ")
   void railways$setViewCenterZ(int var1);
}
