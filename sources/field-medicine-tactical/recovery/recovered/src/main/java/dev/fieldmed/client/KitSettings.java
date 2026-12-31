package dev.fieldmed.client;

import dev.fieldmed.HealthNetwork;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

final class KitSettings extends Screen {
   private boolean survival;
   private String minutes;

   KitSettings(CompoundTag var1) {
      super(Component.literal("Полевой инвентарь"));
      this.survival = var1.getBoolean("survival");
      this.minutes = Integer.toString(var1.getInt("bagMinutes"));
   }

   private Component mode() {
      return Component.literal("Выживание   " + (this.survival ? "ВКЛ" : "ВЫКЛ"));
   }

   protected void init() {
      int var1 = this.width / 2 - 115;
      int var2 = this.height / 2;
      this.addRenderableWidget(Button.builder(this.mode(), var1x -> {
         this.survival = !this.survival;
         var1x.setMessage(this.mode());
      }).bounds(var1, var2 - 38, 230, 20).build());
      EditBox var3 = new EditBox(this.font, var1, var2 + 1, 230, 20, Component.literal("Время жизни мешков"));
      var3.setMaxLength(5);
      var3.setFilter(var0 -> var0.matches("[0-9]{0,5}"));
      var3.setValue(this.minutes);
      this.addRenderableWidget(var3);
      Button var4 = (Button)this.addRenderableWidget(Button.builder(Component.literal("Сохранить"), var1x -> {
         CompoundTag var2x = new CompoundTag();
         var2x.putString("op", "settings");
         var2x.putBoolean("survival", this.survival);
         var2x.putInt("minutes", Integer.parseInt(this.minutes));
         PacketDistributor.sendToServer(new HealthNetwork.KitAction(var2x), new CustomPacketPayload[0]);
         this.onClose();
      }).bounds(var1, var2 + 34, 230, 20).build());
      Consumer<String> var5 = var2x -> {
         this.minutes = var2x;
         int var3x = var2x.isEmpty() ? 0 : Integer.parseInt(var2x);
         var4.active = var3x >= 1 && var3x <= 10080;
      };
      var3.setResponder(var5);
      var5.accept(this.minutes);
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      var1.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 57, -1524109);
      var1.drawCenteredString(this.font, "Мешки · срок хранения, мин (1–10080)", this.width / 2, this.height / 2 - 13, -1644065);
   }
}
