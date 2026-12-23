package fi.dy.masa.malilib.util.time;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Random;

public class TimeTestExample {
   public static String runDurationTest() {
      StringBuilder result = new StringBuilder("*** Duration Test:\n");
      long duration = new Random(System.currentTimeMillis()).nextInt();

      while (duration < 1L) {
         duration = new Random(System.currentTimeMillis()).nextInt();
      }

      result.append("Random Value: ").append(duration).append("\n");
      UnmodifiableIterator var3 = DurationFormat.VALUES.iterator();

      while (var3.hasNext()) {
         DurationFormat format = (DurationFormat)var3.next();
         result.append(format.getDisplayName().toUpperCase())
            .append(": §a(")
            .append(format.format(duration, null))
            .append(")§r // [Format: §e")
            .append(format.getFormatString())
            .append("]§r\n");
      }

      return result.toString();
   }

   public static String runTimeDateTest() {
      StringBuilder result = new StringBuilder("*** Time/Date Test:\n");
      result.append("Vanilla Formatted Now: ").append(System.currentTimeMillis()).append("\n");
      UnmodifiableIterator var1 = TimeFormat.VALUES.iterator();

      while (var1.hasNext()) {
         TimeFormat format = (TimeFormat)var1.next();
         result.append(format.getDisplayName().toUpperCase())
            .append(": §a(")
            .append(format.formatNow(null))
            .append(")§r // [Format: §e")
            .append(format.getFormatString())
            .append("]§r\n");
      }

      return result.toString();
   }
}
