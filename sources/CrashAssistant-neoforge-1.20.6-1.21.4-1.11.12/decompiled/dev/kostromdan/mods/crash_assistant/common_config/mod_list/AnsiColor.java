package dev.kostromdan.mods.crash_assistant.common_config.mod_list;

public enum AnsiColor {
   RED("\u001b[2;31m"),
   GREEN("\u001b[2;32m"),
   BLUE("\u001b[2;34m");

   private final String colorPrefix;
   public static final String postfix = "\u001b[0m";

   AnsiColor(String colorPrefix) {
      this.colorPrefix = colorPrefix;
   }

   public String getColorPrefix() {
      return this.colorPrefix;
   }
}
