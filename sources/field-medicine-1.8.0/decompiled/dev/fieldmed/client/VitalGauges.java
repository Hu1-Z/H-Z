package dev.fieldmed.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.fieldmed.FieldMedicine;
import dev.fieldmed.Temperature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

final class VitalGauges {
   private static final int SCALE = 4;
   private static final int W = 64;
   private static final int H = 84;
   private static final ResourceLocation GAUGES = FieldMedicine.id("dynamic/vitals");
   private static boolean registered;

   private static void build() {
      NativeImage var0 = new NativeImage(128, 420, true);

      for (int var1 = 0; var1 < 5; var1++) {
         for (int var2 = 0; var2 < 84; var2++) {
            for (int var3 = 0; var3 < 64; var3++) {
               double var4 = Math.abs((var3 + 0.5) / 4.0 - 8.0);
               double var6 = (var2 + 0.5) / 4.0;
               double var8 = Math.hypot(var4, var6 - Math.clamp(var6, 3.8, 15.6)) - 2.45;
               double var10 = Math.hypot(var4, var6 - 15.6) - 4.2;
               double var12 = 16.8 - 3.2 * var1;
               boolean var14 = var1 > 0 && (var10 <= -2.35 || var4 <= 0.56 && var6 >= var12 && var6 <= 15.6);
               var0.setPixelRGBA(var3, var2 + 84 * var1, pixel(Math.min(var8, var10), var14));
               double var15 = var6 < 10.1 ? 0.88 * var4 - 0.475 * (var6 - 1.1) : Math.hypot(var4, var6 - 13.0) - 6.1;
               boolean var17 = var6 >= 18.5 - var1 * 3.55 && var1 > 0;
               var0.setPixelRGBA(var3 + 64, var2 + var1 * 84, pixel(var15, var17));
            }
         }
      }

      Minecraft.getInstance().getTextureManager().register(GAUGES, new DynamicTexture(var0));
      registered = true;
   }

   private static int pixel(double var0, boolean var2) {
      if (var0 > 0.65) {
         return 0;
      } else if (var0 > 0.0) {
         return -1744369653;
      } else {
         return !(var0 >= -1.25) && (!var2 || !(var0 <= -1.95)) ? -2063006203 : -1;
      }
   }

   static void thermometer(GuiGraphics var0, int var1, int var2, int var3, Temperature.Stage var4, boolean var5) {
      draw(var0, var1, var2, var3, 0, var5 ? var4.ordinal() : 0, var5 ? var4.color : -6508618);
   }

   static void bloodAt(GuiGraphics var0, int var1, int var2, int var3) {
      int var4 = Math.clamp((var3 + 749) / 750, 0, 4);
      draw(var0, var1, var2, 18, 64, var4, var3 > 2000 ? -1643286 : HealthHud.bloodGrade(var3).color);
   }

   static void blood(GuiGraphics var0, int var1) {
      int var2 = Math.clamp((var1 + 749) / 750, 0, 4);
      draw(var0, 7, 7, 21, 64, var2, HealthHud.bloodGrade(var1).color);
   }

   private static void draw(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (!registered) {
         build();
      }

      var0.setColor((var6 >> 16 & 0xFF) / 255.0F, (var6 >> 8 & 0xFF) / 255.0F, (var6 & 0xFF) / 255.0F, 1.0F);
      var0.blit(GAUGES, var1, var2, Math.round(var3 * 16.0F / 21.0F), var3, var4, var5 * 84, 64, 84, 128, 420);
      var0.setColor(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
