package fi.dy.masa.malilib.config;

import com.google.gson.JsonElement;
import java.util.Locale;
import javax.annotation.Nullable;

public interface IConfigBase {
   ConfigType getType();

   String getName();

   default String getLowerName() {
      return this.getName().toLowerCase(Locale.ROOT);
   }

   default String getCleanName() {
      String result = this.getName();
      if (result.contains(".")) {
         result = result.replace('.', '_');
      }

      return result;
   }

   @Nullable
   String getComment();

   default String getPrettyName() {
      return this.getName();
   }

   default String getConfigGuiDisplayName() {
      return this.getTranslatedName();
   }

   String getTranslatedName();

   void setPrettyName(String var1);

   void setTranslatedName(String var1);

   void setComment(String var1);

   void setValueFromJsonElement(JsonElement var1);

   JsonElement getAsJsonElement();
}
