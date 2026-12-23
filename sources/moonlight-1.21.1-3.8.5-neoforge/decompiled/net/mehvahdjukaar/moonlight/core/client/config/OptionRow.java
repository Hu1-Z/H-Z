package net.mehvahdjukaar.moonlight.core.client.config;

import java.util.List;
import java.util.Objects;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigControl;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigEditSession;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.MoonlightIcons;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.mehvahdjukaar.moonlight.api.client.gui.widget.IconButton;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigCategory;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class OptionRow extends ConfigRow {
   private final ConfigScreenAccess view;
   private final ConfigEditSession session;
   private final ConfigOption<?> value;
   @Nullable
   private final ConfigCategory owner;
   private final boolean isGate;
   private final boolean isDrawnAsToggle;
   @Nullable
   private final ConfigOption.BooleanOption feature;
   private final Component title;
   @Nullable
   private final Component description;
   private final ConfigControl<?> control;
   private final IconButton resetButton;
   private final boolean editable;
   private final List<AbstractWidget> children;
   private final ConfigScreenIcons.Anim iconAnim = new ConfigScreenIcons.Anim();
   private final GutterHints gutter = new GutterHints();
   private int toggleX0;
   private int toggleX1;
   private int rowY0;
   private int rowY1;

   public OptionRow(ConfigScreenAccess view, ConfigOption<?> value) {
      this(view, value, null);
   }

   public OptionRow(ConfigScreenAccess view, ConfigOption<?> value, @Nullable Component categoryPath) {
      this.view = view;
      this.session = view.session();
      this.value = value;
      this.owner = value.parent();
      this.isGate = this.owner != null && this.owner.gate() == value;
      this.title = (Component)(categoryPath == null ? value.title() : Component.empty().append(categoryPath).append(value.title()));
      this.description = value.description();
      this.editable = !(value instanceof ConfigOption.UnsupportedOption);
      this.isDrawnAsToggle = this.isGate || value instanceof ConfigOption.BooleanOption bv && bv.isFeature();
      this.feature = this.isDrawnAsToggle ? (ConfigOption.BooleanOption)value : null;
      this.control = this.isDrawnAsToggle
         ? ConfigControllers.featureToggle((ConfigOption.BooleanOption)value, this.session, this::onEdited)
         : ConfigControllers.create(value, this.session, this::onEdited);
      this.resetButton = new IconButton(0, 0, 20, 20, Component.empty(), MoonlightIcons.RESET, b -> this.resetToDefault()).offIcon(MoonlightIcons.RESET_OFF);
      this.resetButton.setTooltip(Tooltip.create(Component.translatable("gui.moonlight.config.reset")));
      this.children = List.of(this.control.widget(), this.resetButton);
      this.refreshReset();
   }

   private void onEdited() {
      this.refreshReset();
      this.view.onValueEdited();
   }

   private void refreshReset() {
      this.resetButton.active = this.editable && !Objects.equals(this.session.valueOrPendingValue(this.value), this.value.defaultValue());
   }

   private void resetToDefault() {
      if (this.editable) {
         Object def = this.value.defaultValue();
         this.session.put(this.value, def);
         this.control.set(def);
         this.onEdited();
      }
   }

   private boolean hasExpandArrow() {
      return (this.description != null || this.value.image() != null) && !this.view.hasDescriptionPanel();
   }

   public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
      Font font = this.view.font();
      int cy = top + (height - 20) / 2;
      Component blockedBy = this.feature == null ? null : this.view.featureBlockedBy(this.feature);
      boolean contextEnabled = blockedBy == null
         && (this.owner == null || (this.isGate ? this.view.areAncestorsEnabled(this.owner) : this.view.isCategoryEnabled(this.owner)));
      int resetX = left + width - this.resetButton.getWidth();
      this.resetButton.setX(resetX);
      this.resetButton.setY(cy);
      this.resetButton.active = this.editable && contextEnabled && !Objects.equals(this.session.valueOrPendingValue(this.value), this.value.defaultValue());
      this.resetButton.render(graphics, mouseX, mouseY, partialTick);
      AbstractWidget w = this.control.widget();
      w.active = this.editable && contextEnabled;
      int controlX = resetX - 4 - w.getWidth();
      w.setX(controlX);
      w.setY(top + (height - w.getHeight()) / 2);
      w.render(graphics, mouseX, mouseY, partialTick);
      int textLeft = left;
      if (this.hasExpandArrow()) {
         boolean expanded = this.session.isExpanded(this.value);
         ResourceLocation arrow = expanded ? MoonlightIcons.SECTION_EXPANDED : MoonlightIcons.SECTION_COLLAPSED;
         int arrowSize = 7;
         if (!contextEnabled) {
            graphics.setColor(0.5F, 0.5F, 0.5F, 1.0F);
         }

         graphics.blitSprite(arrow, left + 2, top + (height - arrowSize) / 2, arrowSize, arrowSize);
         if (!contextEnabled) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         }

         textLeft = left + 12;
      }

      if (!this.isDrawnAsToggle && ConfigScreenIcons.has(this.value.icon())) {
         this.iconAnim.update(hovering);
         ConfigScreenIcons.renderAnimated(graphics, this.value.icon(), textLeft, top + (height - 16) / 2, this.iconAnim.phase(), contextEnabled);
         textLeft += 20;
      }

      int textRight = controlX - 4;
      this.gutter.begin(top, height, !this.view.hasDescriptionPanel());
      if (blockedBy != null) {
         this.gutter.add(graphics, left, MoonlightIcons.WARNING, Component.translatable("gui.moonlight.config.disabled_by", new Object[]{blockedBy}));
      }

      this.gutter.addReload(graphics, left, this.value.reloadType());
      boolean modified = !Objects.equals(this.session.valueOrPendingValue(this.value), this.value.get());
      int titleColor = !contextEnabled ? ConfigGuiColors.DESCRIPTION : (modified ? ConfigGuiColors.MODIFIED : ConfigGuiColors.TEXT);
      GuiHelper.renderScrollingText(graphics, font, this.title, textLeft, textRight, top, height, titleColor);
      this.toggleX0 = left;
      this.toggleX1 = textRight;
      this.rowY0 = top;
      this.rowY1 = top + height;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      boolean overLabel = GuiHelper.isMouseOver(mouseX, mouseY, this.toggleX0, this.rowY0, this.toggleX1 - this.toggleX0, this.rowY1 - this.rowY0);
      if (this.hasExpandArrow() && button == 0 && overLabel) {
         GuiHelper.playClickSound();
         this.view.toggleExpanded(this.value);
         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, button);
      }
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

   @Nullable
   @Override
   public Component getGutterTooltip(int mouseX, int mouseY) {
      return this.gutter.tooltipAt(mouseX, mouseY);
   }

   @Override
   public DescriptionPanel.Content panelContent() {
      return new DescriptionPanel.Content(this.title, this.value.image(), this.description, this.gutter.hints());
   }
}
