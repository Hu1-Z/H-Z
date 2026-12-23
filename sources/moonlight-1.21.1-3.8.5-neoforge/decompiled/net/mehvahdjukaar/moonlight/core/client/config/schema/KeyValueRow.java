package net.mehvahdjukaar.moonlight.core.client.config.schema;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigControl;
import net.mehvahdjukaar.moonlight.api.client.gui.MoonlightIcons;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigControllers;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigRow;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigScreenAccess;
import net.mehvahdjukaar.moonlight.core.client.config.DescriptionPanel;
import net.mehvahdjukaar.moonlight.core.client.config.GutterHints;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

class KeyValueRow extends ConfigRow {
   private static final int VALUE_WIDTH = 128;
   private final ConfigControl<?> key;
   private final ConfigRow valueRow;
   private final BooleanSupplier isDuplicateKey;
   private final GutterHints gutter = new GutterHints();
   private final List<GuiEventListener> children = new ArrayList<>();
   private final List<NarratableEntry> narratableEntries = new ArrayList<>();

   KeyValueRow(ConfigScreenAccess view, ConfigOption<?> keyOption, ConfigRow valueRow, BooleanSupplier isDuplicateKey) {
      this.key = ConfigControllers.create(keyOption, view.session(), view::onValueEdited);
      this.valueRow = valueRow;
      this.isDuplicateKey = isDuplicateKey;
      this.children.add(this.key.widget());
      this.children.addAll(valueRow.children());
      this.narratableEntries.add(this.key.widget());
      this.narratableEntries.addAll(valueRow.narratables());
   }

   public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
      this.gutter.begin(top, height);
      if (this.isDuplicateKey.getAsBoolean()) {
         this.gutter.add(graphics, left, MoonlightIcons.WARNING, Component.translatable("gui.moonlight.config.map_duplicate_key"));
      }

      int valueX = left + width - 128;
      AbstractWidget keyWidget = this.key.widget();
      keyWidget.setX(left);
      keyWidget.setY(top + (height - keyWidget.getHeight()) / 2);
      keyWidget.setWidth(valueX - 4 - left);
      keyWidget.render(graphics, mouseX, mouseY, partialTick);
      this.valueRow.render(graphics, index, top, valueX, 128, height, mouseX, mouseY, hovering, partialTick);
   }

   public List<? extends GuiEventListener> children() {
      return this.children;
   }

   public List<? extends NarratableEntry> narratables() {
      return this.narratableEntries;
   }

   @Nullable
   @Override
   public Component getTooltip(int mouseX, int mouseY) {
      return this.valueRow.getTooltip(mouseX, mouseY);
   }

   @Nullable
   @Override
   public Component getGutterTooltip(int mouseX, int mouseY) {
      Component own = this.gutter.tooltipAt(mouseX, mouseY);
      return own != null ? own : this.valueRow.getGutterTooltip(mouseX, mouseY);
   }

   @Nullable
   @Override
   public DescriptionPanel.Content panelContent() {
      DescriptionPanel.Content inner = this.valueRow.panelContent();
      if (inner != null && !this.gutter.hints().isEmpty()) {
         List<GutterHints.Hint> hints = new ArrayList<>(this.gutter.hints());
         hints.addAll(inner.hints());
         return new DescriptionPanel.Content(inner.title(), inner.image(), inner.description(), hints);
      } else {
         return inner;
      }
   }
}
