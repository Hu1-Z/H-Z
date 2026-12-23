package com.duffopuffo.weatherglass.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

public final class WeatherBehind {
   @Nullable
   private static RenderTarget beforeTranslucent;
   @Nullable
   private static RenderTarget whole;
   private static boolean kept;

   private WeatherBehind() {
   }

   private static boolean wanted(Minecraft mc) {
      return mc.level != null && mc.level.getRainLevel(1.0F) > 0.0F && !Minecraft.useShaderTransparency() && !FogBlurRenderer.shaderPack();
   }

   public static void beforeTranslucent() {
      kept = false;
      Minecraft mc = Minecraft.getInstance();
      if (wanted(mc)) {
         RenderTarget main = mc.getMainRenderTarget();
         beforeTranslucent = sized(beforeTranslucent, main);
         whole = sized(whole, main);
         beforeTranslucent.copyDepthFrom(main);
         main.bindWrite(false);
         kept = true;
      }
   }

   public static void beforeWeather() {
      if (kept && beforeTranslucent != null && whole != null) {
         RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
         whole.copyDepthFrom(main);
         main.copyDepthFrom(beforeTranslucent);
         main.bindWrite(false);
      }
   }

   public static void afterWeather() {
      if (kept && whole != null) {
         kept = false;
         RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
         main.copyDepthFrom(whole);
         main.bindWrite(false);
      }
   }

   private static RenderTarget sized(@Nullable RenderTarget target, RenderTarget main) {
      if (target == null) {
         return new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
      }

      if (target.width != main.width || target.height != main.height) {
         target.resize(main.width, main.height, Minecraft.ON_OSX);
      }

      return target;
   }
}
