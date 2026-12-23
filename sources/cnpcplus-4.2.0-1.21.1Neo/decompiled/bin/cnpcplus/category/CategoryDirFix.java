package bin.cnpcplus.category;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class CategoryDirFix {
   private static final Map<Object, Map<Integer, String>> DIR_NAMES = new WeakHashMap<>();

   private CategoryDirFix() {
   }

   private static Map<Integer, String> namesOf(Object controller) {
      return DIR_NAMES.computeIfAbsent(controller, c -> new HashMap<>());
   }

   public static synchronized String remembered(Object controller, int id) {
      return namesOf(controller).get(id);
   }

   public static synchronized void remember(Object controller, int id, String dirName) {
      if (dirName != null && !dirName.isEmpty()) {
         namesOf(controller).put(id, dirName);
      }
   }

   public static synchronized void forget(Object controller, int id) {
      namesOf(controller).remove(id);
   }

   public static synchronized void forgetAll(Object controller) {
      namesOf(controller).clear();
   }

   public static synchronized String syncDir(Object controller, File root, int id, String title) {
      if (root != null && title != null && !title.isEmpty()) {
         String known = remembered(controller, id);
         if (known == null) {
            remember(controller, id, title);
            return title;
         } else if (known.equals(title)) {
            return title;
         } else if (renameDir(root, known, title)) {
            remember(controller, id, title);
            return title;
         } else {
            return known;
         }
      } else {
         return title;
      }
   }

   public static boolean renameDir(File root, String oldTitle, String newTitle) {
      if (root == null || oldTitle == null || newTitle == null) {
         return false;
      }

      if (oldTitle.equals(newTitle)) {
         return true;
      }

      File olddir = new File(root, oldTitle);
      File newdir = new File(root, newTitle);
      if (!olddir.isDirectory()) {
         return newdir.isDirectory() || newdir.mkdirs();
      }

      if (newdir.exists() && !sameFile(olddir, newdir)) {
         return false;
      }

      try {
         Files.move(olddir.toPath(), newdir.toPath(), StandardCopyOption.ATOMIC_MOVE);
         return true;
      } catch (Exception var6) {
         return olddir.renameTo(newdir) ? true : moveContents(olddir, newdir);
      }
   }

   private static boolean sameFile(File a, File b) {
      try {
         return a.getCanonicalFile().equals(b.getCanonicalFile());
      } catch (Exception e) {
         return false;
      }
   }

   private static boolean moveContents(File olddir, File newdir) {
      if (!newdir.isDirectory() && !newdir.mkdirs()) {
         return false;
      }

      File[] files = olddir.listFiles();
      if (files == null) {
         return false;
      }

      boolean allMoved = true;

      for (File f : files) {
         if (f.isDirectory()) {
            allMoved = false;
         } else {
            try {
               Files.move(f.toPath(), new File(newdir, f.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
               allMoved = false;
            }
         }
      }

      if (allMoved) {
         olddir.delete();
      }

      return allMoved;
   }

   public static boolean deleteDir(File dir) {
      if (dir != null && dir.exists()) {
         File[] files = dir.listFiles();
         if (files != null) {
            for (File f : files) {
               if (f.isDirectory()) {
                  if (!deleteDir(f)) {
                     return false;
                  }
               } else if (!f.delete()) {
                  return false;
               }
            }
         }

         return dir.delete();
      } else {
         return true;
      }
   }
}
