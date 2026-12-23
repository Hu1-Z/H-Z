package dev.fieldmed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fieldmed.BodyPart;
import dev.fieldmed.FieldMedicine;
import dev.fieldmed.Temperature;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

final class HealthScreen extends Screen {
   private static final int WIDTH = 376;
   private static final int HEIGHT = 270;
   private static final int CARD_WIDTH = 112;
   private static final int CARD_HEIGHT = 42;
   private static final ResourceLocation SKELETON = FieldMedicine.id("textures/gui/skeleton_regions.png");
   private static final HealthScreen.Row[] ROWS = new HealthScreen.Row[]{
      new HealthScreen.Row(BodyPart.HEAD, 13, 61, 181, 73),
      new HealthScreen.Row(BodyPart.CHEST, 251, 61, 199, 101),
      new HealthScreen.Row(BodyPart.LEFT_ARM, 13, 113, 156, 122),
      new HealthScreen.Row(BodyPart.RIGHT_ARM, 251, 113, 222, 122),
      new HealthScreen.Row(BodyPart.LEFT_LEG, 13, 165, 173, 166),
      new HealthScreen.Row(BodyPart.RIGHT_LEG, 251, 165, 203, 166)
   };
   private static final HealthScreen.Row[] EXTRAS = new HealthScreen.Row[]{
      new HealthScreen.Row(BodyPart.LEFT_TOE, 13, 217, 70, 216),
      new HealthScreen.Row(BodyPart.GROIN, 132, 217, 188, 216),
      new HealthScreen.Row(BodyPart.RIGHT_TOE, 251, 217, 307, 216)
   };

   private boolean expanded() {
      return FieldMedicineClient.condition().getBoolean("expanded");
   }

   private int panelHeight() {
      return 289 + (this.expanded() ? 48 : 0);
   }

   HealthScreen() {
      super(Component.translatable("fieldmed.screen.title"));
   }

   private int tabs() {
      return KitClient.enabled() ? 23 : 0;
   }

   private float scale() {
      return this.tabs() > 0
         ? KitScreen.screenScale(this.width, this.height)
         : Math.min(1.0F, Math.min((this.width - 8.0F) / 376.0F, (this.height - 8.0F) / this.panelHeight()));
   }

   private int x0() {
      return Math.round((this.width - 376.0F * this.scale()) / 2.0F);
   }

   private int y0() {
      return this.tabs() > 0
         ? KitScreen.screenTop(this.height, this.scale()) + Math.round(this.tabs() * this.scale())
         : Math.round((this.height - this.panelHeight() * this.scale()) / 2.0F);
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, -1962471916);
      PoseStack var5 = var1.pose();
      var5.pushPose();
      var5.translate(this.x0(), this.y0(), 0.0F);
      var5.scale(this.scale(), this.scale(), 1.0F);
      int var6 = (int)Math.floor((var2 - this.x0()) / this.scale());
      int var7 = (int)Math.floor((var3 - this.y0()) / this.scale());
      if (this.tabs() > 0) {
         KitClient.tabs(var1, -8, -23, false, var6, var7);
      }

