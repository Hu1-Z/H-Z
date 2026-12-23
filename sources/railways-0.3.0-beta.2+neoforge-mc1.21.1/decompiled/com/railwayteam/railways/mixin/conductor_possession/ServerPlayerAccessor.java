package com.railwayteam.railways.mixin.conductor_possession;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerPlayer.class)
public interface ServerPlayerAccessor {
   @Accessor("camera")
   @Mutable
   void setCamera(Entity var1);

   @Accessor("camera")
   Entity getCamera();
}
