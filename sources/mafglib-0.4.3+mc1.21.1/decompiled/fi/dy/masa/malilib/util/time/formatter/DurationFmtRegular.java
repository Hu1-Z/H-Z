package fi.dy.masa.malilib.util.time.formatter;

import fi.dy.masa.malilib.util.time.DurationFormat;
import javax.annotation.Nullable;
import org.apache.commons.lang3.time.DurationFormatUtils;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class DurationFmtRegular extends DurationFmt {
   public DurationFmtRegular(DurationFormat fmt) {
      super(fmt);
      this.formatString = "HH:mm:ss.SSS";
   }

   @Override
   public String format(long duration, @Nullable String fmt) {
      return DurationFormatUtils.formatDurationHMS(duration);
   }
}
