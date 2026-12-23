package fi.dy.masa.malilib.util.log;

public interface IAnsiLogger {
   default String format(String format, Object... args) {
      String result = format;

      for (Object arg : args) {
         result = result.replaceFirst("\\{\\}", arg.toString());
      }

      return result;
   }

   void info(String var1, Object... var2);

   void debug(String var1, Object... var2);

   void warn(String var1, Object... var2);

   void error(String var1, Object... var2);

   void fatal(String var1, Object... var2);
}
