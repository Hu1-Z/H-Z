package fi.dy.masa.malilib.util.restrictions;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class UsageRestriction<TYPE> {
   protected UsageRestriction.ListType type = UsageRestriction.ListType.NONE;
   protected final HashSet<TYPE> blackList = new HashSet<>();
   protected final HashSet<TYPE> whiteList = new HashSet<>();

   public void setListType(UsageRestriction.ListType type) {
      this.type = type;
   }

   public UsageRestriction.ListType getListType() {
      return this.type;
   }

   public void setListContents(List<String> namesBlacklist, List<String> namesWhitelist) {
      this.setValuesForList(UsageRestriction.ListType.BLACKLIST, namesBlacklist);
      this.setValuesForList(UsageRestriction.ListType.WHITELIST, namesWhitelist);
   }

   public Set<TYPE> getListForType(UsageRestriction.ListType type) {
      return type == UsageRestriction.ListType.WHITELIST ? this.whiteList : this.blackList;
   }

   public void setValuesForList(UsageRestriction.ListType type, List<String> names) {
      Set<TYPE> set = this.getListForType(type);
      set.clear();
      this.setValuesForList(set, names);
   }

   protected abstract void setValuesForList(Set<TYPE> var1, List<String> var2);

   public boolean isAllowed(TYPE value) {
      if (this.type == UsageRestriction.ListType.BLACKLIST) {
         return !this.blackList.contains(value);
      } else {
         return this.type == UsageRestriction.ListType.WHITELIST ? this.whiteList.contains(value) : true;
      }
   }

   public enum ListType implements IConfigOptionListEntry {
      NONE("none", "malilib.label.list_type.none"),
      BLACKLIST("blacklist", "malilib.label.list_type.blacklist"),
      WHITELIST("whitelist", "malilib.label.list_type.whitelist");

      private final String configString;
      private final String translationKey;

      ListType(String configString, String translationKey) {
         this.configString = configString;
         this.translationKey = translationKey;
      }

      @Override
      public String getStringValue() {
         return this.configString;
      }

      @Override
      public String getDisplayName() {
         return StringUtils.translate(this.translationKey);
      }

      @Override
      public IConfigOptionListEntry cycle(boolean forward) {
         int id = this.ordinal();
         if (forward) {
            if (++id >= values().length) {
               id = 0;
            }
         } else if (--id < 0) {
            id = values().length - 1;
         }

         return values()[id % values().length];
      }

      public UsageRestriction.ListType fromString(String name) {
         return fromStringStatic(name);
      }

      public static UsageRestriction.ListType fromStringStatic(String name) {
         for (UsageRestriction.ListType mode : values()) {
            if (mode.configString.equalsIgnoreCase(name)) {
               return mode;
            }
         }

         return NONE;
      }
   }
}
