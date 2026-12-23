package com.duffopuffo.weatherglass;

import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.GlassPreview;
import com.duffopuffo.weatherglass.client.WindSource;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.Builder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class WeatherGlassConfigScreen extends Screen {
   private static final int GAP = 12;
   @Nullable
   private final Screen parent;
   private final int[] old;
   private final boolean[] oldFlags;
   private final int oldBlur;
   private final int oldFogOpacity;
   private final int oldBreathOpacity;
   private final int oldFogWhite;
   private final int oldBreathWhite;
   private final int oldRimStyle;
   private final boolean oldWipeFirst;
   private final boolean oldWipeThird;
   @Nullable
   private GlassPreview rainPreview;
   @Nullable
   private GlassPreview snowPreview;
   @Nullable
   private GlassPreview dustPreview;
   private int previewSize;
   private int previewY;
   private int leftX;
   private int middleX;
   private int rightX;
   private int column;

   public WeatherGlassConfigScreen(@Nullable Screen parent) {
      super(Component.translatable("weatherglass.config.title"));
      this.parent = parent;
      WeatherGlassConfig config = WeatherGlassConfig.get();
      this.old = new int[]{config.rainAmount, config.rainStyle, config.rainPixels, config.snowAmount, config.snowPixels, config.dustAmount, config.dustPixels};
      this.oldFlags = new boolean[]{config.insideFrost, config.breath, config.wind, config.inside};
      this.oldBlur = config.fogBlur;
      this.oldFogOpacity = config.fogOpacity;
      this.oldBreathOpacity = config.breathOpacity;
      this.oldFogWhite = config.fogWhite;
      this.oldBreathWhite = config.breathWhite;
      this.oldRimStyle = config.rimStyle;
      this.oldWipeFirst = config.wipeFirstPerson;
      this.oldWipeThird = config.wipeThirdPerson;
   }

   protected void init() {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      this.column = Math.min(170, (this.width - 48) / 3);
      this.middleX = this.width / 2 - this.column / 2;
      this.leftX = this.middleX - 12 - this.column;
      this.rightX = this.middleX + this.column + 12;
      int bottom = this.height - 28;
      boolean wind = !WindSource.found().isEmpty();
      int rows = wind ? 5 : 4;
      int buttonsY = bottom - 8 - rows * 24;
      this.previewY = 24;
      this.previewSize = Math.max(40, Math.min(Math.min(128, this.column), buttonsY - this.previewY - 18));
      if (this.rainPreview == null) {
         this.rainPreview = new GlassPreview(GlassPreview.Kind.RAIN);
         this.snowPreview = new GlassPreview(GlassPreview.Kind.SNOW);
         this.dustPreview = new GlassPreview(GlassPreview.Kind.DUST);
      }

      int y = buttonsY;
      this.addRenderableWidget(this.amount("weatherglass.config.rain", config.rainAmount, this.leftX, y, value -> apply(c -> c.rainAmount = value)));
      this.addRenderableWidget(this.amount("weatherglass.config.snow", config.snowAmount, this.middleX, y, value -> apply(c -> c.snowAmount = value)));
      this.addRenderableWidget(this.amount("weatherglass.config.dust", config.dustAmount, this.rightX, y, value -> apply(c -> c.dustAmount = value)));
      this.addRenderableWidget(this.pixels("weatherglass.config.rain_pixels", config.rainPixels, this.leftX, y + 24, value -> apply(c -> c.rainPixels = value)));
      this.addRenderableWidget(
         this.pixels("weatherglass.config.snow_pixels", config.snowPixels, this.middleX, y + 24, value -> apply(c -> c.snowPixels = value))
      );
      this.addRenderableWidget(
         this.pixels("weatherglass.config.dust_pixels", config.dustPixels, this.rightX, y + 24, value -> apply(c -> c.dustPixels = value))
      );
      ((CycleButton)this.addRenderableWidget(
            CycleButton.builder(value -> Component.translatable("weatherglass.config.style." + value))
               .withInitialValue(config.rainStyle)
               .withValues(new Integer[]{0, 1})
               .create(this.leftX, y + 48, this.column, 20, Component.translatable("weatherglass.config.style"), (button, value) -> config.rainStyle = value)
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.config.style.tooltip")));
      this.addRenderableWidget(
         Button.builder(Component.translatable("weatherglass.config.fog_page"), button -> this.minecraft.setScreen(new FogScreen(this)))
            .tooltip(Tooltip.create(Component.translatable("weatherglass.config.fog_page.tooltip")))
            .bounds(this.middleX, y + 48, this.column, 20)
            .build()
      );
      int wide = 3 * this.column + 24;
      int row = y + 72;
      if (wind) {
         String mods = String.join(" & ", WindSource.found());
         ((CycleButton)this.addRenderableWidget(
               onOff(config.wind)
                  .create(
                     this.leftX,
                     row,
                     wide,
                     20,
                     Component.translatable("weatherglass.config.wind", new Object[]{mods}).append(Component.literal(" BETA").withStyle(ChatFormatting.RED)),
                     (button, value) -> config.wind = value
                  )
            ))
            .setTooltip(Tooltip.create(Component.translatable("weatherglass.config.wind.tooltip", new Object[]{mods})));
         row += 24;
      }

      this.addRenderableWidget(
         Button.builder(Component.translatable("weatherglass.config.glass"), button -> this.minecraft.setScreen(new GlassBlocksScreen(this)))
            .tooltip(Tooltip.create(Component.translatable("weatherglass.config.glass.tooltip")))
            .bounds(this.leftX, row, wide, 20)
            .build()
      );
      int half = Math.min(150, this.column);
      Button reset = Button.builder(Component.translatable("weatherglass.config.reset"), button -> {
         apply(WeatherGlassConfig::resetToDefaults);
         this.rebuildWidgets();
      }).tooltip(Tooltip.create(Component.translatable("weatherglass.config.reset.tooltip"))).build();
      reset.setRectangle(this.column, 20, this.leftX, bottom);
      this.addRenderableWidget(reset);
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
         config.clampAll();
         config.save();
         this.onClose();
      }).bounds(this.middleX, bottom, this.column, 20).build());
      this.addRenderableWidget(this.cancel(config).bounds(this.rightX, bottom, this.column, 20).build());
   }

   private Builder cancel(WeatherGlassConfig config) {
      return Button.builder(
         CommonComponents.GUI_CANCEL,
         button -> {
            apply(c -> {
               c.rainAmount = this.old[0];
               c.rainStyle = this.old[1];
               c.rainPixels = this.old[2];
               c.snowAmount = this.old[3];
               c.snowPixels = this.old[4];
               c.dustAmount = this.old[5];
               c.dustPixels = this.old[6];
               c.insideFrost = this.oldFlags[0];
               c.inside = this.oldFlags[3];
            });
            config.breath = this.oldFlags[1];
            config.fogBlur = this.oldBlur;
            if (config.fogOpacity != this.oldFogOpacity
               || config.breathOpacity != this.oldBreathOpacity
               || config.fogWhite != this.oldFogWhite
               || config.breathWhite != this.oldBreathWhite
               || config.rimStyle != this.oldRimStyle) {
               config.fogOpacity = this.oldFogOpacity;
               config.breathOpacity = this.oldBreathOpacity;
               config.fogWhite = this.oldFogWhite;
               config.breathWhite = this.oldBreathWhite;
               config.rimStyle = this.oldRimStyle;
               config.wipeFirstPerson = this.oldWipeFirst;
               config.wipeThirdPerson = this.oldWipeThird;
               FilmSprites.opacityChanged();
            }

            config.wind = this.oldFlags[2];
            this.onClose();
         }
      );
   }

   private static net.minecraft.client.gui.components.CycleButton.Builder<Boolean> onOff(boolean value) {
      return CycleButton.booleanBuilder(CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN), CommonComponents.OPTION_OFF).withInitialValue(value);
   }

   private CycleButton<Integer> amount(String key, int value, int x, int y, Consumer<Integer> set) {
      CycleButton<Integer> button = CycleButton.builder(v -> Component.translatable("weatherglass.config.amount." + v))
         .withInitialValue(value)
         .withValues(new Integer[]{0, 1, 2, 3})
         .create(x, y, this.column, 20, Component.translatable(key), (b, v) -> set.accept(v));
      button.setTooltip(Tooltip.create(Component.translatable(key + ".tooltip")));
      return button;
   }

   private CycleButton<Integer> pixels(String key, int value, int x, int y, Consumer<Integer> set) {
      CycleButton<Integer> button = CycleButton.builder(v -> Component.translatable("weatherglass.config.pixels." + v))
         .withInitialValue(value)
         .withValues(new Integer[]{16, 32, 64})
         .create(x, y, this.column, 20, Component.translatable("weatherglass.config.pixels"), (b, v) -> set.accept(v));
      button.setTooltip(Tooltip.create(Component.translatable(key + ".tooltip")));
      return button;
   }

   private static void apply(Consumer<WeatherGlassConfig> change) {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      String before = meshKey(config);
      change.accept(config);
      if (!before.equals(meshKey(config)) && Minecraft.getInstance().level != null) {
         Minecraft.getInstance().levelRenderer.allChanged();
      }
   }

   private static String meshKey(WeatherGlassConfig c) {
      return c.rainOn()
         + "/"
         + c.snowOn()
         + "/"
         + c.dustOn()
         + "/"
         + c.rainPixels
         + "/"
         + c.snowPixels
         + "/"
         + c.dustPixels
         + "/"
         + c.insideFrost
         + "/"
         + c.inside;
   }

   public void tick() {
      super.tick();
      WeatherGlassConfig config = WeatherGlassConfig.get();
      if (this.rainPreview != null && this.snowPreview != null && this.dustPreview != null) {
         this.rainPreview.tick(config);
         this.snowPreview.tick(config);
         this.dustPreview.tick(config);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float a) {
      super.render(graphics, mouseX, mouseY, a);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 9, -1);
      if (this.rainPreview != null && this.snowPreview != null && this.dustPreview != null) {
         int size = this.previewSize;
         int rainX = this.leftX + (this.column - size) / 2;
         int snowX = this.middleX + (this.column - size) / 2;
         int dustX = this.rightX + (this.column - size) / 2;
         this.rainPreview.draw(graphics, rainX, this.previewY, size);
         this.snowPreview.draw(graphics, snowX, this.previewY, size);
         this.dustPreview.draw(graphics, dustX, this.previewY, size);
         int captionY = this.previewY + size + 5;
         graphics.drawCenteredString(this.font, Component.translatable("weatherglass.config.rain_title"), rainX + size / 2, captionY, -2300161);
         graphics.drawCenteredString(this.font, Component.translatable("weatherglass.config.snow_title"), snowX + size / 2, captionY, -2300161);
         graphics.drawCenteredString(
            this.font,
            Component.translatable("weatherglass.config.dust_title").append(Component.literal(" BETA").withStyle(ChatFormatting.RED)),
            dustX + size / 2,
            captionY,
            -2300161
         );
      }
   }

   public void removed() {
      if (this.rainPreview != null) {
         this.rainPreview.close();
         this.snowPreview.close();
         this.dustPreview.close();
         this.rainPreview = null;
         this.snowPreview = null;
         this.dustPreview = null;
      }

      super.removed();
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}
