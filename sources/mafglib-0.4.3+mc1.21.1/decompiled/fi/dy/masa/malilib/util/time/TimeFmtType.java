package fi.dy.masa.malilib.util.time;

import fi.dy.masa.malilib.util.time.formatter.TimeFmt;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtDateAmPm;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtDateOnly;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtDayAmPm;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtFormatted;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtISOLocal;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtISOOffset;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtRFC1123;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtRegular;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtTimeAmPm;
import fi.dy.masa.malilib.util.time.formatter.TimeFmtTimeOnly;
import javax.annotation.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class TimeFmtType<T extends TimeFmt> {
   public static final TimeFmtType<TimeFmtRegular> REGULAR = create(TimeFmtRegular::new, TimeFormat.REGULAR);
   public static final TimeFmtType<TimeFmtISOLocal> ISO_LOCAL = create(TimeFmtISOLocal::new, TimeFormat.ISO_LOCAL);
   public static final TimeFmtType<TimeFmtISOOffset> ISO_OFFSET = create(TimeFmtISOOffset::new, TimeFormat.ISO_OFFSET);
   public static final TimeFmtType<TimeFmtFormatted> FORMATTED = create(TimeFmtFormatted::new, TimeFormat.FORMATTED);
   public static final TimeFmtType<TimeFmtRFC1123> RFC1123 = create(TimeFmtRFC1123::new, TimeFormat.RFC1123);
   public static final TimeFmtType<TimeFmtTimeOnly> TIME_ONLY = create(TimeFmtTimeOnly::new, TimeFormat.TIME_ONLY);
   public static final TimeFmtType<TimeFmtTimeAmPm> TIME_AM_PM = create(TimeFmtTimeAmPm::new, TimeFormat.TIME_AM_PM);
   public static final TimeFmtType<TimeFmtDayAmPm> DAY_AM_PM = create(TimeFmtDayAmPm::new, TimeFormat.DAY_AM_PM);
   public static final TimeFmtType<TimeFmtDateAmPm> DATE_AM_PM = create(TimeFmtDateAmPm::new, TimeFormat.DATE_AM_PM);
   public static final TimeFmtType<TimeFmtDateOnly> DATE_ONLY = create(TimeFmtDateOnly::new, TimeFormat.DATE_ONLY);
   private final TimeFmtType.TimeFactory<? extends T> factory;
   private final TimeFormat timeFmt;

   private static <T extends TimeFmt> TimeFmtType<T> create(TimeFmtType.TimeFactory<? extends T> factory, TimeFormat timeFmt) {
      return new TimeFmtType<>(factory, timeFmt);
   }

   private TimeFmtType(TimeFmtType.TimeFactory<? extends T> factory, TimeFormat timeFmt) {
      this.timeFmt = timeFmt;
      this.factory = factory;
   }

   @Nullable
   public T init(TimeFormat fmt) {
      return (T)this.factory.create(fmt);
   }

   public TimeFormat getFmt() {
      return this.timeFmt;
   }

   @FunctionalInterface
   interface TimeFactory<T extends TimeFmt> {
      T create(TimeFormat var1);
   }
}
