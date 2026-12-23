package dev.rilith.swinginglanterns.client.ui.schema;

import dev.rilith.swinginglanterns.client.ui.core.UiPlatformHooks;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public final class OptionSpec {
   public static final String LABEL_PREFIX = "option.swinginglanterns.";
   private final Binding binding;
   private final OptionSpec.Control control;
   private final ValueFormat format;
   private final float min;
   private final float max;
   private final float step;
   private final OptionSpec.Stops stops;
   private final List<Enum<?>> choices;
   private final List<String> choiceKeys;
   private final PageId page;
   private final String sectionId;
   private final OptionSpec.Tier tier;
   private final List<PageId> mirrors;
   private final EnableRule enableRule;
   private final ConfigField.Gate gate;
   private final OptionSpec.Preview preview;
   private final Set<OptionSpec.Effect> effects;
   private final OptionSpec.StatusBadge badge;
   private final boolean hasHelp;
   private final List<String> keywords;
   private final String labelKey;
   private final String descKey;
   private final String helpKey;

   private OptionSpec(OptionSpec.Builder b) {
      this.binding = b.binding;
      this.control = b.control;
      this.format = b.format;
      this.min = b.min;
      this.max = b.max;
      this.step = b.step;
      this.stops = b.stops;
      this.choices = b.control == OptionSpec.Control.SEGMENTED ? List.copyOf(b.binding.choices()) : List.of();
      this.page = Objects.requireNonNull(b.page, () -> b.binding.id() + " has no home page");
      this.sectionId = Objects.requireNonNull(b.sectionId, () -> b.binding.id() + " has no section");
      this.tier = b.tier;
      this.mirrors = List.copyOf(b.mirrors);
      this.enableRule = b.enableRule;
      this.gate = b.gate;
      this.preview = b.preview;
      this.effects = b.effects.isEmpty() ? Set.of() : Set.copyOf(b.effects);
      this.badge = b.badge;
      this.hasHelp = b.help;
      this.keywords = List.copyOf(b.keywords);
      this.labelKey = "option.swinginglanterns." + b.binding.langId();
      this.descKey = this.labelKey + ".desc";
      this.helpKey = b.help ? this.labelKey + ".help" : null;
      List<String> keys = new ArrayList<>(this.choices.size());

      for (Enum<?> choice : this.choices) {
         keys.add(this.labelKey + "." + choice.name().toLowerCase(Locale.ROOT));
      }

      this.choiceKeys = List.copyOf(keys);
   }

   public static OptionSpec.Builder toggle(Binding binding) {
      return new OptionSpec.Builder(binding, OptionSpec.Control.TOGGLE, Binding.Kind.TOGGLE);
   }

   public static OptionSpec.Builder slider(Binding binding, ValueFormat format) {
      OptionSpec.Builder builder = new OptionSpec.Builder(binding, OptionSpec.Control.SLIDER, Binding.Kind.NUMBER);
      builder.format = Objects.requireNonNull(format, "format");
      return builder;
   }

   public static OptionSpec.Builder stopSlider(Binding binding, ValueFormat format, OptionSpec.Stops stops) {
      OptionSpec.Builder builder = new OptionSpec.Builder(binding, OptionSpec.Control.STOP_SLIDER, Binding.Kind.NUMBER);
      builder.format = Objects.requireNonNull(format, "format");
      builder.stops = Objects.requireNonNull(stops, "stops");
      builder.min = binding.min();
      builder.max = binding.max();
      return builder;
   }

   public static OptionSpec.Builder segmented(Binding binding) {
      return new OptionSpec.Builder(binding, OptionSpec.Control.SEGMENTED, Binding.Kind.CHOICE);
   }

   public String id() {
      return this.binding.id();
   }

   public Binding binding() {
      return this.binding;
   }

   public ConfigField configField() {
      return this.binding.field();
   }

   public String addonTypeId() {
      return this.binding.addonTypeId();
   }

   public String labelKey() {
      return this.labelKey;
   }

   public String descKey() {
      return this.descKey;
   }

   public String helpKey() {
      return this.helpKey;
   }

   public boolean hasHelp() {
      return this.hasHelp;
   }

   public OptionSpec.Control control() {
      return this.control;
   }

   public ValueFormat format() {
      return this.format;
   }

   public float min() {
      this.requireSlider();
      return this.min;
   }

   public float max() {
      this.requireSlider();
      return this.max;
   }

   public float step() {
      this.requireSlider();
      return this.step;
   }

   public OptionSpec.Stops stops() {
      return this.stops;
   }

   public List<Enum<?>> choices() {
      return this.choices;
   }

   public List<String> choiceKeys() {
      return this.choiceKeys;
   }

   public PageId page() {
      return this.page;
   }

   public String sectionId() {
      return this.sectionId;
   }

   public OptionSpec.Tier tier() {
      return this.tier;
   }

   public boolean advanced() {
      return this.tier == OptionSpec.Tier.ADVANCED;
   }

   public List<PageId> mirrors() {
      return this.mirrors;
   }

   public boolean shownOn(PageId page) {
      return this.page == page || this.mirrors.contains(page);
   }

   public EnableRule enableRule() {
      return this.enableRule;
   }

   public boolean enabled() {
      return this.enableRule.enabled();
   }

   public EnableRule.Reason disabledReason() {
      return this.enableRule.reason();
   }

   public ConfigField.Gate gate() {
      return this.gate;
   }

   public OptionSpec.Preview preview() {
      return this.preview;
   }

   public Set<OptionSpec.Effect> effects() {
      return this.effects;
   }

   public boolean has(OptionSpec.Effect effect) {
      return this.effects.contains(effect);
   }

   public OptionSpec.StatusBadge badge() {
      return this.badge;
   }

   public boolean restartBadgeShown() {
      return this.badge == OptionSpec.StatusBadge.RESTART && !UiPlatformHooks.debugKeyAppliesLive();
   }

   public List<String> keywords() {
      return this.keywords;
   }

   public String formatValue(float stored, String separator, Translator tr) {
      this.requireSlider();
      return this.format.format(stored, separator, tr);
   }

   @Override
   public String toString() {
      return this.binding.id();
   }

   private void requireSlider() {
      if (this.control != OptionSpec.Control.SLIDER && this.control != OptionSpec.Control.STOP_SLIDER) {
         throw new IllegalStateException(this.binding.id() + " is a " + this.control + ", not a slider");
      }
   }

   public static final class Builder {
      private final Binding binding;
      private final OptionSpec.Control control;
      private ValueFormat format;
      private float min = Float.NaN;
      private float max = Float.NaN;
      private float step = Float.NaN;
      private OptionSpec.Stops stops;
      private PageId page;
      private String sectionId;
      private OptionSpec.Tier tier = OptionSpec.Tier.CORE;
      private final List<PageId> mirrors = new ArrayList<>();
      private EnableRule enableRule = EnableRule.ALWAYS;
      private ConfigField.Gate gate;
      private OptionSpec.Preview preview = OptionSpec.Preview.LIVE;
      private final Set<OptionSpec.Effect> effects = EnumSet.noneOf(OptionSpec.Effect.class);
      private OptionSpec.StatusBadge badge = OptionSpec.StatusBadge.NONE;
      private boolean help;
      private final List<String> keywords = new ArrayList<>();

      private Builder(Binding binding, OptionSpec.Control control, Binding.Kind needed) {
         this.binding = Objects.requireNonNull(binding, "binding");
         this.control = control;
         if (binding.kind() != needed) {
            throw new IllegalArgumentException(binding.id() + " is " + binding.kind() + "; a " + control + " needs " + needed);
         }

         ConfigField field = binding.field();
         this.gate = field != null ? field.gate() : ConfigField.Gate.NONE;
         if (control == OptionSpec.Control.STOP_SLIDER) {
            this.step = 0.0F;
         }
      }

      public OptionSpec.Builder range(float min, float max) {
         this.requireControl(OptionSpec.Control.SLIDER);
         this.min = min;
         this.max = max;
         return this;
      }

      public OptionSpec.Builder step(float step) {
         this.requireControl(OptionSpec.Control.SLIDER);
         this.step = step;
         return this;
      }

      public OptionSpec.Builder at(PageId page, String sectionId) {
         this.page = page;
         this.sectionId = sectionId;
         return this;
      }

      public OptionSpec.Builder advanced() {
         this.tier = OptionSpec.Tier.ADVANCED;
         return this;
      }

      public OptionSpec.Builder mirror(PageId... pages) {
         for (PageId mirror : pages) {
            if (!this.mirrors.contains(mirror)) {
               this.mirrors.add(mirror);
            }
         }

         return this;
      }

      public OptionSpec.Builder enabledWhen(EnableRule rule) {
         this.enableRule = Objects.requireNonNull(rule, "rule");
         return this;
      }

      public OptionSpec.Builder gate(ConfigField.Gate gate) {
         this.gate = Objects.requireNonNull(gate, "gate");
         return this;
      }

      public OptionSpec.Builder preview(OptionSpec.Preview preview) {
         this.preview = Objects.requireNonNull(preview, "preview");
         return this;
      }

      public OptionSpec.Builder effect(OptionSpec.Effect effect) {
         this.effects.add(effect);
         return this;
      }

      public OptionSpec.Builder badge(OptionSpec.StatusBadge badge) {
         this.badge = Objects.requireNonNull(badge, "badge");
         return this;
      }

      public OptionSpec.Builder help() {
         this.help = true;
         return this;
      }

      public OptionSpec.Builder keywords(String... words) {
         for (String word : words) {
            this.keywords.add(word.toLowerCase(Locale.ROOT));
         }

         return this;
      }

      public OptionSpec build() {
         if (this.control != OptionSpec.Control.SLIDER || !Float.isNaN(this.min) && !Float.isNaN(this.max) && !Float.isNaN(this.step)) {
            return new OptionSpec(this);
         } else {
            throw new IllegalStateException(this.binding.id() + " is a slider with no range or step");
         }
      }

      private void requireControl(OptionSpec.Control expected) {
         if (this.control != expected) {
            throw new IllegalStateException(this.binding.id() + " is a " + this.control + ", not a " + expected);
         }
      }
   }

   public enum Control {
      TOGGLE,
      SLIDER,
      STOP_SLIDER,
      SEGMENTED;
   }

   public enum Effect {
      REBUILD_CHUNKS;
   }

   public enum Preview {
      LIVE,
      ROOF,
      PUSH,
      BLAST,
      NONE;

      public boolean shown() {
         return this != NONE;
      }
   }

   public enum StatusBadge {
      NONE,
      LANTERN_SERVER,
      ADDON_SERVER,
      RESTART;
   }

   public interface Stops {
      OptionSpec.Stops WEATHER_FADE = new OptionSpec.Stops() {
         @Override
         public int count() {
            return WeatherFadeStops.COUNT;
         }

         @Override
         public float value(int index) {
            return WeatherFadeStops.storedValue(index);
         }

         @Override
         public int nearest(double stored) {
            return WeatherFadeStops.nearestStop(stored);
         }

         @Override
         public int indexOf(double stored) {
            return WeatherFadeStops.stopIndexFor(stored);
         }

         @Override
         public int defaultIndex() {
            return 4;
         }

         @Override
         public String label(int index, String separator, Translator tr) {
            return WeatherFadeStops.label(index, separator, tr);
         }
      };

      int count();

      float value(int var1);

      int nearest(double var1);

      int indexOf(double var1);

      int defaultIndex();

      String label(int var1, String var2, Translator var3);
   }

   public enum Tier {
      CORE,
      ADVANCED;
   }
}
