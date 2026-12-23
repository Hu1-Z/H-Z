package net.mehvahdjukaar.moonlight.core.client.config.schema;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigControl;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigControllers;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigRow;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigScreenAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class WideOptionRow extends ConfigRow {
   private final ConfigControl<?> control;
   private final List<AbstractWidget> children;

   public WideOptionRow(ConfigScreenAccess view, ConfigOption<?> option, int width) {
      this.control = ConfigControllers.create(option, view.session(), view::onValueEdited, width);
      this.children = List.of(this.control.widget());
   }

   public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
      AbstractWidget w = this.control.widget();
      w.setX(left);
      w.setY(top + (height - w.getHeight()) / 2);
      w.render(graphics, mouseX, mouseY, partialTick);
   }

   public List<? extends GuiEventListener> children() {
      return this.children;
   }

   public List<? extends NarratableEntry> narratables() {
      return this.children;
   }

   @Nullable
   @Override
   public Component getTooltip(int mouseX, int mouseY) {
      return null;
   }
}
