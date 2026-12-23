package net.mehvahdjukaar.moonlight.core.client.config.schema;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.client.gui.MoonlightIcons;
import net.mehvahdjukaar.moonlight.api.client.gui.widget.IconButton;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigRow;
import net.mehvahdjukaar.moonlight.core.client.config.DescriptionPanel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

class ListEntryRow extends ConfigRow {
   private final ConfigRow inner;
   private final IconButton remove;
   private final List<GuiEventListener> children;
   private final List<NarratableEntry> narratables;

   ListEntryRow(ConfigRow inner, boolean canRemove, Runnable onRemove) {
      this.inner = inner;
      this.remove = new IconButton(0, 0, 20, 20, Component.empty(), MoonlightIcons.DELETE, b -> onRemove.run());
      this.remove.active = canRemove;
      this.remove.setTooltip(Tooltip.create(Component.translatable("gui.moonlight.config.list_remove")));
      this.children = List.of(inner, this.remove);
      List<NarratableEntry> narrated = new ArrayList<>(inner.narratables());
      narrated.add(this.remove);
      this.narratables = List.copyOf(narrated);
   }

   public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
      this.inner.render(graphics, index, top, left, width - 20 - 4, height, mouseX, mouseY, hovering, partialTick);
      this.remove.setX(left + width - 20);
      this.remove.setY(top + (height - 20) / 2);
      this.remove.render(graphics, mouseX, mouseY, partialTick);
   }

   public List<? extends GuiEventListener> children() {
      return this.children;
   }

   public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
      return Optional.of((GuiEventListener)(this.remove.isMouseOver(mouseX, mouseY) ? this.remove : this.inner));
   }

   public List<? extends NarratableEntry> narratables() {
      return this.narratables;
   }

   @Nullable
   @Override
   public Component getTooltip(int mouseX, int mouseY) {
      return this.inner.getTooltip(mouseX, mouseY);
   }

   @Nullable
   @Override
   public Component getGutterTooltip(int mouseX, int mouseY) {
      return this.inner.getGutterTooltip(mouseX, mouseY);
   }

   @Nullable
   @Override
   public DescriptionPanel.Content panelContent() {
      return this.inner.panelContent();
   }
}
