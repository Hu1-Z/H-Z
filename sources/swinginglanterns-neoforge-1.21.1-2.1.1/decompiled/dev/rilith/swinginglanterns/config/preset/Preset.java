package dev.rilith.swinginglanterns.config.preset;

import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Preset {
   private final String familyId;
   private final String id;
   private final int pips;
   private final List<Preset.Setting> declared;
   private final List<Preset.Setting> settings;

   Preset(String familyId, String id, int pips, List<Preset.Setting> declared) {
      this.familyId = familyId;
      this.id = id;
      this.pips = pips;
      this.declared = List.copyOf(declared);
      List<Preset.Setting> compiledIn = new ArrayList<>();

      for (Preset.Setting setting : this.declared) {
         if (setting.field().compiledIn()) {
            compiledIn.add(setting);
         }
      }

      this.settings = List.copyOf(compiledIn);
   }

   public String id() {
      return this.id;
   }

   public String familyId() {
      return this.familyId;
   }

   public String langKey() {
      return "preset.swinginglanterns." + this.familyId + "." + this.id;
   }

   public String descriptionKey() {
      return this.langKey() + ".desc";
   }

   public int pips() {
      return this.pips;
   }

   public List<Preset.Setting> settings() {
      return this.settings;
   }

   public List<Preset.Setting> declaredSettings() {
      return this.declared;
   }

   public Preset.Setting setting(ConfigField field) {
      for (Preset.Setting setting : this.settings) {
         if (setting.field() == field) {
            return setting;
         }
      }

      return null;
   }

   public void applyTo(LanternConfig config) {
      for (Preset.Setting setting : this.settings) {
         setting.applyTo(config);
      }
   }

   public boolean matches(LanternConfig config) {
      for (int i = 0; i < this.settings.size(); i++) {
         if (!this.settings.get(i).matches(config)) {
            return false;
         }
      }

      return true;
   }

   public int differenceCount(LanternConfig config) {
      int count = 0;

      for (int i = 0; i < this.settings.size(); i++) {
         if (!this.settings.get(i).matches(config)) {
            count++;
         }
      }

      return count;
   }

   @Override
   public String toString() {
      return this.familyId + "." + this.id;
   }

   public record Setting(ConfigField field, float number, Enum<?> choice) {
      public Setting(ConfigField field, float number, Enum<?> choice) {
         Objects.requireNonNull(field);
         if (field.isSwitch()) {
            throw new IllegalArgumentException("A preset never sets a switch: " + field.id());
         }

         if (field.isNumeric()) {
            if (Float.isNaN(number) || choice != null) {
               throw new IllegalArgumentException("A number is needed for " + field.id());
            }
         } else if (!field.enumType().isInstance(choice)) {
            throw new IllegalArgumentException(field.id() + " takes a " + field.enumType().getSimpleName() + ", not " + choice);
         }

         this.field = field;
         this.number = number;
         this.choice = choice;
      }

      static Preset.Setting of(ConfigField field, float number) {
         return new Preset.Setting(field, number, null);
      }

      static Preset.Setting of(ConfigField field, Enum<?> choice) {
         return new Preset.Setting(field, Float.NaN, choice);
      }

      public boolean matches(LanternConfig config) {
         return this.field.isNumeric() ? this.field.matches(config, this.number) : this.field.getEnum(config) == this.choice;
      }

      public void applyTo(LanternConfig config) {
         if (this.field.isNumeric()) {
            this.field.setNumber(config, this.number);
         } else {
            this.field.setEnum(config, this.choice);
         }
      }
   }
}
