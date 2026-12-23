import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Vector;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Print;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.jse.JsePlatform;
import org.luaj.vm2.luajc.LuaJC;

public class lua {
   private static final String version = "Luaj 0.0 Copyright (c) 2012 Luaj.org.org";
   private static final String usage = "usage: java -cp luaj-jse.jar lua [options] [script [args]].\nAvailable options are:\n  -e stat  execute string 'stat'\n  -l name  require library 'name'\n  -i       enter interactive mode after executing 'script'\n  -v       show version information\n  -b      \tuse luajc bytecode-to-bytecode compiler (requires bcel on class path)\n  -n      \tnodebug - do not load debug library by default\n  -p      \tprint the prototype\n  -c enc  \tuse the supplied encoding 'enc' for input files\n  --       stop handling options\n  -        execute stdin and stop handling options";
   private static Globals globals;
   private static boolean print = false;
   private static String encoding = null;

   private static void usageExit() {
      System.out
         .println(
            "usage: java -cp luaj-jse.jar lua [options] [script [args]].\nAvailable options are:\n  -e stat  execute string 'stat'\n  -l name  require library 'name'\n  -i       enter interactive mode after executing 'script'\n  -v       show version information\n  -b      \tuse luajc bytecode-to-bytecode compiler (requires bcel on class path)\n  -n      \tnodebug - do not load debug library by default\n  -p      \tprint the prototype\n  -c enc  \tuse the supplied encoding 'enc' for input files\n  --       stop handling options\n  -        execute stdin and stop handling options"
         );
      System.exit(-1);
   }

   public static void main(String[] args) throws IOException {
      boolean interactive = args.length == 0;
      boolean versioninfo = false;
      boolean processing = true;
      boolean nodebug = false;
      boolean luajc = false;
      Vector libs = null;

      try {
         for (int i = 0; i < args.length && processing && args[i].startsWith("-") && args[i].length() > 1; i++) {
            switch (args[i].charAt(1)) {
               case '-':
                  if (args[i].length() > 2) {
                     usageExit();
                  }

                  processing = false;
                  break;
               case 'b':
                  luajc = true;
                  break;
               case 'c':
                  if (++i >= args.length) {
                     usageExit();
                  }

                  encoding = args[i];
                  break;
               case 'e':
                  if (++i >= args.length) {
                     usageExit();
                  }
                  break;
               case 'i':
                  interactive = true;
                  break;
               case 'l':
                  if (++i >= args.length) {
                     usageExit();
                  }

                  libs = libs != null ? libs : new Vector();
                  libs.addElement(args[i]);
                  break;
               case 'n':
                  nodebug = true;
                  break;
               case 'p':
                  print = true;
                  break;
               case 'v':
                  versioninfo = true;
                  break;
               default:
                  usageExit();
            }
         }

         if (versioninfo) {
            System.out.println("Luaj 0.0 Copyright (c) 2012 Luaj.org.org");
         }

         globals = nodebug ? JsePlatform.standardGlobals() : JsePlatform.debugGlobals();
         if (luajc) {
            LuaJC.install(globals);
         }

         int i = 0;

         for (int n = libs != null ? libs.size() : 0; i < n; i++) {
            loadLibrary((String)libs.elementAt(i));
         }

         processing = true;

         for (int ix = 0; ix < args.length; ix++) {
            if (!processing || !args[ix].startsWith("-")) {
               processScript(new FileInputStream(args[ix]), args[ix], args, ix);
               break;
            }

            if ("-".equals(args[ix])) {
               processScript(System.in, "=stdin", args, ix);
               break;
            }

            switch (args[ix].charAt(1)) {
               case '-':
                  processing = false;
                  break;
               case 'c':
               case 'l':
                  ix++;
                  break;
               case 'e':
                  processScript(new ByteArrayInputStream(args[++ix].getBytes()), "string", args, ix);
            }
         }

         if (interactive) {
            interactiveMode();
         }
      } catch (IOException ioe) {
         System.err.println(ioe.toString());
         System.exit(-2);
      }
   }

   private static void loadLibrary(String libname) throws IOException {
      LuaValue slibname = LuaValue.valueOf(libname);

      try {
         globals.get("require").call(slibname);
      } catch (Exception e) {
         try {
            LuaValue v = (LuaValue)Class.forName(libname).newInstance();
            v.call(slibname, globals);
         } catch (Exception f) {
            throw new IOException("loadLibrary(" + libname + ") failed: " + e + "," + f);
         }
      }
   }

   private static void processScript(InputStream script, String chunkname, String[] args, int firstarg) throws IOException {
      try {
         LuaValue c;
         try {
            script = new BufferedInputStream(script);
            c = encoding != null ? globals.load(new InputStreamReader(script, encoding), chunkname) : globals.load(script, chunkname, "bt", globals);
         } finally {
            script.close();
         }

         if (print && c.isclosure()) {
            Print.print(c.checkclosure().p);
         }

         Varargs scriptargs = setGlobalArg(chunkname, args, firstarg, globals);
         c.invoke(scriptargs);
      } catch (Exception e) {
         e.printStackTrace(System.err);
      }
   }

   private static Varargs setGlobalArg(String chunkname, String[] args, int i, LuaValue globals) {
      if (args == null) {
         return LuaValue.NONE;
      }

      LuaTable arg = LuaValue.tableOf();

      for (int j = 0; j < args.length; j++) {
         arg.set(j - i, LuaValue.valueOf(args[j]));
      }

      arg.set(0, LuaValue.valueOf(chunkname));
      arg.set(-1, LuaValue.valueOf("luaj"));
      globals.set("arg", arg);
      return arg.unpack();
   }

   private static void interactiveMode() throws IOException {
      BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

      while (true) {
         System.out.print("> ");
         System.out.flush();
         String line = reader.readLine();
         if (line == null) {
            return;
         }

         processScript(new ByteArrayInputStream(line.getBytes()), "=stdin", null, 0);
      }
   }
}
