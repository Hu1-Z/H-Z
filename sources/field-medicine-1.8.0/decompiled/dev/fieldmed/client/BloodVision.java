package dev.fieldmed.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import dev.fieldmed.FieldMedicine;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PostChain;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Pre;

final class BloodVision {
   private static PostChain chain;
   private static int width;
   private static int height;
   private static boolean failed;

   private BloodVision() {
   }

   static void render(Pre var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (FieldMedicineClient.hasStatus() && var1.player != null && !var1.player.isCreative() && !var1.player.isSpectator()) {
         int var2 = FieldMedicineClient.condition().getInt("blood");
         if (var2 <= 2000) {
            if (chain == null && !failed) {
               try {
                  chain = new PostChain(
                     var1.getTextureManager(), var1.getResourceManager(), var1.getMainRenderTarget(), FieldMedicine.id("shaders/post/blood_loss.json")
                  );
                  width = 0;
               } catch (IOException | RuntimeException var4) {
                  failed = true;
                  LogUtils.getLogger().warn("Field Medicine could not load its blood loss shader", var4);
               }
            }

            if (chain == null) {
               GuiGraphics var5 = var0.getGuiGraphics();
               var5.fill(0, 0, var5.guiWidth(), var5.guiHeight(), var2 <= 1000 ? 1683972711 : 812083565);
               var5.flush();
            } else {
               RenderTarget var3 = var1.getMainRenderTarget();
               if (width != var3.width || height != var3.height) {
                  width = var3.width;
                  height = var3.height;
                  chain.resize(width, height);
               }

               chain.setUniform("Saturation", var2 <= 1000 ? 0.0F : 0.62F);
               RenderSystem.disableBlend();
               RenderSystem.disableDepthTest();
               RenderSystem.resetTextureMatrix();
               chain.process(var0.getPartialTick().getGameTimeDeltaTicks());
               var3.bindWrite(true);
               RenderSystem.enableDepthTest();
            }
         }
      }
   }

   static void reload() {
      if (chain != null) {
         chain.close();
      }

      chain = null;
      failed = false;
   }
}
