package net.mehvahdjukaar.moonlight.core.client.config;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.Icon;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

public class DescriptionRow extends ConfigRow {
   private final Font font;
   @Nullable
   private final Icon image;
   private final List<FormattedCharSequence> lines;
   private final int contentHeight;

   public DescriptionRow(Font font, @Nullable Icon image, @Nullable Component description, int rowWidth) {
      this.font = font;
      this.image = image;
      int textWidth = rowWidth - 12 - 4 - (image == null ? 0 : 52);
      this.lines = description == null ? List.of() : font.split(description, textWidth);
      this.contentHeight = Math.max(image == null ? 0 : 48, this.lines.size() * 9);
   }

   @Override
   public int height(int itemHeight) {
      return this.contentHeight + 4;
   }

   public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
      int x = left + 12 + 2;
      if (this.image != null) {
         GuiHelper.renderCroppedIcon(graphics, this.image, x, top, 48);
         x += 52;
      }

      int y = top;

      for (FormattedCharSequence line : this.lines) {
         graphics.drawString(this.font, line, x, y, ConfigGuiColors.DESCRIPTION);
         y += 9;
      }
   }

   public List<? extends GuiEventListener> children() {
      return List.of();
   }

   public List<? extends NarratableEntry> narratables() {
      return List.of();
   }

   @Nullable
   @Override
   public Component getTooltip(int mouseX, int mouseY) {
      return null;
   }
}
