package dev.swingingsigns.client.gui;

import dev.swingingsigns.client.SwingingSignsClient;
import dev.swingingsigns.client.Texts;
import dev.swingingsigns.config.SwingingSignsConfig;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Supplier;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SwingingSignsSettingsScreen extends SwingingSignsOptionsScreen {
   private static final int WIDTH = 150;
   private static final float[] STRENGTHS = new float[]{0.0F, 0.5F, 1.0F, 1.5F, 2.0F, 3.0F};

   public SwingingSignsSettingsScreen(Screen lastScreen, Options options) {
      super(lastScreen, options, Texts.translatable("swingingsigns.options.title"));
   }

   protected void addOptions() {
      SwingingSignsConfig config = SwingingSignsClient.config();
      this.addRow(
         this.toggle("swingingsigns.options.enabled", config::enabled, config::setEnabled),
         this.toggle("swingingsigns.options.wall", config::wallSigns, config::setWallSigns)
      );
      this.addRow(
         this.cycle("swingingsigns.options.wind", STRENGTHS, config::windStrength, config::setWindStrength, SwingingSignsSettingsScreen::percent),
         this.cycle("swingingsigns.options.push", STRENGTHS, config::pushStrength, config::setPushStrength, SwingingSignsSettingsScreen::percent)
      );
      this.addRow(this.toggle("swingingsigns.options.weather", config::weather, config::setWeather), null);
      this.addRow(this.resetButton(config), null);
   }

   public void removed() {
      super.removed();
      SwingingSignsClient.saveConfig();
   }

   private AbstractWidget resetButton(SwingingSignsConfig config) {
      return this.tooltip(button(Texts.translatable("swingingsigns.options.reset"), 150, button -> {
         config.resetToDefaults();
         ScreenOpener.open(this.minecraft, new SwingingSignsSettingsScreen(this.lastScreen, this.options));
      }), Texts.translatable("swingingsigns.options.reset.tooltip"));
   }

   private AbstractWidget cycle(String key, float[] values, Supplier<Float> getter, Consumer<Float> setter, DoubleFunction<Component> format) {
      return this.tooltip(button(valueLabel(key, format.apply(getter.get().floatValue())), 150, button -> {
         float current = getter.get();
         float next = values[0];

         for (float value : values) {
            if (value > current + 0.001F) {
               next = value;
               break;
            }
         }

         setter.accept(next);
         button.setMessage(valueLabel(key, format.apply(getter.get().floatValue())));
      }), Texts.translatable(key + ".tooltip"));
   }

   private AbstractWidget toggle(String key, BooleanSupplier getter, Consumer<Boolean> setter) {
      return this.tooltip(button(toggleLabel(key, getter.getAsBoolean()), 150, button -> {
         setter.accept(!getter.getAsBoolean());
         button.setMessage(toggleLabel(key, getter.getAsBoolean()));
      }), Texts.translatable(key + ".tooltip"));
   }

   private static Component percent(double value) {
      return Texts.literal(Math.round(value * 100.0) + "%");
   }

   private static Component valueLabel(String key, Component value) {
      return Texts.translatable("options.generic_value", Texts.translatable(key), value);
   }

   private static Component toggleLabel(String key, boolean on) {
      return valueLabel(key, Texts.translatable(on ? "options.on" : "options.off"));
   }
}
