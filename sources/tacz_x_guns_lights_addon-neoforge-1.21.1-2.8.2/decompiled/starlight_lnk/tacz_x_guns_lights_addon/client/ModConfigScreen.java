package starlight_lnk.tacz_x_guns_lights_addon.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;
import starlight_lnk.tacz_x_guns_lights_addon.Config;

public class ModConfigScreen extends Screen {
   private static final String K_TITLE = "screen.tacz_x_guns_lights_addon.title";
   private static final String K_MUZZLE_FLASH = "option.tacz_x_guns_lights_addon.muzzle_flash";
   private static final String K_MUZZLE_LIGHT_LEVEL = "option.tacz_x_guns_lights_addon.muzzle_light_level";
   private static final String K_MUZZLE_DEVICE_PCT = "option.tacz_x_guns_lights_addon.muzzle_device_percent";
   private static final String K_FLASH_DURATION = "option.tacz_x_guns_lights_addon.flash_duration";
   private static final String K_BULLET_LIGHTING = "option.tacz_x_guns_lights_addon.bullet_lighting";
   private static final String K_BULLET_LEVEL = "option.tacz_x_guns_lights_addon.bullet_light_level";
   private static final String K_BULLET_TTL = "option.tacz_x_guns_lights_addon.bullet_ttl";
   private static final String K_BRIGHTNESS_SCALE = "option.tacz_x_guns_lights_addon.brightness_scale";
   private static final String K_BTN_PRESET = "button.tacz_x_guns_lights_addon.preset";
   private static final String K_BTN_RESET = "button.tacz_x_guns_lights_addon.reset";
   private static final String K_BTN_DONE = "button.tacz_x_guns_lights_addon.done";
   private static final String K_ON = "generic.tacz_x_guns_lights_addon.on";
   private static final String K_OFF = "generic.tacz_x_guns_lights_addon.off";
   private static final String K_PRESET_LOW = "preset.tacz_x_guns_lights_addon.low";
   private static final String K_PRESET_MEDIUM = "preset.tacz_x_guns_lights_addon.medium";
   private static final String K_PRESET_HIGH = "preset.tacz_x_guns_lights_addon.high";
   private static final String K_PRESET_CINEMATIC = "preset.tacz_x_guns_lights_addon.cinematic";
   private static final String K_PRESET_CUSTOM = "preset.tacz_x_guns_lights_addon.custom";
   private static final int ROW_H = 20;
   private static final int ROW_ITEM_HEIGHT = 24;
   private static final int PANEL_GAP = 6;
   private final Screen parent;
   private Config.Preset currentPreset = Config.Preset.MEDIUM;
   private ModConfigScreen.SettingsList list;
   private Button presetBtn;
   private boolean suppressUserChanged = false;

   public ModConfigScreen(Screen parent) {
      super(Component.translatable("screen.tacz_x_guns_lights_addon.title"));
      this.parent = parent;
   }

