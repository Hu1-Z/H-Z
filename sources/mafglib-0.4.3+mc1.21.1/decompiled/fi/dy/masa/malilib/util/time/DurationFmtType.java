package fi.dy.masa.malilib.util.time;

import fi.dy.masa.malilib.util.time.formatter.DurationFmt;
import fi.dy.masa.malilib.util.time.formatter.DurationFmtFormatted;
import fi.dy.masa.malilib.util.time.formatter.DurationFmtISOExtended;
import fi.dy.masa.malilib.util.time.formatter.DurationFmtPretty;
import fi.dy.masa.malilib.util.time.formatter.DurationFmtRegular;
import javax.annotation.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class DurationFmtType<T extends DurationFmt> {
   public static final DurationFmtType<DurationFmtRegular> REGULAR = create(DurationFmtRegular::new, DurationFormat.REGULAR);
   public static final DurationFmtType<DurationFmtPretty> PRETTY = create(DurationFmtPretty::new, DurationFormat.PRETTY);
   public static final DurationFmtType<DurationFmtISOExtended> ISO_EXTENDED = create(DurationFmtISOExtended::new, DurationFormat.ISO_EXTENDED);
   public static final DurationFmtType<DurationFmtFormatted> FORMATTED = create(DurationFmtFormatted::new, DurationFormat.FORMATTED);
   private final DurationFmtType.DurationFactory<? extends T> factory;
   private final DurationFormat durationFmt;

   private static <T extends DurationFmt> DurationFmtType<T> create(DurationFmtType.DurationFactory<? extends T> factory, DurationFormat durationFmt) {
      return new DurationFmtType<>(factory, durationFmt);
   }

   private DurationFmtType(DurationFmtType.DurationFactory<? extends T> factory, DurationFormat durationFmt) {
      this.durationFmt = durationFmt;
      this.factory = factory;
   }

   @Nullable
   public T init(DurationFormat fmt) {
      return (T)this.factory.create(fmt);
   }

   public DurationFormat getFmt() {
      return this.durationFmt;
   }

   @FunctionalInterface
   interface DurationFactory<T extends DurationFmt> {
      T create(DurationFormat var1);
   }
}