      this.drawInterface(var1, FieldMedicineClient.condition(), var6, var7);
      var5.popPose();
   }

   private void drawInterface(GuiGraphics var1, CompoundTag var2, int var3, int var4) {
      int var5 = var2.getInt("blood");
      BodyPart.Grade var6 = HealthHud.bloodGrade(var5);
      var1.fill(0, 0, 376, this.panelHeight(), -99410652);
      var1.renderOutline(0, 0, 376, this.panelHeight(), -13285810);
      var1.fill(0, 0, 376, 2, var6.color);
      var1.drawString(this.font, this.getTitle(), 13, 12, -1576719, false);
      HealthHud.drawRight(var1, this.font, HealthHud.bloodStatus(var2), 363, 12, var6.color);
      var1.fill(13, 29, 363, 30, -13285810);
      var1.drawString(this.font, Component.translatable("fieldmed.hud.blood"), 13, 37, -6508618, false);
      HealthHud.bloodBar(var1, 78, 38, 218, 6, var5);
      HealthHud.drawRight(var1, this.font, Component.literal(var5 + " / 3000"), 363, 37, -1576719);
      int var7 = var2.getInt("degrees");
      Temperature.Stage var8 = Temperature.stage(var7);
      boolean var9 = var2.getBoolean("thermal");
      VitalGauges.thermometer(var1, 12, 49, 17, var8, var9);
      String var10 = String.format(Locale.ROOT, "%.2f °C", var7 / 100.0);
      MutableComponent var11 = var9 ? Component.translatable("fieldmed.temp." + var8.name(), new Object[]{var10}) : Component.translatable("fieldmed.temp.off");
      var1.drawString(this.font, var11, 29, 54, var9 ? var8.color : -6508618, false);
      if (var9) {
         String var12 = String.format(Locale.ROOT, "%+.2f", var2.getInt("netRate") / 100.0);
         HealthHud.drawRight(var1, this.font, Component.translatable("fieldmed.climate." + var2.getString("climate"), new Object[]{var12}), 363, 54, -6508618);
      }

      var1.pose().pushPose();
      var1.pose().translate(0.0F, 19.0F, 0.0F);
      var4 -= 19;
      var1.fill(130, 53, 246, 212, -15721952);

      for (short var23 = 134; var23 < 246; var23 += 9) {
         var1.fill(var23, 55, var23 + 1, 210, -15194836);
      }

      for (byte var24 = 57; var24 < 211; var24 += 9) {
         var1.fill(132, var24, 244, var24 + 1, -15194836);
      }

      BodyPart[] var15 = BodyPart.ALL;
      int var14 = BodyPart.ALL.length;

      for (int var13 = 0; var13 < var14; var13++) {
         BodyPart var25 = var15[var13];
         if (!var25.extra() || this.expanded()) {
            int var16 = BodyPart.Grade.byId(var2.getByte(var25.name() + "_grade")).color;
            var1.setColor((var16 >> 16 & 0xFF) / 255.0F, (var16 >> 8 & 0xFF) / 255.0F, (var16 & 0xFF) / 255.0F, 1.0F);
            var1.blit(SKELETON, 134, 54, 108, 157, 0.0F, var25.ordinal() * 314, 216, 314, 216, 314 * BodyPart.ALL.length);
         }
      }

      var1.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      HealthScreen.Row[] var35 = ROWS;
      var14 = ROWS.length;

      for (int var29 = 0; var29 < var14; var29++) {
         HealthScreen.Row var26 = var35[var29];
         this.drawLimb(var1, var2, var26, var3, var4);
      }

      if (this.expanded()) {
         HealthScreen.Row[] var36 = EXTRAS;
         var14 = EXTRAS.length;

         for (int var30 = 0; var30 < var14; var30++) {
            HealthScreen.Row var27 = var36[var30];
            this.drawLimb(var1, var2, var27, var3, var4);
         }
      }

      int var28 = this.expanded() ? 48 : 0;
      var1.fill(13, 216 + var28, 363, 217 + var28, -13285810);
      BodyPart var31 = BodyPart.byId(var2.getInt("target"));
      MutableComponent var34 = var31 == null
         ? Component.translatable("fieldmed.screen.auto")
         : Component.translatable("fieldmed.screen.selected", new Object[]{var31.label()});
      var1.drawString(this.font, var34, 13, 224 + var28, -1576719, false);
      MutableComponent var37 = Component.translatable("fieldmed.screen.reset");
      if (var31 != null) {
         int var38 = 362 - this.font.width(var37) - 8;
         var1.fill(var38, 220 + var28, 363, 235 + var28, var3 >= var38 && var4 >= 220 + var28 && var4 < 235 + var28 ? -13086374 : -14272192);
         HealthHud.drawRight(var1, this.font, var37, 359, 224 + var28, -1576719);
      }

      var1.drawString(this.font, Component.translatable("fieldmed.screen.use"), 13, 238 + var28, -6508618, false);
      var1.fill(13, 250 + var28, 145, 265 + var28, var3 >= 13 && var3 < 145 && var4 >= 250 + var28 && var4 < 265 + var28 ? -13086374 : -14272192);
      var1.drawCenteredString(
         this.font, Component.translatable(this.expanded() ? "fieldmed.screen.disable" : "fieldmed.screen.realistic"), 79, 254 + var28, -1576719
      );
      if (this.expanded()) {
         int var39 = 236 + var28;
         boolean var17 = var3 >= 350 && var3 < 363 && var4 >= var39 && var4 < var39 + 12;
         var1.fill(350, var39, 363, var39 + 12, var17 ? -11045501 : -14272192);
         int var18 = -4854785;
         var1.fill(356, var39 + 2, 357, var39 + 11, var18);
         var1.fill(352, var39 + 6, 361, var39 + 7, var18);

         for (int var19 = -2; var19 <= 2; var19++) {
            var1.fill(356 + var19, var39 + 6 + var19, 357 + var19, var39 + 7 + var19, var18);
            var1.fill(356 + var19, var39 + 6 - var19, 357 + var19, var39 + 7 - var19, var18);
         }

         boolean var41 = var2.getBoolean("thermalAdmin");
         int var20 = var41 ? 219 : 248;
         boolean var21 = var3 >= 151 && var3 < var20 && var4 >= 250 + var28 && var4 < 265 + var28;
         var1.fill(151, 250 + var28, var20, 265 + var28, var21 ? -13086374 : -14272192);
         VitalGauges.thermometer(var1, 155, 250 + var28, 15, var8, var9);
         var1.drawCenteredString(
            this.font,
            Component.translatable(var9 ? "fieldmed.temp.on" : "fieldmed.temp.disabled"),
            (170 + var20) / 2,
            254 + var28,
            var9 ? var8.color : -6508618
         );
         if (var41) {
            var1.fill(222, 250 + var28, 248, 265 + var28, var3 >= 222 && var3 < 248 && var4 >= 250 + var28 && var4 < 265 + var28 ? -13086374 : -14272192);
            var1.drawCenteredString(this.font, "•••", 235, 253 + var28, -1576719);
         }

         var1.fill(254, 250 + var28, 363, 265 + var28, var3 >= 254 && var3 < 363 && var4 >= 250 + var28 && var4 < 265 + var28 ? -13086374 : -14272192);
         var1.drawCenteredString(this.font, Component.translatable("fieldmed.heal.button"), 308, 254 + var28, -1576719);
      }

      var1.pose().popPose();
      if (this.expanded() && var4 >= 250 + var28 && var4 < 265 + var28 && var3 >= 151 && var3 < 248) {
         boolean var40 = var3 >= 222 && var2.getBoolean("thermalAdmin");
         var1.renderTooltip(this.font, Component.translatable(var40 ? "fieldmed.temp.settings" : "fieldmed.temp.toggle"), Math.min(var3, 195), var4 + 16);
      }
   }

   private void drawLimb(GuiGraphics var1, CompoundTag var2, HealthScreen.Row var3, int var4, int var5) {
      BodyPart var6 = var3.part();
      BodyPart.Grade var7 = BodyPart.Grade.byId(var2.getByte(var6.name() + "_grade"));
      float var8 = var2.getFloat(var6.name());
      boolean var9 = var2.getInt("target") == var6.ordinal();
      boolean var10 = var3.contains(var4, var5);
      int var11 = var3.x();
      int var12 = var3.y();
      int var13 = var11 < 188 ? var11 + 112 : var11;
      int var14 = var11 < 188 ? var13 + 8 : var13 - 8;
      int var15 = !var9 && !var10 ? -13285810 : var7.color;
      if (!var6.extra()) {
         horizontal(var1, var13, var14, var12 + 16, var15);
         var1.fill(var14, Math.min(var12 + 16, var3.pinY()), var14 + 1, Math.max(var12 + 16, var3.pinY()) + 1, var15);
         horizontal(var1, var14, var3.pinX(), var3.pinY(), var15);
         var1.fill(var3.pinX() - 1, var3.pinY() - 1, var3.pinX() + 2, var3.pinY() + 2, var7.color);
      }

      var1.fill(var11, var12, var11 + 112, var12 + 42, var10 ? -14272191 : -14800077);
      var1.renderOutline(var11, var12, 112, 42, var15);
      int var16 = Math.round(100.0F * var8 / var6.max);
      var1.fill(var11 + 6, var12 + 5, var11 + 112 - 6, var12 + 9, -12891823);
      if (var16 > 0) {
         var1.fill(var11 + 6, var12 + 5, var11 + 6 + var16, var12 + 9, var7.color);
      }

      var1.drawString(this.font, var6.label(), var11 + 6, var12 + 13, -1576719, false);
      var1.drawString(this.font, Component.literal(Math.round(var8) + "/" + var6.max + " HP"), var11 + 6, var12 + 25, var7.color, false);
      if (var10 && var7 != BodyPart.Grade.GREEN) {
         var1.drawString(this.font, this.font.plainSubstrByWidth(medicineHint(var6, var7).getString(), 100), var11 + 6, var12 + 33, -6508618, false);
      }
   }

   private static Component medicineHint(BodyPart var0, BodyPart.Grade var1) {
      if (var1 == BodyPart.Grade.GREY) {
         return Component.literal("CMS / Surv12");
      } else {
         return var1 == BodyPart.Grade.RED
            ? Component.literal("CMS / Surv12 / AI-2 / CAR")
            : Component.translatable(var0 != BodyPart.HEAD && var0 != BodyPart.CHEST ? "fieldmed.screen.balm" : "fieldmed.screen.pills");
      }
   }

   private static void horizontal(GuiGraphics var0, int var1, int var2, int var3, int var4) {
      var0.fill(Math.min(var1, var2), var3, Math.max(var1, var2) + 1, var3 + 1, var4);
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (this.tabs() > 0 && this.minecraft.options.keyInventory.matches(var1, var2)) {
         KitClient.send("open");
         return true;
      } else if (this.tabs() > 0 && FieldMedicineClient.OPEN.matches(var1, var2)) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(var1, var2, var3);
      }
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 != 0) {
         return super.mouseClicked(var1, var3, var5);
      }

      int var6 = (int)Math.floor((var1 - this.x0()) / this.scale());
      int var7 = (int)Math.floor((var3 - this.y0()) / this.scale());
      int var8 = this.expanded() ? 48 : 0;
      if (this.tabs() > 0 && var7 >= -23 && var7 < -2 && var6 >= -8 && var6 < 95) {
         KitClient.send("open");
         return true;
      }

      var7 -= 19;
      if (this.expanded() && var6 >= 350 && var6 < 363 && var7 >= 236 + var8 && var7 < 248 + var8) {
         FieldMedicineClient.select(-5);
         this.onClose();
         return true;
      }

      if (this.expanded() && var6 >= 151 && var6 < 248 && var7 >= 250 + var8 && var7 < 265 + var8) {
         if (var6 >= 222 && FieldMedicineClient.condition().getBoolean("thermalAdmin")) {
            this.minecraft.setScreen(new ThermalScreen(this));
         } else {
            FieldMedicineClient.select(-4);
         }

         return true;
      } else {
         if (this.expanded() && var6 >= 254 && var6 < 363 && var7 >= 250 + var8 && var7 < 265 + var8) {
            FieldMedicineClient.select(-3);
            return true;
         }

         if (var6 >= 13 && var6 < 145 && var7 >= 250 + var8 && var7 < 265 + var8) {
            if (this.expanded()) {
               FieldMedicineClient.select(-2);
            } else if (this.minecraft != null) {
               this.minecraft.setScreen(new RealisticAccessScreen(this));
            }

            return true;
         } else {
            if (this.expanded()) {
               HealthScreen.Row[] var12 = EXTRAS;
               int var11 = EXTRAS.length;

               for (int var10 = 0; var10 < var11; var10++) {
                  HealthScreen.Row var9 = var12[var10];
                  if (var9.contains(var6, var7)) {
                     FieldMedicineClient.select(var9.part().ordinal());
                     return true;
                  }
               }
            }

            if (var6 >= 255 && var6 <= 363 && var7 >= 220 + var8 && var7 < 235 + var8) {
               FieldMedicineClient.select(-1);
               return true;
            }

            HealthScreen.Row[] var17 = ROWS;
            int var16 = ROWS.length;

            for (int var15 = 0; var15 < var16; var15++) {
               HealthScreen.Row var14 = var17[var15];
               if (var14.contains(var6, var7)) {
                  FieldMedicineClient.select(var14.part().ordinal());
                  return true;
               }
            }

            return super.mouseClicked(var1, var3, var5);
         }
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private record Row(BodyPart part, int x, int y, int pinX, int pinY) {
      boolean contains(int var1, int var2) {
         return var1 >= this.x && var1 < this.x + 112 && var2 >= this.y && var2 < this.y + 42;
      }
   }
}
