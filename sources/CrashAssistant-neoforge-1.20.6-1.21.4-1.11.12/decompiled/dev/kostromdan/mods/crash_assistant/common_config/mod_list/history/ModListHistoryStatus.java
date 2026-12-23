package dev.kostromdan.mods.crash_assistant.common_config.mod_list.history;

public enum ModListHistoryStatus {
   STARTED,
   TITLE_SCREEN,
   JOINED,
   CRASHED_DURING_GAMEPLAY,
   CLOSED_WITHOUT_CRASH,
   CLOSED_WITHOUT_CRASH_AFTER_TITLE_SCREEN,
   CLOSED_WITHOUT_CRASH_AFTER_JOIN;

   public boolean isClosedWithoutCrash() {
      return this == CLOSED_WITHOUT_CRASH || this == CLOSED_WITHOUT_CRASH_AFTER_TITLE_SCREEN || this == CLOSED_WITHOUT_CRASH_AFTER_JOIN;
   }

   public boolean reachedTitleScreen() {
      return this == TITLE_SCREEN || this == CLOSED_WITHOUT_CRASH_AFTER_TITLE_SCREEN || this == CLOSED_WITHOUT_CRASH_AFTER_JOIN;
   }

   public boolean reachedJoinedWorld() {
      return this == JOINED || this == CRASHED_DURING_GAMEPLAY || this == CLOSED_WITHOUT_CRASH_AFTER_JOIN;
   }
}