   protected void init() {
      this.currentPreset = Config.detectCurrentPreset();
      int w = Math.min(280, this.width - 40);
      int bottomPanelHeight = 54;
      int listTop = 30;
      int listBottom = this.height - bottomPanelHeight - 6;
      if (listBottom < listTop + 20) {
         listBottom = listTop + 20;
      }

      this.list = new ModConfigScreen.SettingsList(this.minecraft, this.width, listBottom - listTop, listTop, 24, w);
      this.list
         .addWidget(
            new ModConfigScreen.BoolButton(0, 0, w, 20, "option.tacz_x_guns_lights_addon.muzzle_flash", Config.MUZZLE_FLASH_ENABLED, this::onUserChanged)
         );
      this.list
         .addWidget(
            new ModConfigScreen.IntSlider(
               0, 0, w, 20, "option.tacz_x_guns_lights_addon.muzzle_light_level", Config.MUZZLE_LIGHT_LEVEL, 1, 15, this::onUserChanged
            )
         );
      this.list
         .addWidget(
            new ModConfigScreen.PercentCycleButton(
               0, 0, w, 20, "option.tacz_x_guns_lights_addon.muzzle_device_percent", Config.MUZZLE_DEVICE_LIGHT_PERCENT, this::onUserChanged
            )
         );
      this.list
         .addWidget(
            new ModConfigScreen.IntSlider(
               0, 0, w, 20, "option.tacz_x_guns_lights_addon.flash_duration", Config.MUZZLE_FLASH_DURATION_TICKS, 1, 20, this::onUserChanged
            )
         );
      this.list
         .addWidget(
            new ModConfigScreen.BoolButton(0, 0, w, 20, "option.tacz_x_guns_lights_addon.bullet_lighting", Config.BULLET_LIGHTING_ENABLED, this::onUserChanged)
         );
      this.list
         .addWidget(
            new ModConfigScreen.IntSlider(
               0, 0, w, 20, "option.tacz_x_guns_lights_addon.bullet_light_level", Config.BULLET_TRACER_LIGHT_LEVEL, 1, 15, this::onUserChanged
            )
         );
      this.list
         .addWidget(
            new ModConfigScreen.IntSlider(0, 0, w, 20, "option.tacz_x_guns_lights_addon.bullet_ttl", Config.BULLET_TRACER_TTL_TICKS, 1, 20, this::onUserChanged)
         );
      this.list
         .addWidget(
            new ModConfigScreen.PercentSlider(
               0, 0, w, 20, "option.tacz_x_guns_lights_addon.brightness_scale", Config.GLOBAL_BRIGHTNESS_SCALE, this::onUserChanged
            )
         );
      this.addRenderableWidget(this.list);
      int x = this.width / 2 - w / 2;
      int halfW = (w - 6) / 2;
      int row1Y = this.height - bottomPanelHeight;
      int row2Y = row1Y + 20 + 6;
      this.presetBtn = Button.builder(this.presetLabel(this.currentPreset), b -> {
         this.currentPreset = this.currentPreset.next();
         this.applyPresetSilently(this.currentPreset);
         b.setMessage(this.presetLabel(this.currentPreset));
         this.refreshListValues();
      }).bounds(x, row1Y, halfW, 20).build();
      this.addRenderableWidget(this.presetBtn);
      Button resetBtn = Button.builder(Component.translatable("button.tacz_x_guns_lights_addon.reset"), b -> {
         this.suppressUserChanged = true;

         try {
            Config.resetToDefaults();
         } finally {
            this.suppressUserChanged = false;
         }

         this.currentPreset = Config.detectCurrentPreset();
         this.presetBtn.setMessage(this.presetLabel(this.currentPreset));
         this.refreshListValues();
      }).bounds(x + halfW + 6, row1Y, halfW, 20).build();
      this.addRenderableWidget(resetBtn);
      Button doneBtn = Button.builder(Component.translatable("button.tacz_x_guns_lights_addon.done"), b -> this.onClose()).bounds(x, row2Y, w, 20).build();
      this.addRenderableWidget(doneBtn);
   }

   private Component presetLabel(Config.Preset p) {
      String key = switch (p) {
         case LOW -> "preset.tacz_x_guns_lights_addon.low";
         case MEDIUM -> "preset.tacz_x_guns_lights_addon.medium";
         case HIGH -> "preset.tacz_x_guns_lights_addon.high";
         case CINEMATIC -> "preset.tacz_x_guns_lights_addon.cinematic";
         case CUSTOM -> "preset.tacz_x_guns_lights_addon.custom";
      };
      return Component.translatable("button.tacz_x_guns_lights_addon.preset", new Object[]{Component.translatable(key)});
   }

   private void applyPresetSilently(Config.Preset p) {
      this.suppressUserChanged = true;

      try {
         Config.applyPreset(p);
      } finally {
         this.suppressUserChanged = false;
      }
   }

