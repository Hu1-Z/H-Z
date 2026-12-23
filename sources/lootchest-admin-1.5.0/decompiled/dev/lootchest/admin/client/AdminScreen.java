package dev.lootchest.admin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

abstract class AdminScreen extends Screen {
   static final int GOLD = -1065113;
   static final int TEXT = -856345;
   static final int MUTED = -4739682;
   static final int ERROR = -24163;
   int x;
   int y;
   int panelWidth;
   int panelHeight;

   AdminScreen(Component var1) {
      super(var1);
   }

   void sizePanel(int var1, int var2) {
      this.panelWidth = Math.min(this.width - 16, var1);
      this.panelHeight = Math.min(this.height - 12, var2);
      this.x = (this.width - this.panelWidth) / 2;
      this.y = (this.height - this.panelHeight) / 2;
   }

   Button button(int var1, int var2, int var3, Component var4, OnPress var5) {
      return (Button)this.addRenderableWidget(Button.builder(var4, var5).bounds(var1, var2, var3, 20).build());
   }

   void tabs(boolean var1) {
      int var2 = (this.panelWidth - 30) / 2;
      Button var3 = this.button(this.x + 12, this.y + 25, var2, Component.literal("LootChest"), var0 -> LootClient.send("open_panel", new CompoundTag()));
      Button var4 = this.button(this.x + 18 + var2, this.y + 25, var2, LootClient.tr("sound.tab"), var0 -> LootClient.send("sound_open", new CompoundTag()));
      var3.active = var1;
      var4.active = !var1;
   }

   EditBox field(int var1, int var2, int var3, Component var4, String var5, int var6) {
      EditBox var7 = new EditBox(this.font, var1, var2, var3, 20, var4);
      var7.setMaxLength(var6);
      var7.setValue(var5);
      return (EditBox)this.addRenderableWidget(var7);
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, -1342177280);
      var1.fill(this.x - 1, this.y - 1, this.x + this.panelWidth + 1, this.y + this.panelHeight + 1, -10006733);
      var1.fill(this.x, this.y, this.x + this.panelWidth, this.y + this.panelHeight, -14607079);
      var1.fill(this.x, this.y, this.x + this.panelWidth, this.y + 2, -1065113);
      var1.drawString(this.font, this.title, this.x + 12, this.y + 11, -1065113);
      super.render(var1, var2, var3, var4);
   }
}
