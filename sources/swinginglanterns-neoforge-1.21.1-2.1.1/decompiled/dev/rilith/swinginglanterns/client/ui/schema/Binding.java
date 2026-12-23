package dev.rilith.swinginglanterns.client.ui.schema;

import dev.rilith.swinginglanterns.config.AddonSettings;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;

public interface Binding {
   String id();

   String langId();

   Binding.Kind kind();

   ConfigField field();

   String addonTypeId();

   float getNumber();

   void setNumber(float var1);

   float snap(float var1);

   float min();

   float max();

   float step();

   float defaultNumber();

   boolean getBoolean();

   void setBoolean(boolean var1);

   boolean defaultBoolean();

   Enum<?> getChoice();

   void setChoice(Enum<?> var1);

   List<Enum<?>> choices();

   Enum<?> defaultChoice();

   boolean isDefault();

   void resetToDefault();

   boolean sameValue(Binding.Snapshot var1, Binding.Snapshot var2);

   boolean differsFrom(Binding.Snapshot var1);

   enum Kind {
      NUMBER,
      TOGGLE,
      CHOICE;
   }

   record Snapshot(LanternConfig config, Map<String, AddonSettings.Entry> addons) {
      public Snapshot {
         Objects.requireNonNull(config, "config");
         Objects.requireNonNull(addons, "addons");
      }

      public static Binding.Snapshot capture() {
         return new Binding.Snapshot(ConfigBinding.config().copy(), AddonSettings.snapshot());
      }

      public AddonSettings.Entry entry(String typeId) {
         return entry(this.addons, typeId);
      }

      public boolean contentEquals(Binding.Snapshot other) {
         return other != null && this.config.contentEquals(other.config) && sameAddons(this.addons, other.addons);
      }

      public static AddonSettings.Entry entry(Map<String, AddonSettings.Entry> addons, String typeId) {
         AddonSettings.Entry entry = addons.get(typeId);
         return entry != null ? entry : AddonSettings.Entry.DEFAULT;
      }

      public static boolean sameAddons(Map<String, AddonSettings.Entry> a, Map<String, AddonSettings.Entry> b) {
         return a == b || addonDifferences(a, b) == 0;
      }

      public static int addonDifferences(Map<String, AddonSettings.Entry> a, Map<String, AddonSettings.Entry> b) {
         if (a == b) {
            return 0;
         }

         int count = 0;

         for (Entry<String, AddonSettings.Entry> type : a.entrySet()) {
            count += differences(type.getValue(), entry(b, type.getKey()));
         }

         for (Entry<String, AddonSettings.Entry> type : b.entrySet()) {
            if (!a.containsKey(type.getKey())) {
               count += differences(AddonSettings.Entry.DEFAULT, type.getValue());
            }
         }

         return count;
      }

      private static int differences(AddonSettings.Entry a, AddonSettings.Entry b) {
         int count = 0;
         if (a.enabled() != b.enabled()) {
            count++;
         }

         if (a.windPercent() != b.windPercent()) {
            count++;
         }

         if (a.pushPercent() != b.pushPercent()) {
            count++;
         }

         if (a.playerPassThrough() != b.playerPassThrough()) {
            count++;
         }

         return count;
      }
   }
}
