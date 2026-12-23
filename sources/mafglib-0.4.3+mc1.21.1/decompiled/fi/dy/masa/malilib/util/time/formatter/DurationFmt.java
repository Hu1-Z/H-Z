package fi.dy.masa.malilib.util.time.formatter;

import fi.dy.masa.malilib.util.time.DurationFormat;
import javax.annotation.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public abstract class DurationFmt {
   protected DurationFormat type;
   protected String formatString = "";

   public DurationFmt(DurationFormat fmt) {
      this.type = fmt;
   }

   public DurationFormat getType() {
      return this.type;
   }

   public String format(long duration) {
      return this.format(duration, null);
   }

   public String format(long duration, @Nullable String fmt) {
      return "";
   }

   public String getFormatString() {
      return this.formatString;
   }
}
