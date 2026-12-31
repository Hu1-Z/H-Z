package dev.fieldmed.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

final class RealisticAccessScreen extends Screen {
   private final Screen parent;
   private EditBox code;
   private Button submit;
   private boolean wrong;

   RealisticAccessScreen(Screen var1) {
      super(Component.translatable("fieldmed.screen.realistic"));
      this.parent = var1;
   }

   protected void init() {
      int var1 = this.width / 2;
      int var2 = this.height / 2;
      this.code = new EditBox(this.font, var1 - 75, var2 - 10, 150, 20, Component.translatable("fieldmed.screen.password"));
      this.code.setMaxLength(4);
      this.code.setFormatter((var0, var1x) -> FormattedCharSequence.forward("*".repeat(var0.length()), Style.EMPTY));
      this.code.setFilter(var0 -> var0.chars().allMatch(var0x -> var0x >= 48 && var0x <= 57));
      this.code.setResponder(var1x -> {
         this.wrong = false;
         this.submit.active = var1x.length() == 4;
      });
      this.addRenderableWidget(this.code);
      this.submit = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("fieldmed.screen.enable"), var1x -> this.send()).bounds(var1 - 75, var2 + 20, 150, 20).build()
      );
      this.submit.active = false;
      this.setInitialFocus(this.code);
   }

   private void send() {
      if (this.submit.active) {
         FieldMedicineClient.unlock(Integer.parseInt(this.code.getValue()));
      }
   }

   void reject() {
      this.wrong = true;
   }

   public void tick() {
      if (FieldMedicineClient.condition().getBoolean("expanded")) {
         this.onClose();
      }
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (var1 != 257 && var1 != 335) {
         return super.keyPressed(var1, var2, var3);
      } else {
         this.send();
         return true;
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, -686811104);
      var1.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 42, -1576719);
      var1.drawCenteredString(
         this.font,
         Component.translatable(this.wrong ? "fieldmed.screen.wrong" : "fieldmed.screen.password"),
         this.width / 2,
         this.height / 2 - 24,
         this.wrong ? -30336 : -6508618
      );
      super.render(var1, var2, var3, var4);
   }

   public void onClose() {
      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}
