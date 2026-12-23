package net.karto.mc2.mc2_interactivefoliage;

import com.github.razorplay01.sway.config.SwayConfig;
import java.util.Arrays;
import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FoliageConfigScreen extends Screen {
   private final Screen parent;
   private final SwayConfig config = SwayConfig.INSTANCE;
   private static final float MIN_INTENSITY = 0.5F;
   private static final float DEFAULT_INTENSITY = 1.0F;
   private static final float MAX_INTENSITY = 2.0F;
   private FoliageConfigScreen.IntensitySlider intensitySlider;
   private FoliageConfigScreen.RadiusSlider radiusSlider;
   private Button resetIntensityBtn;
   private Button resetRadiusBtn;
   private static final int ROW_SPACING = 30;
   private static final int TIGHT_ROW_SPACING = 24;
   private static final int SCREEN_MARGIN = 10;
   private static final int FULL_WIDTH = 200;
   private static final int COLUMN_WIDTH = 150;
   private static final int COLUMN_GAP = 4;
   private static final int RESET_WIDTH = 18;
   private static final int RESET_GAP = 4;
   private CycleButton<Boolean> interactionBtn;
   private FoliageConfigScreen.PresetSlider presetSlider;
   private CycleButton<Boolean> rendererBtn;
   private FoliageConfigScreen.GpuDistanceSlider gpuDistanceSlider;
   private CycleButton<Boolean> weatherWindBtn;
   private FoliageConfigScreen.WeatherWindDistanceSlider weatherWindDistanceSlider;
   private CycleButton<Boolean> wavingFoliageBtn;
   private FoliageConfigScreen.WavingIntensitySlider wavingIntensitySlider;
   private Button resetWavingIntensityBtn;
   private Checkbox wavingLeavesBox;
   private static final FoliageSettings.GpuDistance[] GPU_DISTANCES = FoliageSettings.GpuDistance.values();
   private static final FoliageSettings.Preset[] PRESETS = Arrays.stream(FoliageSettings.Preset.values())
      .filter(FoliageSettings.Preset::available)
      .toArray(FoliageSettings.Preset[]::new);
   private static final FoliageSettings.GpuDistance[] WEATHER_WIND_DISTANCES = new FoliageSettings.GpuDistance[]{
      FoliageSettings.GpuDistance.PERFORMANCE, FoliageSettings.GpuDistance.HALF, FoliageSettings.GpuDistance.FULL
   };

   public FoliageConfigScreen(Screen parent) {
      super(Component.translatable("config.mc2_interactivefoliage.title"));
      this.parent = parent;
   }

   private int topOfOptions() {
      return Math.max((this.height - heightWith(this.rowSpacing())) / 2 + 20, 20);
   }

   private int rowSpacing() {
      return this.height >= heightWith(30) + 10 ? 30 : 24;
   }

   private static int heightWith(int spacing) {
      int rows = 2;
      int extra = 0;
      rows += 4;
      extra += 10;
      rows++;
      return 20 + (rows - 1) * spacing + extra + spacing + 10 + 20;
   }

   protected void init() {
      int cx = this.width / 2;
      int y = this.topOfOptions();
      int spacing = this.rowSpacing();
      int left = cx - 150 - 2;
      int right = cx + 2;
      int sliderWidth = 128;
      this.presetSlider = new FoliageConfigScreen.PresetSlider(left, y, 304, 20);
      this.addRenderableWidget(this.presetSlider);
      y += spacing + 10;
      this.interactionBtn = CycleButton.booleanBuilder(
            Component.translatable("config.mc2_interactivefoliage.on"), Component.translatable("config.mc2_interactivefoliage.off")
         )
         .withInitialValue(this.config.enabled)
         .create(cx - 100, y, 200, 20, Component.translatable("config.mc2_interactivefoliage.enabled"), (btn, val) -> {
            this.config.enabled = val;
            this.updateInteractionOptions();
            this.updatePreset();
         });
      this.addRenderableWidget(this.interactionBtn);
      y += spacing;
      this.intensitySlider = new FoliageConfigScreen.IntensitySlider(
         left + 18 + 4, y, sliderWidth, 20, toSliderPosition(this.config.intensity, 0.5F, 1.0F, 2.0F)
      );
      this.addRenderableWidget(this.intensitySlider);
      this.resetIntensityBtn = Button.builder(Component.translatable("config.mc2_interactivefoliage.reset"), btn -> this.intensitySlider.reset())
         .bounds(left, y, 18, 20)
         .build();
      this.addRenderableWidget(this.resetIntensityBtn);
      this.radiusSlider = new FoliageConfigScreen.RadiusSlider(right, y, sliderWidth, 20, radiusToSlider(this.config.maxDistance));
      this.addRenderableWidget(this.radiusSlider);
      this.resetRadiusBtn = Button.builder(Component.translatable("config.mc2_interactivefoliage.reset"), btn -> this.radiusSlider.reset())
         .bounds(right + sliderWidth + 4, y, 18, 20)
         .build();
      this.addRenderableWidget(this.resetRadiusBtn);
      this.updateInteractionOptions();
      y += spacing;
      this.rendererBtn = CycleButton.booleanBuilder(Component.literal("GPU"), Component.literal("CPU"))
         .withInitialValue(FoliageSettings.gpuRenderer())
         .create(left, y, 150, 20, Component.translatable("config.mc2_interactivefoliage.renderer"), (btn, val) -> {
            FoliageSettings.setGpuRenderer(val);
            this.updateGpuOptions();
            this.updatePreset();
         });
      this.rendererBtn.active = FoliageSettings.cpuRendererAvailable();
      this.addRenderableWidget(this.rendererBtn);
      this.gpuDistanceSlider = new FoliageConfigScreen.GpuDistanceSlider(right, y, 150, 20);
      this.addRenderableWidget(this.gpuDistanceSlider);
      y += spacing;
      this.weatherWindBtn = CycleButton.booleanBuilder(
            Component.translatable("config.mc2_interactivefoliage.on"), Component.translatable("config.mc2_interactivefoliage.off")
         )
         .withInitialValue(FoliageSettings.weatherWind())
         .create(left, y, 150, 20, Component.translatable("config.mc2_interactivefoliage.weather_wind"), (btn, val) -> {
            FoliageSettings.setWeatherWind(val);
            this.updateGpuOptions();
            this.updatePreset();
         });
      this.addRenderableWidget(this.weatherWindBtn);
      this.weatherWindDistanceSlider = new FoliageConfigScreen.WeatherWindDistanceSlider(right, y, 150, 20);
      this.addRenderableWidget(this.weatherWindDistanceSlider);
      y += spacing;
      this.wavingFoliageBtn = CycleButton.booleanBuilder(
            Component.translatable("config.mc2_interactivefoliage.on"), Component.translatable("config.mc2_interactivefoliage.off")
         )
         .withInitialValue(FoliageSettings.wavingFoliage())
         .create(left, y, 150, 20, Component.translatable("config.mc2_interactivefoliage.waving_foliage"), (btn, val) -> {
            FoliageSettings.setWavingFoliage(val);
            this.updateGpuOptions();
            this.updatePreset();
         });
      this.addRenderableWidget(this.wavingFoliageBtn);
      this.wavingIntensitySlider = new FoliageConfigScreen.WavingIntensitySlider(
         right, y, sliderWidth, 20, wavingIntensityToSlider(FoliageSettings.wavingIntensity())
      );
      this.addRenderableWidget(this.wavingIntensitySlider);
      this.resetWavingIntensityBtn = Button.builder(Component.translatable("config.mc2_interactivefoliage.reset"), btn -> this.wavingIntensitySlider.reset())
         .bounds(right + sliderWidth + 4, y, 18, 20)
         .build();
      this.addRenderableWidget(this.resetWavingIntensityBtn);
      y += spacing;
      this.wavingLeavesBox = Checkbox.builder(Component.translatable("config.mc2_interactivefoliage.waving_leaves"), this.font)
         .pos(left, y + (20 - Checkbox.getBoxSize(this.font)) / 2)
         .selected(FoliageSettings.wavingLeaves())
         .onValueChange((box, value) -> {
            FoliageSettings.setWavingLeaves(value);
            GpuFoliageRenderer.foliageListChanged();
         })
         .build();
      this.wavingLeavesBox.setX(cx - this.wavingLeavesBox.getWidth() / 2);
      this.addRenderableWidget(this.wavingLeavesBox);
      this.updateGpuOptions();
      this.updatePreset();
      y += spacing + 10;
      this.addRenderableWidget(Button.builder(Component.translatable("config.mc2_interactivefoliage.save"), btn -> {
         this.applyPreset();
         this.applyGpuDistance();
         FoliageSettings.save();
         SwayConfig.save();
         this.minecraft.setScreen(this.parent);
      }).bounds(cx - 100, y, 200, 20).build());
   }

   public void onClose() {
      this.applyPreset();
      this.applyGpuDistance();
      FoliageSettings.save();
      SwayConfig.save();
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      super.render(graphics, mouseX, mouseY, delta);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, this.topOfOptions() - 20, 16777215);
   }

   private static double toSliderPosition(float value, float min, float def, float max) {
      double position = value <= def ? 0.5 * (value - min) / (def - min) : 0.5 + 0.5 * (value - def) / (max - def);
      return Math.max(0.0, Math.min(1.0, position));
   }

   private static float fromSliderPosition(double position, float min, float def, float max) {
      double value = position <= 0.5 ? min + position / 0.5 * (def - min) : def + (position - 0.5) / 0.5 * (max - def);
      return (float)Math.round(value * 10.0) / 10.0F;
   }

   private static double radiusToSlider(float radius) {
      double position = (radius - 8.0F) / 24.0F;
      return Math.max(0.0, Math.min(1.0, position));
   }

   private boolean isDefaultRadius() {
      return Math.abs(this.config.maxDistance - 16.0F) < 0.1F;
   }

   private void updateInteractionOptions() {
      boolean enabled = this.config.enabled;
      if (this.intensitySlider != null) {
         this.intensitySlider.visible = enabled;
      }

      if (this.radiusSlider != null) {
         this.radiusSlider.visible = enabled;
      }

      if (this.resetIntensityBtn != null) {
         this.resetIntensityBtn.visible = enabled && Math.abs(this.config.intensity - 1.0F) > 0.01F;
      }

      if (this.resetRadiusBtn != null) {
         this.resetRadiusBtn.visible = enabled && !this.isDefaultRadius();
      }
   }

   private static double wavingIntensityToSlider(float intensity) {
      return toSliderPosition(intensity, 0.5F, 1.0F, 2.0F);
   }

   private void updateGpuOptions() {
      boolean gpu = FoliageSettings.gpuRenderer();
      if (this.gpuDistanceSlider != null) {
         this.gpuDistanceSlider.visible = gpu;
      }

      if (this.weatherWindBtn != null) {
         this.weatherWindBtn.visible = gpu;
      }

      if (this.weatherWindDistanceSlider != null) {
         this.weatherWindDistanceSlider.visible = gpu && FoliageSettings.weatherWind();
      }

      if (this.wavingFoliageBtn != null) {
         this.wavingFoliageBtn.visible = gpu;
      }

      boolean wind = gpu && FoliageSettings.wavingFoliage();
      if (this.wavingIntensitySlider != null) {
         this.wavingIntensitySlider.visible = wind;
      }

      if (this.resetWavingIntensityBtn != null) {
         this.resetWavingIntensityBtn.visible = wind && !FoliageSettings.isDefaultWavingIntensity();
      }

      if (this.wavingLeavesBox != null) {
         this.wavingLeavesBox.visible = wind;
         boolean fancyLeaves = WavingWhitelist.leavesCanWave();
         this.wavingLeavesBox.active = fancyLeaves;
         this.wavingLeavesBox.setAlpha(fancyLeaves ? 1.0F : 0.5F);
         this.wavingLeavesBox
            .setTooltip(fancyLeaves ? null : Tooltip.create(Component.translatable("config.mc2_interactivefoliage.waving_leaves.needs_fancy")));
      }
   }

   public void tick() {
      super.tick();
      if (!this.isDragging()) {
         this.applyPreset();
         this.applyGpuDistance();
      }
   }

   private void applyPreset() {
      if (this.presetSlider != null && this.presetSlider.chosen != null) {
         FoliageSettings.Preset preset = this.presetSlider.chosen;
         this.presetSlider.chosen = null;
         if (!preset.matches(this.gpuDistanceSlider.shown)) {
            preset.applyAllButGpuDistance();
            if (preset.gpuDistance() != null) {
               this.gpuDistanceSlider.shown = preset.gpuDistance();
               this.gpuDistanceSlider.setPosition(gpuDistanceToSlider(preset.gpuDistance()));
            }

            this.interactionBtn.setValue(this.config.enabled);
            this.rendererBtn.setValue(FoliageSettings.gpuRenderer());
            this.weatherWindBtn.setValue(FoliageSettings.weatherWind());
            this.wavingFoliageBtn.setValue(FoliageSettings.wavingFoliage());
            this.weatherWindDistanceSlider.setPosition(weatherWindDistanceToSlider(FoliageSettings.weatherWindDistance()));
            this.updateInteractionOptions();
            this.updateGpuOptions();
            this.updatePreset();
         }
      }
   }

   private void updatePreset() {
      if (this.presetSlider != null && this.gpuDistanceSlider != null) {
         this.presetSlider.showCurrent(FoliageSettings.Preset.current(this.gpuDistanceSlider.shown));
      }
   }

   private void applyGpuDistance() {
      if (this.gpuDistanceSlider != null && this.gpuDistanceSlider.shown != FoliageSettings.gpuDistance()) {
         FoliageSettings.setGpuDistance(this.gpuDistanceSlider.shown);
      }
   }

   private static double gpuDistanceToSlider(FoliageSettings.GpuDistance distance) {
      return (double)distance.ordinal() / (GPU_DISTANCES.length - 1);
   }

   private static double presetToSlider(FoliageSettings.Preset preset) {
      int index = Arrays.asList(PRESETS).indexOf(preset);
      return PRESETS.length < 2 ? 0.0 : (double)Math.max(0, index) / (PRESETS.length - 1);
   }

   private static double weatherWindDistanceToSlider(FoliageSettings.GpuDistance distance) {
      int index = Arrays.asList(WEATHER_WIND_DISTANCES).indexOf(distance);
      return (double)Math.max(0, index) / (WEATHER_WIND_DISTANCES.length - 1);
   }

   private static float sliderToWavingIntensity(double value) {
      return fromSliderPosition(value, 0.5F, 1.0F, 2.0F);
   }

   private class GpuDistanceSlider extends AbstractSliderButton {
      FoliageSettings.GpuDistance shown = FoliageSettings.gpuDistance();

      public GpuDistanceSlider(int x, int y, int w, int h) {
         super(x, y, w, h, Component.empty(), FoliageConfigScreen.gpuDistanceToSlider(FoliageSettings.gpuDistance()));
         this.updateMessage();
      }

      protected void updateMessage() {
         this.setMessage(
            Component.translatable(
               "options.generic_value", new Object[]{Component.translatable("options.renderDistance"), Component.translatable(this.shown.translationKey())}
            )
         );
      }

      protected void applyValue() {
         this.shown = FoliageConfigScreen.GPU_DISTANCES[(int)Math.round(this.value * (FoliageConfigScreen.GPU_DISTANCES.length - 1))];
         FoliageConfigScreen.this.updatePreset();
      }

      void setPosition(double position) {
         this.value = position;
         this.updateMessage();
      }
   }

   private class IntensitySlider extends AbstractSliderButton {
      public IntensitySlider(int x, int y, int w, int h, double initialValue) {
         super(x, y, w, h, Component.empty(), initialValue);
         this.updateMessage();
      }

      protected void updateMessage() {
         this.setMessage(
            Component.translatable("config.mc2_interactivefoliage.intensity", new Object[]{String.format("%.1f", FoliageConfigScreen.this.config.intensity)})
         );
         FoliageConfigScreen.this.updateInteractionOptions();
      }

      protected void applyValue() {
         FoliageConfigScreen.this.config.intensity = FoliageConfigScreen.fromSliderPosition(this.value, 0.5F, 1.0F, 2.0F);
      }

      void reset() {
         FoliageConfigScreen.this.config.intensity = 1.0F;
         this.value = FoliageConfigScreen.toSliderPosition(1.0F, 0.5F, 1.0F, 2.0F);
         this.updateMessage();
      }
   }

   private class PresetSlider extends AbstractSliderButton {
      private FoliageSettings.Preset shown;
      FoliageSettings.Preset chosen;

      public PresetSlider(int x, int y, int w, int h) {
         super(x, y, w, h, Component.empty(), 0.0);
         this.updateMessage();
      }

      protected void updateMessage() {
         Component name = this.shown != null
            ? Component.translatable(this.shown.translationKey())
            : Component.translatable("item.minecraft.firework_star.custom_color");
         this.setMessage(Component.translatable("options.generic_value", new Object[]{Component.translatable("createWorld.customize.presets"), name}));
      }

      protected void applyValue() {
         this.shown = FoliageConfigScreen.PRESETS[(int)Math.round(this.value * (FoliageConfigScreen.PRESETS.length - 1))];
         this.chosen = this.shown;
         this.updateMessage();
      }

      void showCurrent(FoliageSettings.Preset current) {
         this.shown = current;
         if (current != null) {
            this.value = FoliageConfigScreen.presetToSlider(current);
         }

         this.updateMessage();
      }
   }

   private class RadiusSlider extends AbstractSliderButton {
      public RadiusSlider(int x, int y, int w, int h, double initialValue) {
         super(x, y, w, h, Component.empty(), initialValue);
         this.updateMessage();
      }

      protected void updateMessage() {
         this.setMessage(
            Component.translatable("config.mc2_interactivefoliage.radius", new Object[]{String.format("%.0f", FoliageConfigScreen.this.config.maxDistance)})
         );
         FoliageConfigScreen.this.updateInteractionOptions();
      }

      protected void applyValue() {
         float range = 24.0F;
         FoliageConfigScreen.this.config.maxDistance = FoliageSettings.snapInteractionRadius(8.0F + (float)this.value * range);
      }

      void reset() {
         FoliageConfigScreen.this.config.maxDistance = 16.0F;
         this.value = FoliageConfigScreen.radiusToSlider(16.0F);
         this.updateMessage();
      }
   }

   private class WavingIntensitySlider extends AbstractSliderButton {
      public WavingIntensitySlider(int x, int y, int w, int h, double initialValue) {
         super(x, y, w, h, Component.empty(), initialValue);
         this.updateMessage();
      }

      protected void updateMessage() {
         this.setMessage(
            Component.translatable("config.mc2_interactivefoliage.intensity", new Object[]{String.format("%.1f", FoliageSettings.wavingIntensity())})
         );
         FoliageConfigScreen.this.updateGpuOptions();
      }

      protected void applyValue() {
         FoliageSettings.setWavingIntensity(FoliageConfigScreen.sliderToWavingIntensity(this.value));
      }

      void reset() {
         FoliageSettings.setWavingIntensity(1.0F);
         this.value = FoliageConfigScreen.wavingIntensityToSlider(1.0F);
         this.updateMessage();
      }
   }

   private class WeatherWindDistanceSlider extends AbstractSliderButton {
      public WeatherWindDistanceSlider(int x, int y, int w, int h) {
         super(x, y, w, h, Component.empty(), FoliageConfigScreen.weatherWindDistanceToSlider(FoliageSettings.weatherWindDistance()));
         this.updateMessage();
      }

      protected void updateMessage() {
         this.setMessage(
            Component.translatable(
               "options.generic_value",
               new Object[]{
                  Component.translatable("config.mc2_interactivefoliage.distance"),
                  Component.translatable(FoliageSettings.weatherWindDistance().translationKey())
               }
            )
         );
      }

      protected void applyValue() {
         FoliageSettings.setWeatherWindDistance(
            FoliageConfigScreen.WEATHER_WIND_DISTANCES[(int)Math.round(this.value * (FoliageConfigScreen.WEATHER_WIND_DISTANCES.length - 1))]
         );
         FoliageConfigScreen.this.updatePreset();
      }

      void setPosition(double position) {
         this.value = position;
         this.updateMessage();
      }
   }
}
