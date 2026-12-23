package com.railwayteam.railways.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LocalPlayer.class)
public interface AccessorLocalPlayer {
   @Accessor("xRotLast")
   float railways$getXRotLast();

   @Accessor("yRotLast")
   float railways$getYRotLast();
}
