package dev.fieldmed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fieldmed.BodyPart;
import dev.fieldmed.FieldMedicine;
import dev.fieldmed.Temperature;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Post;

final class HealthHud {
   static final int INK = -1576719;
   static final int MUTED = -6508618;
   static final int BORDER = -13285810;
   static final int PANEL = -300605659;
   private static final ResourceLocation TOE = FieldMedicine.id("textures/gui/toe.png");

   private HealthHud() {
   }

   static void render(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null
         && !var1.player.isSpectator()
         && !var1.options.hideGui
         && !(var1.screen instanceof HealthScreen)
         && FieldMedicineClient.hasStatus()) {
         GuiGraphics var2 = var0.getGuiGraphics();
         CompoundTag var3 = FieldMedicineClient.condition();
         if (var3.getBoolean("frost") && var1.player.isAlive()) {
            warning(var2, var1.font, true);
         } else if (!var1.player.isCreative()) {
            int var4 = var3.getInt("blood");
            if (var3.getInt("bleed") > 0) {
               int var5 = 34 + (int)(15.0 * Math.sin(var1.player.tickCount * 0.18));
               int var6 = var5 << 24 | 10688544;
               int var7 = var2.guiWidth();
               int var8 = var2.guiHeight();
               var2.fillGradient(0, 0, var7, 18, var6, 10688544);
               var2.fillGradient(0, var8 - 18, var7, var8, 10688544, var6);
            }

            if (var1.screen == null) {
               renderToe(var2);
               String var10 = FieldMedicineClient.outcome();
               if (var10 != null) {
                  PoseStack var11 = var2.pose();
                  var11.pushPose();
                  var11.translate(var2.guiWidth() / 2.0F, var2.guiHeight() / 3.0F, 840.0F);
                  var11.scale(2.0F, 2.0F, 1.0F);
                  var2.drawCenteredString(var1.font, Component.translatable(var10), 0, 0, -1);
                  var11.popPose();
               }

               if (FieldMedicineClient.showVeinWarning()) {
                  warning(var2, var1.font, false);
               }
            }
         }
      }
   }

   /** Independent from frost/damage effects and game-mode restrictions. */
   static void renderIndicators(Post event) {
      Minecraft mc=Minecraft.getInstance();
      if(mc.player==null||mc.options.hideGui||mc.player.isSpectator()||mc.screen instanceof HealthScreen)return;
      GuiGraphics g=event.getGuiGraphics();
      g.flush();
      com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f,1f,1f,1f);
      g.setColor(1f,1f,1f,1f);
      com.mojang.blaze3d.systems.RenderSystem.enableBlend();
      com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
      g.pose().pushPose();g.pose().translate(0,0,900);
      try{TacticalUi.vitals(g,mc.player,FieldMedicineClient.condition());TacticalGear.plateHud(g,mc.player);g.flush();}
      finally{g.pose().popPose();g.setColor(1f,1f,1f,1f);com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f,1f,1f,1f);}
   }

   private static void warning(GuiGraphics var0, Font var1, boolean var2) {
      MutableComponent var3 = Component.translatable(var2 ? "fieldmed.frost" : "fieldmed.warning.vein");
      int var4 = var1.width(var3);
      float var5 = Math.min(3.0F, (var0.guiWidth() - 24.0F) / Math.max(1, var4 + 10));
      PoseStack var6 = var0.pose();
      var6.pushPose();
      var6.translate(var0.guiWidth() / 2.0F, var0.guiHeight() * (var2 ? 0.39F : 0.25F), 850.0F);
      var6.scale(var5, var5, 1.0F);
      var0.fill(-var4 / 2 - 4, -4, var4 / 2 + 5, 13, var2 ? -284415685 : -280555501);
      var0.drawCenteredString(var1, var3, 0, 0, var2 ? -7672065 : -8230);
      var6.popPose();
   }

   private static void drawTrend(GuiGraphics var0, int var1) {
      if (var1 != 0) {
         int var2 = var1 > 0 ? -43696 : -11224321;
         int var3 = var1 > 0 ? 1 : -1;
         int var4 = var1 > 0 ? 12 : 22;

         for (int var5 = 0; var5 < 2; var5++) {
            int var6 = var4 + 4 * var5 * var3;

            for (int var7 = 0; var7 <= 3; var7++) {
               int var8 = var6 + var7 * var3;
               var0.fill(45 - var7, var8, 47 - var7, var8 + 1, var2);
               var0.fill(45 + var7, var8, 47 + var7, var8 + 1, var2);
            }
         }
      }
   }

   static void renderToe(GuiGraphics var0) {
      if (FieldMedicineClient.toeFlash() > 0) {
         int var1 = var0.guiWidth();
         int var2 = var0.guiHeight();
         PoseStack var3 = var0.pose();
         var3.pushPose();
         var3.translate(0.0F, 0.0F, 800.0F);
         var0.blit(TOE, 0, 0, var1, var2, 0.0F, 0.0F, 1026, 719, 1026, 719);
         var3.popPose();
      }
   }

   static BodyPart.Grade bloodGrade(int var0) {
      if (var0 <= 0) {
         return BodyPart.Grade.GREY;
      } else if (var0 <= 1000) {
         return BodyPart.Grade.RED;
      } else {
         return var0 <= 2000 ? BodyPart.Grade.YELLOW : BodyPart.Grade.GREEN;
      }
   }

   static Component bloodStatus(CompoundTag var0) {
      if (var0.getBoolean("vein")) {
         return Component.translatable("fieldmed.hud.vein");
      }

      if (var0.getBoolean("faint")) {
         return Component.translatable("fieldmed.hud.faint");
      }

      return switch (var0.getInt("bleed")) {
         case 1 -> Component.translatable("fieldmed.hud.bleeding", new Object[]{"I"});
         case 2 -> Component.translatable("fieldmed.hud.bleeding", new Object[]{"II"});
         case 3 -> Component.translatable("fieldmed.hud.bleeding", new Object[]{"III"});
         default -> Component.translatable("fieldmed.hud." + bloodGrade(var0.getInt("blood")).name().toLowerCase(Locale.ROOT));
      };
   }

   static void bloodBar(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5) {
      int var6 = (var3 - 4) / 3;
      BodyPart.Grade[] var7 = new BodyPart.Grade[]{BodyPart.Grade.RED, BodyPart.Grade.YELLOW, BodyPart.Grade.GREEN};

      for (int var8 = 0; var8 < 3; var8++) {
         int var9 = var1 + var8 * (var6 + 2);
         int var10 = var6 * Math.clamp(var5 - var8 * 1000, 0, 1000) / 1000;
         var0.fill(var9, var2, var9 + var6, var2 + var4, -13352117);
         if (var10 > 0) {
            var0.fill(var9, var2, var9 + var10, var2 + var4, var7[var8].color);
         }
      }
   }

   static void drawRight(GuiGraphics var0, Font var1, Component var2, int var3, int var4, int var5) {
      var0.drawString(var1, var2, var3 - var1.width(var2), var4, var5, false);
   }
}
