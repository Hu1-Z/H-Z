package top.cnpcplus.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;

public final class SubGuiQuestExploreCoverageHelp extends GuiQuestPanel {
   public SubGuiQuestExploreCoverageHelp() {
      this.imageWidth = 380;
      this.imageHeight = 300;
   }

   @Override
   public void init() {
      super.init();
      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + this.imageWidth - 86, this.guiTop + this.imageHeight - 28, 74, 20, "gui.done"));
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 0) {
         this.close();
      }
   }

   @Override
   protected void renderPanel(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderPanel(graphics, mouseX, mouseY, partialTick);
      graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.coverage.help.title", new Object[0]), this.guiLeft + 12, this.guiTop + 12, 2105376, false);
      graphics.drawString(
         this.font, I18n.get("cnpcplus.quest.explore.coverage.volume.title", new Object[0]), this.guiLeft + 18, this.guiTop + 36, 3158064, false
      );
      graphics.drawWordWrap(
         this.font, Component.translatable("cnpcplus.quest.explore.coverage.volume.help"), this.guiLeft + 18, this.guiTop + 50, this.imageWidth - 36, 5592405
      );
      graphics.drawString(
         this.font, I18n.get("cnpcplus.quest.explore.coverage.horizontal.title", new Object[0]), this.guiLeft + 18, this.guiTop + 126, 3158064, false
      );
      graphics.drawWordWrap(
         this.font,
         Component.translatable("cnpcplus.quest.explore.coverage.horizontal.help"),
         this.guiLeft + 18,
         this.guiTop + 140,
         this.imageWidth - 36,
         5592405
      );
      graphics.drawWordWrap(
         this.font, Component.translatable("cnpcplus.quest.explore.coverage.common.help"), this.guiLeft + 18, this.guiTop + 218, this.imageWidth - 36, 6842472
      );
   }
}
