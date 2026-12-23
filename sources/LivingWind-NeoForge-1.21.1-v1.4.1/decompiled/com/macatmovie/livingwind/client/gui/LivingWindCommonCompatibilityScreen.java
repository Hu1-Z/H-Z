package com.macatmovie.livingwind.client.gui;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class LivingWindCommonCompatibilityScreen extends Screen {
   private final Screen parent;
   private final List<String> sectionKeys;
   private final BiConsumer<String, Screen> openSection;
   private int scroll;

   public LivingWindCommonCompatibilityScreen(Screen parent, List<String> sectionKeys, BiConsumer<String, Screen> openSection) {
      super(Component.translatable("livingwind.config.section.compatibility"));
      this.parent = parent;
      this.sectionKeys = List.copyOf(sectionKeys);
      this.openSection = openSection;
   }

   protected void init() {
      this.clearWidgets();
      int top = 46;
      int visible = Math.max(1, (this.height - 100) / 26);
      this.scroll = Math.max(0, Math.min(this.scroll, Math.max(0, this.sectionKeys.size() - visible)));
      int end = Math.min(this.sectionKeys.size(), this.scroll + visible);

      for (int i = this.scroll; i < end; i++) {
         String key = this.sectionKeys.get(i);
         int y = top + (i - this.scroll) * 26;
         this.addRenderableWidget(
            Button.builder(Component.translatable("livingwind.config.configure"), b -> this.openSection.accept(key, this))
               .bounds(this.width / 2 + 15, y, 125, 20)
               .build()
         );
      }

      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(this.width / 2 - 75, this.height - 28, 150, 20).build());
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
      if (deltaY != 0.0) {
         this.scroll = this.scroll - (int)Math.signum(deltaY);
         this.init();
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
      }
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.render(g, mouseX, mouseY, partialTick);
      g.drawCenteredString(this.font, this.title, this.width / 2, 17, 16777215);
      int visible = Math.max(1, (this.height - 100) / 26);
      int end = Math.min(this.sectionKeys.size(), this.scroll + visible);

      for (int i = this.scroll; i < end; i++) {
         Component name = Component.translatable("livingwind.config.section." + this.sectionKeys.get(i));
         g.drawString(this.font, name, this.width / 2 - 150, 52 + (i - this.scroll) * 26, 16777215);
      }
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}
