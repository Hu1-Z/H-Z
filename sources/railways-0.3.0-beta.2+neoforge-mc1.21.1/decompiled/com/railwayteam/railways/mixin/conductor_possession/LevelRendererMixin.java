package com.railwayteam.railways.mixin.conductor_possession;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = LevelRenderer.class, priority = 1200)
public class LevelRendererMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getX()D"), require = 0)
   private double railways$getX(LocalPlayer instance) {
      return this.minecraft.getCameraEntity() instanceof ConductorEntity conductor ? conductor.getX() : instance.getX();
   }

   @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getY()D"), require = 0)
   private double railways$getY(LocalPlayer instance) {
      return this.minecraft.getCameraEntity() instanceof ConductorEntity conductor ? conductor.getY() : instance.getY();
   }

   @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getZ()D"), require = 0)
   private double railways$getZ(LocalPlayer instance) {
      return this.minecraft.getCameraEntity() instanceof ConductorEntity conductor ? conductor.getZ() : instance.getZ();
   }
}
