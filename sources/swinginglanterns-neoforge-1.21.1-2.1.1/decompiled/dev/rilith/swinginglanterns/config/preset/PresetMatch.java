package dev.rilith.swinginglanterns.config.preset;

import java.util.List;

public final class PresetMatch {
   private final PresetFamily family;
   private final Preset preset;
   private final boolean exact;
   private final List<Preset.Setting> differences;

   PresetMatch(PresetFamily family, Preset preset, boolean exact, List<Preset.Setting> differences) {
      this.family = family;
      this.preset = preset;
      this.exact = exact;
      this.differences = List.copyOf(differences);
   }

   public PresetFamily family() {
      return this.family;
   }

   public boolean exact() {
      return this.exact;
   }

   public boolean custom() {
      return !this.exact;
   }

   public Preset selected() {
      return this.exact ? this.preset : null;
   }

   public Preset base() {
      return this.preset;
   }

   public List<Preset.Setting> differences() {
      return this.differences;
   }

   public int changeCount() {
      return this.differences.size();
   }

   @Override
   public String toString() {
      return this.exact ? this.family.id() + ": " + this.preset.id() : this.family.id() + ": custom, " + this.preset.id() + " + " + this.differences.size();
   }
}
