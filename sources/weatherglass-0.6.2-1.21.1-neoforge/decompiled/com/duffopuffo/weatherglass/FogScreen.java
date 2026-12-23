package com.duffopuffo.weatherglass;

import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.GlassPreview;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class FogScreen extends Screen {
   private static final int GAP = 12;
   @Nullable
   private final Screen parent;
   @Nullable
   private GlassPreview condensation;
   @Nullable
   private GlassPreview breath;
   private int column;
   private int leftX;
   private int rightX;
   private int previewY;
   private int previewSize;

   public FogScreen(@Nullable Screen parent) {
      super(Component.translatable("weatherglass.fog.title"));
      this.parent = parent;
   }

   protected void init() {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      this.column = Math.min(200, (this.width - 36) / 2);
      this.leftX = this.width / 2 - 6 - this.column;
      this.rightX = this.width / 2 + 6;
      int bottom = this.height - 28;
      int switchY = bottom - 12 - 120;
      int slidersY = switchY + 24;
      this.previewY = 26;
      this.previewSize = Math.max(40, Math.min(Math.min(160, this.column), switchY - this.previewY - 22));
      if (this.condensation == null) {
         this.condensation = new GlassPreview(GlassPreview.Kind.CONDENSATION);
         this.breath = new GlassPreview(GlassPreview.Kind.BREATH);
      }

      ((CycleButton)this.addRenderableWidget(
            CycleButton.booleanBuilder(CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN), CommonComponents.OPTION_OFF)
               .withInitialValue(config.inside)
               .create(this.leftX, switchY, this.rightX + this.column - this.leftX, 20, Component.translatable("weatherglass.config.inside"), (button, on) -> {
                  change(c -> c.inside = on);
                  this.rebuildWidgets();
               })
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.config.inside.tooltip")));
      int first = this.children().size();
      ((Sliders.Thickness)this.addRenderableWidget(
            new Sliders.Thickness(
               this.leftX, slidersY, this.column, "weatherglass.fog.thickness", config.insideFrost, config.fogOpacity, (on, percent) -> change(c -> {
                  c.insideFrost = on;
                  c.fogOpacity = percent;
               })
            )
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.config.inside_frost.tooltip")));
      ((Sliders.Percent)this.addRenderableWidget(
            new Sliders.Percent(
               this.leftX, slidersY + 24, this.column, "weatherglass.fog.whiteness", config.fogWhite, percent -> change(c -> c.fogWhite = percent)
            )
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.fog.whiteness.tooltip")));
      ((CycleButton)this.addRenderableWidget(
            CycleButton.builder(style -> Component.translatable("weatherglass.fog.rim." + style))
               .withInitialValue(config.rimStyle)
               .withValues(new Integer[]{0, 1, 2})
               .create(
                  this.leftX,
                  slidersY + 48,
                  this.column,
                  20,
                  Component.translatable("weatherglass.fog.rim"),
                  (button, style) -> change(c -> c.rimStyle = style)
               )
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.fog.rim.tooltip")));
      ((CycleButton)this.addRenderableWidget(
            CycleButton.builder(v -> Component.translatable("weatherglass.config.fog_blur." + v))
               .withInitialValue(config.fogBlur)
               .withValues(new Integer[]{0, 1, 2, 3})
               .create(
                  this.leftX, slidersY + 72, this.column, 20, Component.translatable("weatherglass.config.fog_blur"), (button, value) -> config.fogBlur = value
               )
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.config.fog_blur.tooltip")));
      ((Sliders.Thickness)this.addRenderableWidget(
            new Sliders.Thickness(
               this.rightX, slidersY, this.column, "weatherglass.fog.thickness", config.breath, config.breathOpacity, (on, percent) -> change(c -> {
                  c.breath = on;
                  c.breathOpacity = percent;
               })
            )
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.config.breath.tooltip")));
      ((Sliders.Percent)this.addRenderableWidget(
            new Sliders.Percent(
               this.rightX, slidersY + 24, this.column, "weatherglass.fog.whiteness", config.breathWhite, percent -> change(c -> c.breathWhite = percent)
            )
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.fog.whiteness.tooltip")));
      ((CycleButton)this.addRenderableWidget(
            CycleButton.booleanBuilder(CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN), CommonComponents.OPTION_OFF)
               .withInitialValue(config.wipeFirstPerson)
               .create(
                  this.rightX,
                  slidersY + 48,
                  this.column,
                  20,
                  Component.translatable("weatherglass.fog.wipe_first"),
                  (button, on) -> config.wipeFirstPerson = on
               )
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.fog.wipe.tooltip")));
      ((CycleButton)this.addRenderableWidget(
            CycleButton.booleanBuilder(CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN), CommonComponents.OPTION_OFF)
               .withInitialValue(config.wipeThirdPerson)
               .create(
                  this.rightX,
                  slidersY + 72,
                  this.column,
                  20,
                  Component.translatable("weatherglass.fog.wipe_third"),
                  (button, on) -> config.wipeThirdPerson = on
               )
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.fog.wipe.tooltip")));
      if (!config.inside) {
         for (int i = first; i < this.children().size(); i++) {
            if (this.children().get(i) instanceof AbstractWidget widget) {
               widget.active = false;
            }
         }
      }

      this.addRenderableWidget(Button.builder(Component.translatable("weatherglass.config.reset"), button -> {
         change(c -> {
            WeatherGlassConfig d = WeatherGlassConfig.defaults();
            c.inside = d.inside;
            c.insideFrost = d.insideFrost;
            c.fogOpacity = d.fogOpacity;
            c.fogWhite = d.fogWhite;
            c.breath = d.breath;
            c.breathOpacity = d.breathOpacity;
            c.breathWhite = d.breathWhite;
            c.rimStyle = d.rimStyle;
            c.fogBlur = d.fogBlur;
            c.wipeFirstPerson = d.wipeFirstPerson;
            c.wipeThirdPerson = d.wipeThirdPerson;
         });
         this.rebuildWidgets();
      }).bounds(this.leftX, bottom, this.column, 20).build());
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(this.rightX, bottom, this.column, 20).build());
   }

   private static void change(Consumer<WeatherGlassConfig> set) {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      boolean inside = config.condensationOn();
      boolean side = config.inside;
      set.accept(config);
      FilmSprites.opacityChanged();
      if ((inside != config.condensationOn() || side != config.inside) && Minecraft.getInstance().level != null) {
         Minecraft.getInstance().levelRenderer.allChanged();
      }
   }

   public void tick() {
      super.tick();
      if (this.condensation != null && this.breath != null) {
         WeatherGlassConfig config = WeatherGlassConfig.get();
         this.condensation.tick(config);
         this.breath.tick(config);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float a) {
      super.render(graphics, mouseX, mouseY, a);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 9, -1);
      if (this.condensation != null && this.breath != null) {
         int size = this.previewSize;
         int conX = this.leftX + (this.column - size) / 2;
         int breX = this.rightX + (this.column - size) / 2;
         this.condensation.draw(graphics, conX, this.previewY, size);
         this.breath.draw(graphics, breX, this.previewY, size);
         int captionY = this.previewY + size + 6;
         graphics.drawCenteredString(this.font, Component.translatable("weatherglass.fog.condensation"), conX + size / 2, captionY, -2300161);
         graphics.drawCenteredString(this.font, Component.translatable("weatherglass.fog.breath"), breX + size / 2, captionY, -2300161);
      }
   }

   public void removed() {
      if (this.condensation != null) {
         this.condensation.close();
         this.breath.close();
         this.condensation = null;
         this.breath = null;
      }

      super.removed();
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}
