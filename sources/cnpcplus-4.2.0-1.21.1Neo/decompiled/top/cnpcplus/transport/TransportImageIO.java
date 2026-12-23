package top.cnpcplus.transport;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import noppes.npcs.CustomNpcs;

public final class TransportImageIO {
   private TransportImageIO() {
   }

   public static File dir() {
      File base = CustomNpcs.getLevelSaveDirectory();
      return base == null ? null : new File(base, "cnpcplus_transport");
   }

   public static File fileFor(String key) {
      String safe = TransportKeys.sanitize(key);
      if (safe.isEmpty()) {
         return null;
      }

      File d = dir();
      return d == null ? null : new File(d, safe + ".png");
   }

   public static byte[] read(String key) {
      File f = fileFor(key);
      if (f != null && f.isFile()) {
         try (FileInputStream in = new FileInputStream(f)) {
            byte[] data = in.readAllBytes();
            return data.length == 0 || data.length > 4194304 ? null : data;
         } catch (IOException e) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static boolean write(String key, byte[] data) {
      if (data != null && data.length != 0 && data.length <= 4194304) {
         File f = fileFor(key);
         if (f == null) {
            return false;
         }

         File d = f.getParentFile();
         if (d != null && !d.exists() && !d.mkdirs()) {
            return false;
         }

         try {
            File tmp = new File(f.getParentFile(), f.getName() + ".tmp");
            FileOutputStream out = new FileOutputStream(tmp);

            try {
               out.write(data);
               out.getFD().sync();
            } catch (Throwable var9) {
               try {
                  out.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }

               throw var9;
            }

            out.close();
            if (f.exists() && !f.delete()) {
               tmp.delete();
               return false;
            } else {
               return tmp.renameTo(f) || f.exists();
            }
         } catch (IOException e) {
            return false;
         }
      } else {
         return false;
      }
   }
}