   private void refreshListValues() {
      this.suppressUserChanged = true;

      try {
         for (ModConfigScreen.SettingsList.Entry entry : this.list.children()) {
            if (entry.widget instanceof ModConfigScreen.Refreshable r) {
               r.refresh();
            }
         }
      } finally {
         this.suppressUserChanged = false;
      }
   }

   private void onUserChanged() {
      if (!this.suppressUserChanged) {
         if (this.currentPreset != Config.Preset.CUSTOM) {
            this.currentPreset = Config.Preset.CUSTOM;
            if (this.presetBtn != null) {
               this.presetBtn.setMessage(this.presetLabel(this.currentPreset));
            }
         }

         Config.saveCustomSnapshot();
      }
   }

   public void onClose() {
      Config.SPEC.save();
      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent);
      }
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      g.fill(0, 0, this.width, this.height, -15724528);
      super.render(g, mouseX, mouseY, partialTick);
      g.drawCenteredString(this.font, this.title, this.width / 2, 12, 16777215);
   }

   private static class BoolButton extends Button implements ModConfigScreen.Refreshable {
      private final BooleanValue cfg;
      private final String labelKey;

      BoolButton(int x, int y, int w, int h, String labelKey, BooleanValue cfg, ModConfigScreen.ChangeListener listener) {
         super(x, y, w, h, buildMessage(labelKey, (Boolean)cfg.get()), btn -> {
            boolean newVal = !(Boolean)cfg.get();
            cfg.set(newVal);
            btn.setMessage(buildMessage(labelKey, newVal));
            if (listener != null) {
               listener.onChanged();
            }
         }, DEFAULT_NARRATION);
         this.cfg = cfg;
         this.labelKey = labelKey;
      }

      private static Component buildMessage(String labelKey, boolean on) {
         String stateKey = on ? "generic.tacz_x_guns_lights_addon.on" : "generic.tacz_x_guns_lights_addon.off";
         return Component.translatable(labelKey).append(Component.literal(": ")).append(Component.translatable(stateKey));
      }

      @Override
      public void refresh() {
         this.setMessage(buildMessage(this.labelKey, (Boolean)this.cfg.get()));
      }
   }

   private interface ChangeListener {
      void onChanged();
   }

   private static class IntSlider extends AbstractSliderButton implements ModConfigScreen.Refreshable {
      private final IntValue cfg;
      private final String labelKey;
      private final int min;
      private final int max;
      private final ModConfigScreen.ChangeListener listener;
      private boolean initializing = true;

      IntSlider(int x, int y, int w, int h, String labelKey, IntValue cfg, int min, int max, ModConfigScreen.ChangeListener listener) {
         super(x, y, w, h, Component.empty(), initialNormalized((Integer)cfg.get(), min, max));
         this.labelKey = labelKey;
         this.cfg = cfg;
         this.min = min;
         this.max = max;
         this.listener = listener;
         this.updateMessage();
         this.initializing = false;
      }

      private static double initialNormalized(int current, int min, int max) {
         int clamped = Math.max(min, Math.min(max, current));
         return (double)(clamped - min) / (max - min);
      }

      @Override
      public void refresh() {
         this.initializing = true;
         int clamped = Math.max(this.min, Math.min(this.max, (Integer)this.cfg.get()));
         this.value = (double)(clamped - this.min) / (this.max - this.min);
         this.updateMessage();
         this.initializing = false;
      }

      protected void updateMessage() {
         int current = this.min + (int)Math.round(this.value * (this.max - this.min));
         this.setMessage(Component.translatable(this.labelKey).append(Component.literal(": " + current)));
      }

      protected void applyValue() {
         int current = this.min + (int)Math.round(this.value * (this.max - this.min));
         if ((Integer)this.cfg.get() != current) {
            this.cfg.set(current);
            if (!this.initializing && this.listener != null) {
               this.listener.onChanged();
            }
         }
      }
   }

   private static class PercentCycleButton extends Button implements ModConfigScreen.Refreshable {
      private static final int[] STEPS = new int[]{100, 50, 0};
      private final IntValue cfg;
      private final String labelKey;

      PercentCycleButton(int x, int y, int w, int h, String labelKey, IntValue cfg, ModConfigScreen.ChangeListener listener) {
         super(x, y, w, h, buildMessage(labelKey, (Integer)cfg.get()), btn -> {
            int next = nextStep((Integer)cfg.get());
            cfg.set(next);
            btn.setMessage(buildMessage(labelKey, next));
            if (listener != null) {
               listener.onChanged();
            }
         }, DEFAULT_NARRATION);
         this.cfg = cfg;
         this.labelKey = labelKey;
      }

      private static int nextStep(int current) {
         for (int i = 0; i < STEPS.length; i++) {
            if (STEPS[i] == current) {
               return STEPS[(i + 1) % STEPS.length];
            }
         }

         return STEPS[0];
      }

      private static Component buildMessage(String labelKey, int percent) {
         Component value = percent <= 0 ? Component.translatable("generic.tacz_x_guns_lights_addon.off") : Component.literal(percent + "%");
         return Component.translatable(labelKey).append(Component.literal(": ")).append(value);
      }

      @Override
      public void refresh() {
         this.setMessage(buildMessage(this.labelKey, (Integer)this.cfg.get()));
      }
   }

   private static class PercentSlider extends AbstractSliderButton implements ModConfigScreen.Refreshable {
      private final DoubleValue cfg;
      private final String labelKey;
      private final ModConfigScreen.ChangeListener listener;
      private boolean initializing = true;

      PercentSlider(int x, int y, int w, int h, String labelKey, DoubleValue cfg, ModConfigScreen.ChangeListener listener) {
         super(x, y, w, h, Component.empty(), clamp01((Double)cfg.get()));
         this.labelKey = labelKey;
         this.cfg = cfg;
         this.listener = listener;
         this.updateMessage();
         this.initializing = false;
      }

      private static double clamp01(double v) {
         if (v < 0.0) {
            return 0.0;
         } else {
            return v > 1.0 ? 1.0 : v;
         }
      }

      @Override
      public void refresh() {
         this.initializing = true;
         this.value = clamp01((Double)this.cfg.get());
         this.updateMessage();
         this.initializing = false;
      }

      protected void updateMessage() {
         int percent = (int)Math.round(this.value * 100.0);
         this.setMessage(Component.translatable(this.labelKey).append(Component.literal(": " + percent + "%")));
      }

      protected void applyValue() {
         double rounded = Math.round(this.value * 20.0) / 20.0;
         if (Math.abs((Double)this.cfg.get() - rounded) > 1.0E-6) {
            this.cfg.set(rounded);
            if (!this.initializing && this.listener != null) {
               this.listener.onChanged();
            }
         }
      }
   }

   private interface Refreshable {
      void refresh();
   }

   private static class SettingsList extends ContainerObjectSelectionList<ModConfigScreen.SettingsList.Entry> {
      private final int rowWidth;

      SettingsList(Minecraft mc, int width, int height, int y, int itemHeight, int rowWidth) {
         super(mc, width, height, y, itemHeight);
         this.rowWidth = rowWidth;
         this.centerListVertically = false;
      }

      public int getRowWidth() {
         return this.rowWidth;
      }

      void addWidget(AbstractWidget widget) {
         this.addEntry(new ModConfigScreen.SettingsList.Entry(widget));
      }

      static class Entry extends net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry<ModConfigScreen.SettingsList.Entry> {
         final AbstractWidget widget;

         Entry(AbstractWidget widget) {
            this.widget = widget;
         }

         public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            this.widget.setPosition(left, top);
            this.widget.render(g, mouseX, mouseY, partialTick);
         }

         public List<? extends GuiEventListener> children() {
            return List.of(this.widget);
         }

         public List<? extends NarratableEntry> narratables() {
            return List.of(this.widget);
         }
      }
   }
}
