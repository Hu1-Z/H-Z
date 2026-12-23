package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.item.PatchItem;
import com.raiiiden.fracturepoint.network.FPNetwork;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;

public class PatchEditorScreen extends Screen {
   private static final int CELL = 9;
   private static final int GRID = 144;
   private final InteractionHand hand;
   private final byte[] pixels;
   private int selected = 1;
   private int gridX;
   private int gridY;

   private PatchEditorScreen(InteractionHand hand, byte[] pixels) {
      super(Component.translatable("gui.fracturepoint.patch_editor"));
      this.hand = hand;
      this.pixels = (byte[])pixels.clone();
   }

   public static void open(InteractionHand hand, byte[] pixels) {
      Minecraft.getInstance().setScreen(new PatchEditorScreen(hand, pixels));
   }

   protected void init() {
      this.gridX = this.width / 2 - 72 - 30;
      this.gridY = this.height / 2 - 72;
      int buttonX = this.gridX + 144 + 50;
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.fracturepoint.patch_editor.save"), ignored -> this.save())
            .bounds(buttonX, this.gridY + 144 - 44, 70, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.fracturepoint.patch_editor.clear"), ignored -> Arrays.fill(this.pixels, (byte)0))
            .bounds(buttonX, this.gridY + 144 - 20, 70, 20)
            .build()
      );
   }

   private void save() {
      FPNetwork.sendToServer(new FPNetwork.PaintPatch(this.hand, this.pixels));
      this.onClose();
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, this.gridY - 16, 16777215);
      graphics.fill(this.gridX - 1, this.gridY - 1, this.gridX + 144 + 1, this.gridY + 144 + 1, -16777216);

      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            int color = PatchItem.paletteColor(this.pixels[y * 16 + x]);
            if (color == 0) {
               color = (x + y & 1) == 0 ? -12961222 : -14013910;
            }

            graphics.fill(this.gridX + x * 9, this.gridY + y * 9, this.gridX + (x + 1) * 9, this.gridY + (y + 1) * 9, color);
         }
      }

      int paletteX = this.gridX + 144 + 10;

      for (int i = 0; i <= DyeColor.values().length; i++) {
         int x = paletteX + i % 2 * 14;
         int y = this.gridY + i / 2 * 14;
         int color = i == 0 ? -8355712 : PatchItem.paletteColor(i);
         if (i == this.selected) {
            graphics.fill(x - 2, y - 2, x + 14, y + 14, -1);
         }

         graphics.fill(x, y, x + 12, y + 12, color);
         if (i == 0) {
            graphics.drawString(this.font, "x", x + 3, y + 2, -1, false);
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      int paletteX = this.gridX + 144 + 10;

      for (int i = 0; i <= DyeColor.values().length; i++) {
         int x = paletteX + i % 2 * 14;
         int y = this.gridY + i / 2 * 14;
         if (mouseX >= x && mouseX < x + 12 && mouseY >= y && mouseY < y + 12) {
            this.selected = i;
            return true;
         }
      }

      return this.paint(mouseX, mouseY, button) ? true : super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      return this.paint(mouseX, mouseY, button) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
   }

   private boolean paint(double mouseX, double mouseY, int button) {
      int x = (int)Math.floor((mouseX - this.gridX) / 9.0);
      int y = (int)Math.floor((mouseY - this.gridY) / 9.0);
      if (x >= 0 && y >= 0 && x < 16 && y < 16) {
         this.pixels[y * 16 + x] = (byte)(button == 1 ? 0 : this.selected);
         return true;
      } else {
         return false;
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}
