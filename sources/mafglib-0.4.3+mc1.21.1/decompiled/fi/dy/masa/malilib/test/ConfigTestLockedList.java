package fi.dy.masa.malilib.test;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import fi.dy.masa.malilib.config.IConfigLockedListEntry;
import fi.dy.masa.malilib.config.IConfigLockedListType;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class ConfigTestLockedList implements IConfigLockedListType {
   public static final ConfigTestLockedList INSTANCE = new ConfigTestLockedList();
   public ImmutableList<ConfigTestLockedList.Entry> VALUES = ImmutableList.copyOf(ConfigTestLockedList.Entry.values());

   @Override
   public ImmutableList<IConfigLockedListEntry> getDefaultEntries() {
      Builder<IConfigLockedListEntry> list = ImmutableList.builder();
      this.VALUES.forEach(list::add);
      return list.build();
   }

   @Nullable
   @Override
   public IConfigLockedListEntry fromString(String element) {
      return ConfigTestLockedList.Entry.fromString(element);
   }

   public enum Entry implements IConfigLockedListEntry {
      TEST1("test1", "test1"),
      TEST2("test2", "test2"),
      TEST3("test3", "test3"),
      TEST4("test4", "test4");

      private final String configKey;
      private final String translationKey;

      Entry(String configKey, String translationKey) {
         this.configKey = configKey;
         this.translationKey = "malilib.gui.label.locked_test." + translationKey;
      }

      @Override
      public String getStringValue() {
         return this.configKey;
      }

      @Override
      public String getDisplayName() {
         return StringUtils.getTranslatedOrFallback(this.translationKey, this.configKey);
      }

      @Nullable
      public static ConfigTestLockedList.Entry fromString(String key) {
         for (ConfigTestLockedList.Entry entry : values()) {
            if (entry.configKey.equalsIgnoreCase(key)) {
               return entry;
            }

            if (entry.translationKey.equalsIgnoreCase(key)) {
               return entry;
            }

            if (StringUtils.hasTranslation(entry.translationKey) && StringUtils.translate(entry.translationKey).equalsIgnoreCase(key)) {
               return entry;
            }
         }

         return null;
      }
   }
}
