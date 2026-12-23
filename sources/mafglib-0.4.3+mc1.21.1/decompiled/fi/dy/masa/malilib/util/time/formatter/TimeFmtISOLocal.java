package fi.dy.masa.malilib.util.time.formatter;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.time.TimeFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class TimeFmtISOLocal extends TimeFmt {
   private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

   public TimeFmtISOLocal(TimeFormat fmt) {
      super(fmt);
      this.formatString = "yyyy-MM-ddTHH:mm:ss.n";
   }

   @Override
   public String formatTo(long time, @Nullable String fmt) {
      return this.formatter.format(ZonedDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault()));
   }

   @Override
   public long formatFrom(@Nonnull String formatted, @Nullable String fmt) {
      LocalDateTime dateTime;
      try {
         dateTime = LocalDateTime.parse(formatted, this.formatter);
      } catch (Exception err) {
         MaLiLib.LOGGER.error("fromFormat(): {}", StringUtils.translate("malilib.gui.label.time_format.error.invalid_format", err.getMessage()));
         return 0L;
      }

      return dateTime.toInstant(ZoneOffset.UTC).toEpochMilli();
   }

   @Override
   public String formatNow(@Nullable String fmt) {
      return this.formatter.format(ZonedDateTime.now());
   }
}
