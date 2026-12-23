package org.luaj.vm2.lib;

import java.io.IOException;
import java.time.format.TextStyle;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.luaj.vm2.Buffer;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public class OsLib extends TwoArgFunction {
   public static final String TMP_PREFIX = ".luaj";
   public static final String TMP_SUFFIX = "tmp";
   private static final int CLOCK = 0;
   private static final int DATE = 1;
   private static final int DIFFTIME = 2;
   private static final int EXECUTE = 3;
   private static final int EXIT = 4;
   private static final int GETENV = 5;
   private static final int REMOVE = 6;
   private static final int RENAME = 7;
   private static final int SETLOCALE = 8;
   private static final int TIME = 9;
   private static final int TMPNAME = 10;
   private static final String[] NAMES = new String[]{
      "clock", "date", "difftime", "execute", "exit", "getenv", "remove", "rename", "setlocale", "time", "tmpname"
   };
   private static final long t0 = System.currentTimeMillis();
   private static long tmpnames = t0;
   protected Globals globals;
   private static final String[] WeekdayNameAbbrev = new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
   private static final String[] WeekdayName = new String[]{"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
   private static final String[] MonthNameAbbrev = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
   private static final String[] MonthName = new String[]{
      "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"
   };
   private static final Map<String, OsLib.DateConversion> CONVERTERS = new HashMap<>();

   @Override
   public LuaValue call(LuaValue modname, LuaValue env) {
      this.globals = env.checkglobals();
      LuaTable os = new LuaTable();

      for (int i = 0; i < NAMES.length; i++) {
         os.set(NAMES[i], new OsLib.OsLibFunc(i, NAMES[i]));
      }

      env.set("os", os);
      if (!env.get("package").isnil()) {
         env.get("package").get("loaded").set("os", os);
      }

      return os;
   }

   protected double clock() {
      return (System.currentTimeMillis() - t0) / 1000.0;
   }

   protected double difftime(double t2, double t1) {
      return t2 - t1;
   }

   private static String date(String format, long timeInSec) {
      Calendar d = Calendar.getInstance();
      d.setTime(new Date(timeInSec * 1000L));
      if (format.startsWith("!")) {
         timeInSec -= timeZoneOffset(d);
         d.setTime(new Date(timeInSec * 1000L));
         format = format.substring(1);
      }

      byte[] fmt = format.getBytes();
      int n = fmt.length;
      Buffer result = new Buffer(n);

      for (int i = 0; i < n; i++) {
         byte c = fmt[i];
         switch (c) {
            case 10:
               result.append("\n");
               break;
            case 37:
               if (++i < n) {
                  String conv = Character.toString((char)fmt[i]);
                  if (CONVERTERS.containsKey(conv)) {
                     result.append(CONVERTERS.get(conv).convert(d));
                  } else {
                     LuaValue.argerror(1, "invalid conversion specifier '%" + conv + "'");
                  }
               }
               break;
            default:
               result.append(c);
         }
      }

      return result.tojstring();
   }

   private static Calendar beginningOfYear(Calendar d) {
      Calendar y0 = Calendar.getInstance();
      y0.setTime(d.getTime());
      y0.set(2, 0);
      y0.set(5, 1);
      y0.set(11, 0);
      y0.set(12, 0);
      y0.set(13, 0);
      y0.set(14, 0);
      return y0;
   }

   private static int weekNumber(Calendar d, int startDay) {
      Calendar y0 = beginningOfYear(d);
      y0.set(5, 1 + (startDay + 8 - y0.get(7)) % 7);
      if (y0.after(d)) {
         y0.set(1, y0.get(1) - 1);
         y0.set(5, 1 + (startDay + 8 - y0.get(7)) % 7);
      }

      long dt = d.getTime().getTime() - y0.getTime().getTime();
      return 1 + (int)(dt / 604800000L);
   }

   private static int timeZoneOffset(Calendar d) {
      int localStandarTimeMillis = (d.get(11) * 3600 + d.get(12) * 60 + d.get(13)) * 1000;
      return d.getTimeZone().getOffset(1, d.get(1), d.get(2), d.get(5), d.get(7), localStandarTimeMillis) / 1000;
   }

   private boolean isDaylightSavingsTime(Calendar d) {
      return timeZoneOffset(d) != d.getTimeZone().getRawOffset() / 1000;
   }

   protected Varargs execute(String command) {
      return varargsOf(NIL, valueOf("exit"), ONE);
   }

   protected void exit(int code) {
      System.exit(code);
   }

   protected String getenv(String varname) {
      return System.getProperty(varname);
   }

   protected void remove(String filename) throws IOException {
      throw new IOException("not implemented");
   }

   protected void rename(String oldname, String newname) throws IOException {
      throw new IOException("not implemented");
   }

   protected String setlocale(String locale, String category) {
      return "C";
   }

   protected long time(LuaTable table) {
      Date d;
      if (table == null) {
         d = new Date();
      } else {
         Calendar c = Calendar.getInstance();
         c.set(1, table.get("year").checkint());
         c.set(2, table.get("month").checkint() - 1);
         c.set(5, table.get("day").checkint());
         c.set(11, table.get("hour").optint(12));
         c.set(12, table.get("min").optint(0));
         c.set(13, table.get("sec").optint(0));
         c.set(14, 0);
         d = c.getTime();
      }

      return d.getTime() / 1000L;
   }

   protected String tmpname() {
      synchronized (OsLib.class) {
         return ".luaj" + tmpnames++ + "tmp";
      }
   }

   static {
      CONVERTERS.put("%", d -> "%");
      CONVERTERS.put("a", d -> WeekdayNameAbbrev[d.get(7) - 1]);
      CONVERTERS.put("A", d -> WeekdayName[d.get(7) - 1]);
      CONVERTERS.put("b", d -> MonthNameAbbrev[d.get(2)]);
      CONVERTERS.put("B", d -> MonthName[d.get(2)]);
      CONVERTERS.put("c", d -> date("%a %b %e %H:%M:%S %Y", d.getTimeInMillis() / 1000L));
      CONVERTERS.put("C", d -> String.valueOf(d.get(1)).substring(0, 2));
      CONVERTERS.put("d", d -> String.valueOf(100 + d.get(5)).substring(1));
      CONVERTERS.put("D", d -> date("%m/%d/%y", d.getTimeInMillis() / 1000L));
      CONVERTERS.put("e", d -> String.format("%2d", d.get(5)));
      CONVERTERS.put("F", d -> date("%Y-%m-%d", d.getTimeInMillis() / 1000L));
      CONVERTERS.put("g", d -> String.valueOf(d.get(1)).substring(2));
      CONVERTERS.put("G", d -> String.valueOf(d.get(1)));
      CONVERTERS.put("h", d -> MonthNameAbbrev[d.get(2)]);
      CONVERTERS.put("H", d -> String.valueOf(100 + d.get(11)).substring(1));
      CONVERTERS.put("I", d -> String.valueOf(100 + d.get(11) % 12).substring(1));
      CONVERTERS.put("j", d -> {
         Calendar y0 = beginningOfYear(d);
         int dayOfYear = (int)((d.getTimeInMillis() - y0.getTimeInMillis()) / 86400000L);
         return String.valueOf(1001 + dayOfYear).substring(1);
      });
      CONVERTERS.put("m", d -> String.valueOf(101 + d.get(2)).substring(1));
      CONVERTERS.put("M", d -> String.valueOf(100 + d.get(12)).substring(1));
      CONVERTERS.put("n", d -> "\n");
      CONVERTERS.put("p", d -> d.get(11) < 12 ? "AM" : "PM");
      CONVERTERS.put("r", d -> date("%I:%M:%S %p", d.getTimeInMillis() / 1000L));
      CONVERTERS.put("R", d -> date("%H:%M", d.getTimeInMillis() / 1000L));
      CONVERTERS.put("S", d -> String.valueOf(100 + d.get(13)).substring(1));
      CONVERTERS.put("t", d -> "\t");
      CONVERTERS.put("T", d -> date("%H:%M:%S", d.getTimeInMillis() / 1000L));
      CONVERTERS.put("u", d -> String.valueOf((d.get(7) + 6) % 7));
      CONVERTERS.put("U", d -> String.valueOf(weekNumber(d, 0)));
      CONVERTERS.put("V", d -> String.valueOf(weekNumber(d, 0)));
      CONVERTERS.put("w", d -> String.valueOf((d.get(7) + 6) % 7));
      CONVERTERS.put("W", d -> String.valueOf(weekNumber(d, 1)));
      CONVERTERS.put("x", d -> date("%m/%d/%y", d.getTimeInMillis() / 1000L));
      CONVERTERS.put("X", d -> date("%H:%M:%S", d.getTimeInMillis() / 1000L));
      CONVERTERS.put("y", d -> String.valueOf(d.get(1)).substring(2));
      CONVERTERS.put("Y", d -> String.valueOf(d.get(1)));
      CONVERTERS.put("z", d -> {
         int tzo = timeZoneOffset(d) / 60;
         int a = Math.abs(tzo);
         String h = String.valueOf(100 + a / 60).substring(1);
         String m = String.valueOf(100 + a % 60).substring(1);
         return (tzo >= 0 ? "+" : "-") + h + m;
      });
      CONVERTERS.put("Z", d -> d.getTimeZone().toZoneId().getDisplayName(TextStyle.SHORT, Locale.getDefault()));
   }

   private interface DateConversion {
      String convert(Calendar var1);
   }

   class OsLibFunc extends VarArgFunction {
      public OsLibFunc(int opcode, String name) {
         this.opcode = opcode;
         this.name = name;
      }

      @Override
      public Varargs invoke(Varargs args) {
         try {
            switch (this.opcode) {
               case 0:
                  return valueOf(OsLib.this.clock());
               case 1: {
                  String s = args.optjstring(1, "%c");
                  long t = args.isnumber(2) ? args.tolong(2) : OsLib.this.time(null);
                  if (s.equals("*t")) {
                     Calendar d = Calendar.getInstance();
                     d.setTime(new Date(t * 1000L));
                     LuaTable tbl = LuaValue.tableOf();
                     tbl.set("year", LuaValue.valueOf(d.get(1)));
                     tbl.set("month", LuaValue.valueOf(d.get(2) + 1));
                     tbl.set("day", LuaValue.valueOf(d.get(5)));
                     tbl.set("hour", LuaValue.valueOf(d.get(11)));
                     tbl.set("min", LuaValue.valueOf(d.get(12)));
                     tbl.set("sec", LuaValue.valueOf(d.get(13)));
                     tbl.set("wday", LuaValue.valueOf(d.get(7)));
                     tbl.set("yday", LuaValue.valueOf(d.get(6)));
                     tbl.set("isdst", LuaValue.valueOf(OsLib.this.isDaylightSavingsTime(d)));
                     return tbl;
                  }

                  return valueOf(OsLib.date(s, t == -1L ? OsLib.this.time(null) : t));
               }
               case 2:
                  return valueOf(OsLib.this.difftime(args.checkdouble(1), args.checkdouble(2)));
               case 3:
                  return OsLib.this.execute(args.optjstring(1, null));
               case 4:
                  OsLib.this.exit(args.optint(1, 0));
                  return NONE;
               case 5:
                  String val = OsLib.this.getenv(args.checkjstring(1));
                  return val != null ? valueOf(val) : NIL;
               case 6:
                  OsLib.this.remove(args.checkjstring(1));
                  return LuaValue.TRUE;
               case 7:
                  OsLib.this.rename(args.checkjstring(1), args.checkjstring(2));
                  return LuaValue.TRUE;
               case 8: {
                  String s = OsLib.this.setlocale(args.optjstring(1, null), args.optjstring(2, "all"));
                  return s != null ? valueOf(s) : NIL;
               }
               case 9:
                  return valueOf(OsLib.this.time(args.opttable(1, null)));
               case 10:
                  return valueOf(OsLib.this.tmpname());
               default:
                  return NONE;
            }
         } catch (IOException e) {
            return varargsOf(NIL, valueOf(e.getMessage()));
         }
      }
   }
}
