package crash_assistant_relocated_libs.jexl3.scripting;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.script.ScriptEngine;
import javax.script.ScriptException;

public class Main {
   public static void main(String[] args) throws Exception {
      BufferedReader in = args.length == 1 ? read(Paths.get(args[0])) : read(null);

      try {
         PrintWriter out = new PrintWriter(new OutputStreamWriter(System.out, Charset.defaultCharset()), true);

         try {
            run(in, out, args);
         } catch (Throwable var7) {
            try {
               out.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         out.close();
      } catch (Throwable var8) {
         if (in != null) {
            try {
               in.close();
            } catch (Throwable var5) {
               var8.addSuppressed(var5);
            }
         }

         throw var8;
      }

      if (in != null) {
         in.close();
      }
   }

   static void run(BufferedReader in, PrintWriter out, Object[] args) throws Exception {
      JexlScriptEngineFactory fac = new JexlScriptEngineFactory();
      ScriptEngine engine = fac.getScriptEngine();
      if (args != null && args.length > 0) {
         engine.put("args", args);
         Object value = engine.eval(in);
         out.println(">>: " + value);
      } else {
         out.print("> ");

         String line;
         for (; null != (line = in.readLine()) && !"//q!".equals(line); out.print("> ")) {
            try {
               Object value = engine.eval(line);
               out.println(">> " + value);
            } catch (ScriptException e) {
               out.println("!!>" + e.getLocalizedMessage());
            }
         }
      }
   }

   static BufferedReader read(Path path) throws IOException {
      return new BufferedReader(new InputStreamReader(path == null ? System.in : Files.newInputStream(path), Charset.defaultCharset()));
   }
}
