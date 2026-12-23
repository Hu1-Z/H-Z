package dev.rilith.swinginglanterns.client.ui.schema;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record ValueFormat(ValueFormat.Kind kind, int decimals) {
   public static final String DECIMAL_SEPARATOR_KEY = "gui.swinginglanterns.decimal_separator";
   public static final String UNIT_DEGREES = "unit.swinginglanterns.degrees";
   public static final String UNIT_TIMES = "unit.swinginglanterns.times";
   public static final String UNIT_PERCENT = "unit.swinginglanterns.percent";
   public static final String UNIT_PERCENT_PLUS = "unit.swinginglanterns.percent_plus";
   public static final String UNIT_BLOCKS = "unit.swinginglanterns.blocks";
   public static final String UNIT_SECONDS = "unit.swinginglanterns.seconds";
   public static final String UNIT_PER_LEVEL = "unit.swinginglanterns.per_level";
   public static final String UNIT_PER_TICK = "unit.swinginglanterns.per_tick";
   public static final String UNIT_OFF = "unit.swinginglanterns.off";
   public static final String UNIT_INSTANT = "unit.swinginglanterns.instant";
   public static final List<String> LANG_KEYS = List.of(
      "gui.swinginglanterns.decimal_separator",
      "unit.swinginglanterns.degrees",
      "unit.swinginglanterns.times",
      "unit.swinginglanterns.percent",
      "unit.swinginglanterns.percent_plus",
      "unit.swinginglanterns.blocks",
      "unit.swinginglanterns.seconds",
      "unit.swinginglanterns.per_level",
      "unit.swinginglanterns.per_tick",
      "unit.swinginglanterns.off",
      "unit.swinginglanterns.instant"
   );
   public static final int TICKS_PER_SECOND = 20;
   private static final int MAX_DECIMALS = 8;
   private static final BigDecimal SECONDS_PER_TICK = new BigDecimal("0.05");
   public static final ValueFormat MULTIPLIER = new ValueFormat(ValueFormat.Kind.MULTIPLIER, 2);
   public static final ValueFormat DEGREES = new ValueFormat(ValueFormat.Kind.DEGREES, 1);
   public static final ValueFormat PERCENT = new ValueFormat(ValueFormat.Kind.PERCENT, 0);
   public static final ValueFormat PERCENT_PLUS = new ValueFormat(ValueFormat.Kind.PERCENT_PLUS, 0);
   public static final ValueFormat PERCENT_OR_OFF = new ValueFormat(ValueFormat.Kind.PERCENT_OR_OFF, 0);
   public static final ValueFormat PERCENT_PER_LEVEL = new ValueFormat(ValueFormat.Kind.PERCENT_PER_LEVEL, 0);
   public static final ValueFormat SECONDS = new ValueFormat(ValueFormat.Kind.SECONDS, 1);
   public static final ValueFormat TICKS_AS_SECONDS = new ValueFormat(ValueFormat.Kind.TICKS_AS_SECONDS, 1);
   public static final ValueFormat BLOCKS = new ValueFormat(ValueFormat.Kind.BLOCKS, 0);
   public static final ValueFormat PER_TICK = new ValueFormat(ValueFormat.Kind.PER_TICK, 4);
   public static final ValueFormat WEATHER_FADE = new ValueFormat(ValueFormat.Kind.WEATHER_FADE, 1);

   public ValueFormat(ValueFormat.Kind kind, int decimals) {
      if (kind == null) {
         throw new NullPointerException("kind");
      }

      if (decimals >= 0 && decimals <= 8) {
         this.kind = kind;
         this.decimals = decimals;
      } else {
         throw new IllegalArgumentException("decimals must be 0 to 8, was " + decimals);
      }
   }

   public static ValueFormat plain(int decimals) {
      return new ValueFormat(ValueFormat.Kind.PLAIN, decimals);
   }

   public ValueFormat withDecimals(int decimals) {
      return new ValueFormat(this.kind, decimals);
   }

   public static String decimalSeparator(Translator tr) {
      String separator = tr.tr("gui.swinginglanterns.decimal_separator");
      return separator != null && !separator.isEmpty() && !separator.equals("gui.swinginglanterns.decimal_separator") ? separator : ".";
   }

   public String format(double stored, Translator tr) {
      return this.format(stored, decimalSeparator(tr), tr);
   }

   public String format(double stored, String separator, Translator tr) {
      if (this.kind == ValueFormat.Kind.WEATHER_FADE) {
         return WeatherFadeStops.format(stored, separator, tr);
      }

      if (!Double.isFinite(stored)) {
         return String.valueOf(stored);
      }

      BigDecimal shown = this.scaled(exactDecimal(stored)).setScale(this.decimals, RoundingMode.HALF_UP);
      String number = text(shown, separator);
      boolean noneShown = shown.signum() <= 0;

      return switch (this.kind) {
         case MULTIPLIER -> tr.tr("unit.swinginglanterns.times", number);
         case DEGREES -> tr.tr("unit.swinginglanterns.degrees", number);
         case PERCENT -> tr.tr("unit.swinginglanterns.percent", number);
         case PERCENT_PLUS -> tr.tr(shown.signum() < 0 ? "unit.swinginglanterns.percent" : "unit.swinginglanterns.percent_plus", number);
         case PERCENT_OR_OFF -> noneShown ? tr.tr("unit.swinginglanterns.off") : tr.tr("unit.swinginglanterns.percent", number);
         case PERCENT_PER_LEVEL -> tr.tr("unit.swinginglanterns.per_level", number);
         case SECONDS -> noneShown ? tr.tr("unit.swinginglanterns.instant") : tr.tr("unit.swinginglanterns.seconds", number);
         case TICKS_AS_SECONDS -> tr.tr("unit.swinginglanterns.seconds", number);
         case BLOCKS -> tr.tr("unit.swinginglanterns.blocks", number);
         case PER_TICK -> tr.tr("unit.swinginglanterns.per_tick", number);
         case PLAIN -> number;
         case WEATHER_FADE -> throw new AssertionError("formatted above");
      };
   }

   public double toShown(double stored) {
      return switch (this.kind) {
         case PERCENT, PERCENT_PLUS, PERCENT_OR_OFF, PERCENT_PER_LEVEL -> stored * 100.0;
         default -> stored;
         case TICKS_AS_SECONDS -> ticksToSeconds(stored);
         case WEATHER_FADE -> WeatherFadeStops.settleSeconds(stored);
      };
   }

   public double toStored(double shown) {
      return switch (this.kind) {
         case PERCENT, PERCENT_PLUS, PERCENT_OR_OFF, PERCENT_PER_LEVEL -> shown / 100.0;
         default -> shown;
         case TICKS_AS_SECONDS -> secondsToTicks(shown);
         case WEATHER_FADE -> WeatherFadeStops.storedForSeconds(shown);
      };
   }

   public static double ticksToSeconds(double ticks) {
      return ticks / 20.0;
   }

   public static int secondsToTicks(double seconds) {
      return (int)Math.round(seconds * 20.0);
   }

   public static String number(double value, int decimals, String separator) {
      if (decimals < 0) {
         throw new IllegalArgumentException("decimals must not be negative, was " + decimals);
      } else {
         return !Double.isFinite(value) ? String.valueOf(value) : text(exactDecimal(value).setScale(decimals, RoundingMode.HALF_UP), separator);
      }
   }

   static String text(BigDecimal rounded, String separator) {
      String plain = rounded.toPlainString();
      return ".".equals(separator) ? plain : plain.replace(".", separator);
   }

   private static BigDecimal exactDecimal(double value) {
      float asFloat = (float)value;
      return asFloat == value ? new BigDecimal(Float.toString(asFloat)) : BigDecimal.valueOf(value);
   }

   private BigDecimal scaled(BigDecimal stored) {
      return switch (this.kind) {
         case PERCENT, PERCENT_PLUS, PERCENT_OR_OFF, PERCENT_PER_LEVEL -> stored.movePointRight(2);
         default -> stored;
         case TICKS_AS_SECONDS -> stored.multiply(SECONDS_PER_TICK);
      };
   }

   public enum Kind {
      MULTIPLIER,
      DEGREES,
      PERCENT,
      PERCENT_PLUS,
      PERCENT_OR_OFF,
      PERCENT_PER_LEVEL,
      SECONDS,
      TICKS_AS_SECONDS,
      BLOCKS,
      PER_TICK,
      PLAIN,
      WEATHER_FADE;
   }
}
