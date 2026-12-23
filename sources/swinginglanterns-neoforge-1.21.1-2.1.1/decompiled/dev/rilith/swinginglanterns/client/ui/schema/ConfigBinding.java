package dev.rilith.swinginglanterns.client.ui.schema;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ConfigBinding implements Binding {
   private static final LanternConfig UNLOADED = new LanternConfig();
   private static final Map<ConfigField, ConfigBinding> BY_FIELD = new IdentityHashMap<>();
   private final ConfigField field;
   private final Binding.Kind kind;
   private final Enum<?> offValue;
   private final Enum<?> onValue;

   private ConfigBinding(ConfigField field) {
      this.field = field;

      this.kind = switch (field.kind()) {
         case FLOAT, INT -> Binding.Kind.NUMBER;
         case BOOLEAN -> Binding.Kind.TOGGLE;
         case ENUM -> field.isSwitch() ? Binding.Kind.TOGGLE : Binding.Kind.CHOICE;
      };
      if (this.kind == Binding.Kind.TOGGLE && field.kind() == ConfigField.Kind.ENUM) {
         this.offValue = offValueOf(field);
         this.onValue = field.reading(UNLOADED);
         if (this.onValue == this.offValue) {
            throw new IllegalStateException(field.id() + " defaults to its own Off value, so its toggle could never be On");
         }
      } else {
         this.offValue = null;
         this.onValue = null;
      }
   }

   public static synchronized ConfigBinding of(ConfigField field) {
      return BY_FIELD.computeIfAbsent(Objects.requireNonNull(field, "field"), ConfigBinding::new);
   }

   public static LanternConfig config() {
      LanternConfig config = SwingingLanterns.CONFIG;
      return config != null ? config : UNLOADED;
   }

   private static LanternConfig target() {
      return SwingingLanterns.CONFIG;
   }

   private static Enum<?> offValueOf(ConfigField field) {
      List<Enum<?>> choices = field.choices();

      for (Enum<?> choice : choices) {
         if ("OFF".equals(choice.name())) {
            return choice;
         }
      }

      return choices.get(0);
   }

   @Override
   public String id() {
      return this.field.id();
   }

   @Override
   public String langId() {
      return this.field.id();
   }

   @Override
   public Binding.Kind kind() {
      return this.kind;
   }

   @Override
   public ConfigField field() {
      return this.field;
   }

   @Override
   public String addonTypeId() {
      return null;
   }

   @Override
   public float getNumber() {
      return this.field.getNumber(config());
   }

   @Override
   public void setNumber(float value) {
      LanternConfig config = target();
      if (config != null) {
         this.field.setNumber(config, value);
      }
   }

   @Override
   public float snap(float value) {
      return this.field.snap(value);
   }

   @Override
   public float min() {
      return this.field.min();
   }

   @Override
   public float max() {
      return this.field.max();
   }

   @Override
   public float step() {
      return this.field.step();
   }

   @Override
   public float defaultNumber() {
      return this.field.defaultNumber();
   }

   @Override
   public boolean getBoolean() {
      return this.readBoolean(config());
   }

   private boolean readBoolean(LanternConfig config) {
      this.requireKind(Binding.Kind.TOGGLE);
      return this.offValue != null ? this.field.reading(config) != this.offValue : this.field.getBoolean(config);
   }

   @Override
   public void setBoolean(boolean on) {
      this.requireKind(Binding.Kind.TOGGLE);
      LanternConfig config = target();
      if (config != null) {
         if (this.offValue == null) {
            this.field.setBoolean(config, on);
         } else if (on != this.readBoolean(config)) {
            this.field.setEnum(config, on ? this.onValue : this.offValue);
         }
      }
   }

   @Override
   public boolean defaultBoolean() {
      this.requireKind(Binding.Kind.TOGGLE);
      return this.offValue != null ? this.field.reading(UNLOADED) != this.offValue : this.field.defaultBoolean();
   }

   @Override
   public Enum<?> getChoice() {
      this.requireKind(Binding.Kind.CHOICE);
      return this.field.getEnum(config());
   }

   @Override
   public void setChoice(Enum<?> value) {
      this.requireKind(Binding.Kind.CHOICE);
      LanternConfig config = target();
      if (config != null) {
         this.field.setEnum(config, value);
      }
   }

   @Override
   public List<Enum<?>> choices() {
      this.requireKind(Binding.Kind.CHOICE);
      return this.field.choices();
   }

   @Override
   public Enum<?> defaultChoice() {
      this.requireKind(Binding.Kind.CHOICE);
      return this.field.defaultEnum();
   }

   @Override
   public boolean isDefault() {
      return this.field.matchesDefault(config());
   }

   @Override
   public void resetToDefault() {
      LanternConfig config = target();
      if (config != null) {
         this.field.resetToDefault(config);
      }
   }

   @Override
   public boolean sameValue(Binding.Snapshot a, Binding.Snapshot b) {
      return this.field.sameValue(a.config(), b.config());
   }

   @Override
   public boolean differsFrom(Binding.Snapshot snapshot) {
      return !this.field.sameValue(config(), snapshot.config());
   }

   @Override
   public String toString() {
      return this.field.id();
   }

   private void requireKind(Binding.Kind expected) {
      if (this.kind != expected) {
         throw new IllegalStateException(this.field.id() + " is bound as " + this.kind + ", not " + expected);
      }
   }
}
