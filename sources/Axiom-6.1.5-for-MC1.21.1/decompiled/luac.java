import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import org.luaj.vm2.Globals;
import org.luaj.vm2.Print;
import org.luaj.vm2.Prototype;
import org.luaj.vm2.compiler.DumpState;
import org.luaj.vm2.lib.jse.JsePlatform;

public class luac {
   private static final String version = "Luaj 0.0Copyright (C) 2009 luaj.org";
   private static final String usage = "usage: java -cp luaj-jse.jar luac [options] [filenames].\nAvailable options are:\n  -        process stdin\n  -l       list\n  -o name  output to file 'name' (default is \"luac.out\")\n  -p       parse only\n  -s       strip debug information\n  -e       little endian format for numbers\n  -i<n>    number format 'n', (n=0,1 or 4, default=0)\n  -v       show version information\n  -c enc  \tuse the supplied encoding 'enc' for input files\n  --       stop handling options\n";
   private boolean list = false;
   private String output = "luac.out";
   private boolean parseonly = false;
   private boolean stripdebug = false;
   private boolean littleendian = false;
   private int numberformat = 0;
   private boolean versioninfo = false;
   private boolean processing = true;
   private String encoding = null;

   private static void usageExit() {
      System.out
         .println(
            "usage: java -cp luaj-jse.jar luac [options] [filenames].\nAvailable options are:\n  -        process stdin\n  -l       list\n  -o name  output to file 'name' (default is \"luac.out\")\n  -p       parse only\n  -s       strip debug information\n  -e       little endian format for numbers\n  -i<n>    number format 'n', (n=0,1 or 4, default=0)\n  -v       show version information\n  -c enc  \tuse the supplied encoding 'enc' for input files\n  --       stop handling options\n"
         );
      System.exit(-1);
   }

   public static void main(String[] args) throws IOException {
      new luac(args);
   }

   private luac(String[] args) throws IOException {
      try {
         for (int i = 0; i < args.length; i++) {
            if (this.processing && args[i].startsWith("-") && args[i].length() > 1) {
               switch (args[i].charAt(1)) {
                  case '-':
                     if (args[i].length() > 2) {
                        usageExit();
                     }

                     this.processing = false;
                     break;
                  case 'c':
                     if (++i >= args.length) {
                        usageExit();
                     }

                     this.encoding = args[i];
                     break;
                  case 'e':
                     this.littleendian = true;
                     break;
                  case 'i':
                     if (args[i].length() <= 2) {
                        usageExit();
                     }

                     this.numberformat = Integer.parseInt(args[i].substring(2));
                     break;
                  case 'l':
                     this.list = true;
                     break;
                  case 'o':
                     if (++i >= args.length) {
                        usageExit();
                     }

                     this.output = args[i];
                     break;
                  case 'p':
                     this.parseonly = true;
                     break;
                  case 's':
                     this.stripdebug = true;
                     break;
                  case 'v':
                     this.versioninfo = true;
                     break;
                  default:
                     usageExit();
               }
            }
         }

         if (this.versioninfo) {
            System.out.println("Luaj 0.0Copyright (C) 2009 luaj.org");
         }

         try (OutputStream fos = new FileOutputStream(this.output)) {
            Globals globals = JsePlatform.standardGlobals();
            this.processing = true;

            for (int i = 0; i < args.length; i++) {
               if (!this.processing || !args[i].startsWith("-")) {
                  String chunkname = args[i].substring(0, args[i].length() - 4);
                  this.processScript(globals, new FileInputStream(args[i]), chunkname, fos);
               } else if (args[i].length() <= 1) {
                  this.processScript(globals, System.in, "=stdin", fos);
               } else {
                  switch (args[i].charAt(1)) {
                     case '-':
                        this.processing = false;
                        break;
                     case 'c':
                     case 'o':
                        i++;
                  }
               }
            }
         }
      } catch (IOException ioe) {
         System.err.println(ioe.toString());
         System.exit(-2);
      }
   }

   private void processScript(Globals globals, InputStream script, String chunkname, OutputStream out) throws IOException {
      try {
         script = new BufferedInputStream(script);
         Prototype chunk = this.encoding != null
            ? globals.compilePrototype(new InputStreamReader(script, this.encoding), chunkname)
            : globals.compilePrototype(script, chunkname);
         if (this.list) {
            Print.printCode(chunk);
         }

         if (!this.parseonly) {
            DumpState.dump(chunk, out, this.stripdebug, this.numberformat, this.littleendian);
         }
      } catch (Exception e) {
         e.printStackTrace(System.err);
      } finally {
         script.close();
      }
   }
}
