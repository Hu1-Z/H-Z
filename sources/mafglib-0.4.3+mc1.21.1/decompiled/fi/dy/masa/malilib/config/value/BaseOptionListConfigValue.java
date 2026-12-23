package fi.dy.masa.malilib.config.value;

import fi.dy.masa.malilib.util.StringUtils;
import java.util.List;
import javax.annotation.Nullable;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class BaseOptionListConfigValue implements OptionListConfigValue {
   protected final String name;
   protected final String translationKey;

   public BaseOptionListConfigValue(String name, String translationKey) {
      this.name = name;
      this.translationKey = translationKey;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public String getDisplayName() {
      return StringUtils.translate(this.translationKey);
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static <T extends OptionListConfigValue> T findValueByName(String name, List<T> values) {
      return findValueByName(name, values, values.get(0));
   }

   public static <T extends OptionListConfigValue> T findValueByName(String name, List<T> values, @Nullable T fallback) {
      for (T val : values) {
         if (val.getName().equalsIgnoreCase(name)) {
            return val;
         }
      }

      return fallback;
   }
}
