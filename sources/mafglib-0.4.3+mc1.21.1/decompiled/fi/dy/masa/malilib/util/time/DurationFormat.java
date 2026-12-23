package fi.dy.masa.malilib.util.time;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.time.formatter.DurationFmt;
import javax.annotation.Nullable;

public enum DurationFormat implements IConfigOptionListEntry {
   REGULAR("regular", DurationFmtType.REGULAR, "malilib.gui.label.duration_format.regular"),
   PRETTY("pretty", DurationFmtType.PRETTY, "malilib.gui.label.duration_format.pretty"),
   ISO_EXTENDED("iso_extended", DurationFmtType.ISO_EXTENDED, "malilib.gui.label.duration_format.iso_extended"),
   FORMATTED("formatted", DurationFmtType.FORMATTED, "malilib.gui.label.duration_format.formatted");

   public static final ImmutableList<DurationFormat> VALUES = ImmutableList.copyOf(values());
   final String configString;
   final DurationFmtType<?> type;
   private final String translationKey;

   DurationFormat(String name, DurationFmtType<?> type, String translationKey) {
      this.configString = name;
      this.type = type;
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

   public DurationFmtType<?> getType() {
      return this.type;
   }

   @Nullable
   private DurationFmt init() {
      return this.type.init(this);
   }

   public String format(long duration) {
      return this.format(duration, null);
   }

   public String format(long duration, @Nullable String fmt) {
      DurationFmt formatter = this.init();
      if (formatter != null) {
         return duration < 1L ? StringUtils.translate("malilib.gui.label.duration_format.error.invalid", duration) : formatter.format(duration, fmt);
      } else {
         return "";
      }
   }

   public String getFormatString() {
      DurationFmt formatter = this.init();
      return formatter != null ? formatter.getFormatString() : "";
   }

   @Nullable
   public DurationFormat fromString(String value) {
      return fromStringStatic(value);
   }

   public static DurationFormat fromStringStatic(String value) {
      UnmodifiableIterator var1 = VALUES.iterator();

      while (var1.hasNext()) {
         DurationFormat val = (DurationFormat)var1.next();
         if (value.compareToIgnoreCase(val.getStringValue()) == 0) {
            return val;
         }
      }

      return null;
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

   @Override
   public String toString() {
      return this.getStringValue();
   }
}
