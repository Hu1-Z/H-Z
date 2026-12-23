package com.tacz.guns.api.item.gun;

import com.google.gson.annotations.SerializedName;
import java.util.Locale;
import javax.annotation.Nullable;

public enum FireMode {
   @SerializedName("auto")
   AUTO,
   @SerializedName("semi")
   SEMI,
   @SerializedName("burst")
   BURST,
   @SerializedName("unknown")
   UNKNOWN;

   public static FireMode fromName(@Nullable String name) {
      if (name == null) {
         return UNKNOWN;
      }

      String n = name.toUpperCase(Locale.ENGLISH);

      return switch (n) {
         case "AUTO" -> AUTO;
         case "SEMI" -> SEMI;
         case "BURST" -> BURST;
         default -> UNKNOWN;
      };
   }
}
