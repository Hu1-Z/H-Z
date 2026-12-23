package com.duffopuffo.weatherglass.neoforge.mixin;

import com.duffopuffo.weatherglass.client.WeatherBehind;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class WeatherBehindMixin {
   @Inject(method = "renderSectionLayer", at = @At("HEAD"), require = 0)
   private void weatherglass$keepDepth(RenderType layer, double x, double y, double z, Matrix4f frustum, Matrix4f projection, CallbackInfo ci) {
      if (layer == RenderType.translucent()) {
         WeatherBehind.beforeTranslucent();
      }
   }

   @Inject(method = "renderSnowAndRain", at = @At("HEAD"), require = 0)
   private void weatherglass$beforeWeather(LightTexture light, float partialTick, double x, double y, double z, CallbackInfo ci) {
      WeatherBehind.beforeWeather();
   }

   @Inject(method = "renderSnowAndRain", at = @At("RETURN"), require = 0)
   private void weatherglass$afterWeather(LightTexture light, float partialTick, double x, double y, double z, CallbackInfo ci) {
      WeatherBehind.afterWeather();
   }
}
