package net.mehvahdjukaar.moonlight.core.client.config;

import java.util.ArrayList;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigReloadType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class GutterHints {
   private static final int SIZE = 8;
   private static final int SPACING = 11;
   private final List<GutterHints.Hint> hints = new ArrayList<>(2);
   private int rowY0;
   private int rowY1;
   private boolean drawIcons = true;

   public void begin(int top, int height) {
      this.begin(top, height, true);
   }

   public void begin(int top, int height, boolean drawIcons) {
      this.hints.clear();
      this.rowY0 = top;
      this.rowY1 = top + height;
      this.drawIcons = drawIcons;
   }

   public void add(GuiGraphics graphics, int left, ResourceLocation icon, Component text) {
      int x = left - (this.hints.size() + 1) * 11;
      if (this.drawIcons) {
         graphics.blitSprite(icon, x, this.rowY0 + (this.rowY1 - this.rowY0 - 8) / 2, 8, 8);
      }

      this.hints.add(new GutterHints.Hint(x, icon, text));
   }

   public void addReload(GuiGraphics graphics, int left, ConfigReloadType type) {
      ResourceLocation icon = ConfigScreenLayout.reloadIcon(type);
      if (icon != null) {
         this.add(
            graphics,
            left,
            icon,
            Component.translatable(type == ConfigReloadType.GAME_RESTART ? "gui.moonlight.config.reload.game" : "gui.moonlight.config.reload.world")
         );
      }
   }

   public List<GutterHints.Hint> hints() {
      return this.hints;
   }

   @Nullable
   public Component tooltipAt(double mouseX, double mouseY) {
      if (!(mouseY < this.rowY0) && !(mouseY > this.rowY1)) {
         for (GutterHints.Hint hint : this.hints) {
            if (mouseX >= hint.x() && mouseX <= hint.x() + 8) {
               return hint.text();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public record Hint(int x, ResourceLocation icon, Component text) {
   }
}
