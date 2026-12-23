package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import com.raiiiden.fracturepoint.plate.PlateData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class PlateRemovalScreen extends Screen {
   public PlateRemovalScreen() {
      super(Component.translatable("gui.fracturepoint.plates"));
   }

   protected void init() {
      int x = this.width / 2 - 75;
      int y = this.height / 2;
      ItemStack chest = this.minecraft.player.getItemBySlot(EquipmentSlot.CHEST);
      this.addSide(chest, PlateCarrier.Side.FRONT, "gui.fracturepoint.plates.front", x, y - 20);
      this.addSide(chest, PlateCarrier.Side.BACK, "gui.fracturepoint.plates.back", x, y + 10);
   }

   private void addSide(ItemStack chest, PlateCarrier.Side side, String key, int x, int y) {
      PlateData plate = PlateCarrier.get(chest, side);
      Button button = Button.builder(Component.translatable(key), ignored -> {
         FPNetwork.sendToServer(new FPNetwork.RemovePlate(side));
         this.onClose();
      }).bounds(x, y, 150, 20).build();
      button.active = plate != null;
      this.addRenderableWidget(button);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 40, 16777215);
   }

   public boolean isPauseScreen() {
      return false;
   }
}
