package dev.rilith.swinginglanterns.config.option;

import dev.rilith.swinginglanterns.config.LanternConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public final class ConfigField {
   private static final LanternConfig DEFAULTS = new LanternConfig();
   private static final double STOP_TOLERANCE = 1.0E-6;
   private final String id;
   private final String fieldName;
   private final ConfigField.Kind kind;
   private final ConfigField.Gate gate;
   private final boolean switchOverride;
   private final float min;
   private final float max;
   private final float step;
   private final ConfigField.NumberGetter numberGetter;
   private final ConfigField.NumberSetter numberSetter;
   private final ConfigField.BooleanGetter booleanGetter;
   private final ConfigField.BooleanSetter booleanSetter;
   private final Class<? extends Enum<?>> enumType;
   private final List<Enum<?>> choices;
   private final Function<LanternConfig, Enum<?>> enumGetter;
   private final BiConsumer<LanternConfig, Enum<?>> enumSetter;
   private final UnaryOperator<Enum<?>> enumReading;

   private ConfigField(
      String id,
      String fieldName,
      ConfigField.Kind kind,
      ConfigField.Gate gate,
      boolean switchOverride,
      float min,
      float max,
      float step,
      ConfigField.NumberGetter numberGetter,
      ConfigField.NumberSetter numberSetter,
      ConfigField.BooleanGetter booleanGetter,
      ConfigField.BooleanSetter booleanSetter,
      Class<? extends Enum<?>> enumType,
      List<Enum<?>> choices,
      Function<LanternConfig, Enum<?>> enumGetter,
      BiConsumer<LanternConfig, Enum<?>> enumSetter,
      UnaryOperator<Enum<?>> enumReading
   ) {
      this.id = Objects.requireNonNull(id);
      this.fieldName = Objects.requireNonNull(fieldName);
      this.kind = kind;
      this.gate = gate;
      this.switchOverride = switchOverride;
      this.min = min;
      this.max = max;
      this.step = step;
      this.numberGetter = numberGetter;
      this.numberSetter = numberSetter;
      this.booleanGetter = booleanGetter;
      this.booleanSetter = booleanSetter;
      this.enumType = enumType;
      this.choices = choices;
      this.enumGetter = enumGetter;
      this.enumSetter = enumSetter;
      this.enumReading = enumReading;
   }

   static ConfigField decimal(String id, String fieldName, float min, float max, float step, ConfigField.NumberGetter get, ConfigField.NumberSetter set) {
      return new ConfigField(
         id, fieldName, ConfigField.Kind.FLOAT, ConfigField.Gate.NONE, false, min, max, step, get, set, null, null, null, null, null, null, null
      );
   }

   static ConfigField stops(String id, String fieldName, float min, float max, ConfigField.NumberGetter get, ConfigField.NumberSetter set) {
      return decimal(id, fieldName, min, max, 0.0F, get, set);
   }

   static ConfigField integer(String id, String fieldName, int min, int max, int step, ConfigField.NumberGetter get, ConfigField.NumberSetter set) {
      return new ConfigField(
         id, fieldName, ConfigField.Kind.INT, ConfigField.Gate.NONE, false, min, max, step, get, set, null, null, null, null, null, null, null
      );
   }

   static ConfigField toggle(String id, String fieldName, ConfigField.BooleanGetter get, ConfigField.BooleanSetter set) {
      return new ConfigField(
         id, fieldName, ConfigField.Kind.BOOLEAN, ConfigField.Gate.NONE, false, 0.0F, 0.0F, 0.0F, null, null, get, set, null, null, null, null, null
      );
   }

   static <E extends Enum<E>> ConfigField choice(String id, String fieldName, Class<E> type, Function<LanternConfig, E> get, BiConsumer<LanternConfig, E> set) {
      return new ConfigField(
         id,
         fieldName,
         ConfigField.Kind.ENUM,
         ConfigField.Gate.NONE,
         false,
         0.0F,
         0.0F,
         0.0F,
         null,
         null,
         null,
         null,
         type,
         List.of(type.getEnumConstants()),
         get::apply,
         (config, value) -> set.accept(config, type.cast(value)),
         UnaryOperator.identity()
      );
   }

   ConfigField onlyWith(ConfigField.Gate feature) {
      return new ConfigField(
         this.id,
         this.fieldName,
         this.kind,
         feature,
         this.switchOverride,
         this.min,
         this.max,
         this.step,
         this.numberGetter,
         this.numberSetter,
         this.booleanGetter,
         this.booleanSetter,
         this.enumType,
         this.choices,
         this.enumGetter,
         this.enumSetter,
         this.enumReading
      );
   }

   ConfigField asSwitch() {
      return new ConfigField(
         this.id,
         this.fieldName,
         this.kind,
         this.gate,
         true,
         this.min,
         this.max,
         this.step,
         this.numberGetter,
         this.numberSetter,
         this.booleanGetter,
         this.booleanSetter,
         this.enumType,
         this.choices,
         this.enumGetter,
         this.enumSetter,
         this.enumReading
      );
   }

   ConfigField readingAs(UnaryOperator<Enum<?>> reading) {
      this.requireKind(ConfigField.Kind.ENUM);
      return new ConfigField(
         this.id,
         this.fieldName,
         this.kind,
         this.gate,
         this.switchOverride,
         this.min,
         this.max,
         this.step,
         this.numberGetter,
         this.numberSetter,
         this.booleanGetter,
         this.booleanSetter,
         this.enumType,
         this.choices,
         this.enumGetter,
         this.enumSetter,
         Objects.requireNonNull(reading)
      );
   }

   public String id() {
      return this.id;
   }

   public String fieldName() {
      return this.fieldName;
   }

   public ConfigField.Kind kind() {
      return this.kind;
   }

   public ConfigField.Gate gate() {
      return this.gate;
   }

   public boolean physicsOnly() {
      return this.gate == ConfigField.Gate.PHYSICS;
   }

   public boolean passThroughOnly() {
      return this.gate == ConfigField.Gate.PASS_THROUGH;
   }

   public boolean debugOnly() {
      return this.gate == ConfigField.Gate.DEBUG_OVERLAY;
   }

   public boolean compiledIn() {
      return switch (this.gate) {
         case NONE -> true;
         case PHYSICS -> true;
         case PASS_THROUGH -> true;
         case DEBUG_OVERLAY -> false;
      };
   }

   public boolean isNumeric() {
      return this.kind == ConfigField.Kind.FLOAT || this.kind == ConfigField.Kind.INT;
   }

   public boolean isSwitch() {
      return this.kind == ConfigField.Kind.BOOLEAN || this.switchOverride;
   }

   public boolean stopBased() {
      return this.isNumeric() && this.step <= 0.0F;
   }

   public float min() {
      this.requireNumeric();
      return this.min;
   }

   public float max() {
      this.requireNumeric();
      return this.max;
   }

   public float step() {
      this.requireNumeric();
      return this.step;
   }

   public double tolerance() {
      this.requireNumeric();
      return this.step > 0.0F ? this.step * 0.5 : 1.0E-6;
   }

   public float getNumber(LanternConfig config) {
      this.requireNumeric();
      return this.numberGetter.get(config);
   }

   public void setNumber(LanternConfig config, float value) {
      this.requireNumeric();
      this.numberSetter.set(config, this.clamp(value));
   }

   public float defaultNumber() {
      return this.getNumber(DEFAULTS);
   }

   public float clamp(float value) {
      this.requireNumeric();
      if (Float.isNaN(value)) {
         return this.defaultNumber();
      }

      float clamped = Math.max(this.min, Math.min(this.max, value));
      return this.kind == ConfigField.Kind.INT ? Math.round(clamped) : clamped;
   }

   public float snap(float value) {
      float clamped = this.clamp(value);
      if (this.step <= 0.0F) {
         return clamped;
      }

      BigDecimal gridMin = decimal(this.min);
      BigDecimal gridStep = decimal(this.step);
      BigDecimal steps = decimal(clamped).subtract(gridMin).divide(gridStep, 0, RoundingMode.HALF_UP);
      return this.clamp(Float.parseFloat(gridMin.add(gridStep.multiply(steps)).toString()));
   }

   private static BigDecimal decimal(float value) {
      return new BigDecimal(Float.toString(value));
   }

   public boolean matches(LanternConfig config, float target) {
      return Math.abs((double)this.getNumber(config) - target) <= this.tolerance();
   }

   public boolean getBoolean(LanternConfig config) {
      this.requireKind(ConfigField.Kind.BOOLEAN);
      return this.booleanGetter.get(config);
   }

   public void setBoolean(LanternConfig config, boolean value) {
      this.requireKind(ConfigField.Kind.BOOLEAN);
      this.booleanSetter.set(config, value);
   }

   public boolean defaultBoolean() {
      return this.getBoolean(DEFAULTS);
   }

   public Enum<?> getEnum(LanternConfig config) {
      this.requireKind(ConfigField.Kind.ENUM);
      return this.enumGetter.apply(config);
   }

   public void setEnum(LanternConfig config, Enum<?> value) {
      this.requireKind(ConfigField.Kind.ENUM);
      if (!this.enumType.isInstance(value)) {
         throw new IllegalArgumentException(this.id + " takes a " + this.enumType.getSimpleName() + ", not " + value);
      }

      this.enumSetter.accept(config, value);
   }

   public Enum<?> defaultEnum() {
      return this.getEnum(DEFAULTS);
   }

   public Enum<?> reading(LanternConfig config) {
      this.requireKind(ConfigField.Kind.ENUM);
      return this.enumReading.apply(this.enumGetter.apply(config));
   }

   public Class<? extends Enum<?>> enumType() {
      this.requireKind(ConfigField.Kind.ENUM);
      return this.enumType;
   }

   public List<Enum<?>> choices() {
      this.requireKind(ConfigField.Kind.ENUM);
      return this.choices;
   }

   public void copy(LanternConfig from, LanternConfig to) {
      switch (this.kind) {
         case FLOAT:
         case INT:
            this.numberSetter.set(to, this.numberGetter.get(from));
            break;
         case BOOLEAN:
            this.booleanSetter.set(to, this.booleanGetter.get(from));
            break;
         case ENUM:
            this.enumSetter.accept(to, this.enumGetter.apply(from));
      }
   }

   public void resetToDefault(LanternConfig config) {
      this.copy(DEFAULTS, config);
   }

   public boolean matchesDefault(LanternConfig config) {
      return switch (this.kind) {
         case FLOAT, INT -> this.matches(config, this.defaultNumber());
         case BOOLEAN -> this.getBoolean(config) == this.defaultBoolean();
         case ENUM -> this.reading(config) == this.reading(DEFAULTS);
      };
   }

   public boolean sameValue(LanternConfig a, LanternConfig b) {
      return switch (this.kind) {
         case FLOAT, INT -> Float.compare(this.numberGetter.get(a), this.numberGetter.get(b)) == 0;
         case BOOLEAN -> this.booleanGetter.get(a) == this.booleanGetter.get(b);
         case ENUM -> this.enumGetter.apply(a) == this.enumGetter.apply(b);
      };
   }

   @Override
   public String toString() {
      return this.id;
   }

   private void requireNumeric() {
      if (!this.isNumeric()) {
         throw new IllegalStateException(this.id + " is " + this.kind + ", not a number");
      }
   }

   private void requireKind(ConfigField.Kind expected) {
      if (this.kind != expected) {
         throw new IllegalStateException(this.id + " is " + this.kind + ", not " + expected);
      }
   }

   @FunctionalInterface
   public interface BooleanGetter {
      boolean get(LanternConfig var1);
   }

   @FunctionalInterface
   public interface BooleanSetter {
      void set(LanternConfig var1, boolean var2);
   }

   public enum Gate {
      NONE,
      PHYSICS,
      PASS_THROUGH,
      DEBUG_OVERLAY;
   }

   public enum Kind {
      FLOAT,
      INT,
      BOOLEAN,
      ENUM;
   }

   @FunctionalInterface
   public interface NumberGetter {
      float get(LanternConfig var1);
   }

   @FunctionalInterface
   public interface NumberSetter {
      void set(LanternConfig var1, float var2);
   }
}
