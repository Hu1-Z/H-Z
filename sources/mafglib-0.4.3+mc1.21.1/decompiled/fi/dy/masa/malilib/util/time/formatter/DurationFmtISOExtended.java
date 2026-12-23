package fi.dy.masa.malilib.util.time.formatter;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.time.DurationFormat;
import javax.annotation.Nullable;
import org.apache.commons.lang3.time.DurationFormatUtils;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class DurationFmtISOExtended extends DurationFmt {
   private final String defaultFormat = "'P'yyyy'Y'M'M'd'DT'H'H'm'M's.SSS'S'";

   public DurationFmtISOExtended(DurationFormat fmt) {
      super(fmt);
      this.formatString = this.defaultFormat;
   }

   @Override
   public String format(long duration, @Nullable String fmt) {
      if (fmt != null && !fmt.isEmpty()) {
         try {
            return DurationFormatUtils.formatDuration(duration, fmt, true);
         } catch (Exception err) {
            MaLiLib.LOGGER.error("format(): {}", StringUtils.translate("malilib.gui.label.duration_format.error.invalid_format", err.getMessage()));
         }
      }

      return DurationFormatUtils.formatDuration(duration, this.defaultFormat, true);
   }
}
