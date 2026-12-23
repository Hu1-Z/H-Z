package dev.rilith.swinginglanterns.config.preset;

import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import dev.rilith.swinginglanterns.config.option.ConfigFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class PresetFamily {
   public static final String LANG_PREFIX = "preset.swinginglanterns.";
   private final String id;
   private final boolean physicsOnly;
   private final List<Preset> presets;
   private final Preset defaultPreset;
   private final List<ConfigField> fields;
   private final Map<Preset, PresetMatch> exactMatches = new IdentityHashMap<>();

   private PresetFamily(String id, boolean physicsOnly, List<Preset> presets, Preset defaultPreset, List<ConfigField> fields) {
      this.id = id;
      this.physicsOnly = physicsOnly;
      this.presets = List.copyOf(presets);
      this.defaultPreset = defaultPreset;
      this.fields = List.copyOf(fields);

      for (Preset preset : this.presets) {
         this.exactMatches.put(preset, new PresetMatch(this, preset, true, List.of()));
      }
   }

   static PresetFamily.Builder builder(String id) {
      return new PresetFamily.Builder(id);
   }

   public String id() {
      return this.id;
   }

   public String langKey() {
      return "preset.swinginglanterns." + this.id;
   }

   public boolean physicsOnly() {
      return this.physicsOnly;
   }

   public boolean compiledIn() {
      if (this.physicsOnly) {
      }

      return true;
   }

   public List<Preset> presets() {
      return this.presets;
   }

   public Preset defaultPreset() {
      return this.defaultPreset;
   }

   public Preset preset(String presetId) {
      for (Preset preset : this.presets) {
         if (preset.id().equals(presetId)) {
            return preset;
         }
      }

      return null;
   }

   public List<ConfigField> fields() {
      return this.fields;
   }

   public Preset selected(LanternConfig config) {
      for (int i = 0; i < this.presets.size(); i++) {
         if (this.presets.get(i).matches(config)) {
            return this.presets.get(i);
         }
      }

      return null;
   }

   public Preset nearest(LanternConfig config) {
      Preset best = null;
      int bestCount = Integer.MAX_VALUE;

      for (int i = 0; i < this.presets.size(); i++) {
         Preset preset = this.presets.get(i);
         int count = preset.differenceCount(config);
         if (count < bestCount || count == bestCount && preset == this.defaultPreset) {
            best = preset;
            bestCount = count;
         }
      }

      return best;
   }

   public PresetMatch match(LanternConfig config) {
      Preset exact = this.selected(config);
      if (exact != null) {
         return this.exactMatches.get(exact);
      }

      Preset base = this.nearest(config);
      List<Preset.Setting> differences = new ArrayList<>();

      for (Preset.Setting setting : base.settings()) {
         if (!setting.matches(config)) {
            differences.add(setting);
         }
      }

      return new PresetMatch(this, base, false, differences);
   }

   @Override
   public String toString() {
      return this.id;
   }

   static final class Builder {
      private final String id;
      private boolean physicsOnly;
      private String[] presetIds = new String[0];
      private int[] pips = new int[0];
      private String defaultId;
      private final List<ConfigField> rowFields = new ArrayList<>();
      private final List<List<Preset.Setting>> columns = new ArrayList<>();

      private Builder(String id) {
         this.id = id;
      }

      PresetFamily.Builder presets(String... ids) {
         this.presetIds = (String[])ids.clone();
         this.columns.clear();

         for (int i = 0; i < ids.length; i++) {
            this.columns.add(new ArrayList<>());
         }

         return this;
      }

      PresetFamily.Builder pips(int... values) {
         this.requireColumns(values.length);
         this.pips = (int[])values.clone();
         return this;
      }

      PresetFamily.Builder defaultPreset(String presetId) {
         this.defaultId = presetId;
         return this;
      }

      PresetFamily.Builder physicsOnly() {
         this.physicsOnly = true;
         return this;
      }

      PresetFamily.Builder row(ConfigField field, float... values) {
         this.addRow(field, values.length);

         for (int i = 0; i < values.length; i++) {
            if (!Float.isNaN(values[i])) {
               this.columns.get(i).add(Preset.Setting.of(field, values[i]));
            }
         }

         return this;
      }

      PresetFamily.Builder row(ConfigField field, Enum<?>... values) {
         this.addRow(field, values.length);

         for (int i = 0; i < values.length; i++) {
            if (values[i] != null) {
               this.columns.get(i).add(Preset.Setting.of(field, values[i]));
            }
         }

         return this;
      }

      PresetFamily build() {
         this.requireColumns(this.pips.length);
         Comparator<Preset.Setting> schemaOrder = Comparator.comparingInt(setting -> schemaIndex(setting.field()));
         List<Preset> presets = new ArrayList<>();
         Preset defaultPreset = null;

         for (int i = 0; i < this.presetIds.length; i++) {
            List<Preset.Setting> settings = new ArrayList<>(this.columns.get(i));
            settings.sort(schemaOrder);
            Preset preset = new Preset(this.id, this.presetIds[i], this.pips[i], settings);
            if (presets.stream().anyMatch(other -> other.id().equals(preset.id()))) {
               throw new IllegalStateException("Two presets in " + this.id + " share the id " + preset.id());
            }

            presets.add(preset);
            if (preset.id().equals(this.defaultId)) {
               defaultPreset = preset;
            }
         }

         if (defaultPreset == null) {
            throw new IllegalStateException("The default preset of " + this.id + " is not one of its presets: " + this.defaultId);
         }

         List<ConfigField> fields = new ArrayList<>(this.rowFields);
         fields.sort(Comparator.comparingInt(PresetFamily.Builder::schemaIndex));
         return new PresetFamily(this.id, this.physicsOnly, presets, defaultPreset, fields);
      }

      private void addRow(ConfigField field, int length) {
         this.requireColumns(length);
         if (this.rowFields.contains(field)) {
            throw new IllegalStateException(field.id() + " has two rows in " + this.id);
         }

         this.rowFields.add(field);
      }

      private void requireColumns(int length) {
         if (this.presetIds.length == 0 || length != this.presetIds.length) {
            throw new IllegalStateException(this.id + " has " + this.presetIds.length + " presets, given " + length + " values");
         }
      }

      private static int schemaIndex(ConfigField field) {
         int index = ConfigFields.order(field);
         return index < 0 ? Integer.MAX_VALUE : index;
      }
   }
}
