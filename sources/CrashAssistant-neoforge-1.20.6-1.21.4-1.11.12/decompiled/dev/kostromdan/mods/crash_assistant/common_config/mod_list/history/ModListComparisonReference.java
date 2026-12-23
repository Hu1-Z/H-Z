package dev.kostromdan.mods.crash_assistant.common_config.mod_list.history;

public final class ModListComparisonReference {
   private final ModListHistoryRecord record;
   private final ModListComparisonReference.Kind kind;

   public ModListComparisonReference(ModListHistoryRecord record, ModListComparisonReference.Kind kind) {
      if (record != null && kind != null) {
         this.record = record;
         this.kind = kind;
      } else {
         throw new IllegalArgumentException("record and kind are required");
      }
   }

   public ModListHistoryRecord getRecord() {
      return this.record;
   }

   public ModListComparisonReference.Kind getKind() {
      return this.kind;
   }

   public enum Kind {
      TITLE_SCREEN,
      JOINED,
      LEGACY_SNAPSHOT;
   }
}
