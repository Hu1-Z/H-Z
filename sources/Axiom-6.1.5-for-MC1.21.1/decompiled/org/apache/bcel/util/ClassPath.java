package org.apache.bcel.util;

import java.io.Closeable;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ClassPath implements Closeable {
   private static final FilenameFilter ARCHIVE_FILTER = (dir, name) -> {
      name = name.toLowerCase(Locale.ENGLISH);
      return name.endsWith(".zip") || name.endsWith(".jar");
   };
   private static final FilenameFilter MODULES_FILTER = (dir, name) -> {
      name = name.toLowerCase(Locale.ENGLISH);
      return name.endsWith(".jmod");
   };
   public static final ClassPath SYSTEM_CLASS_PATH = new ClassPath(getClassPath());
   private final String classPath;
   private ClassPath parent;
   private final ClassPath.AbstractPathEntry[] paths;

   private static void addJdkModules(String javaHome, List<String> list) {
      String modulesPath = System.getProperty("java.modules.path");
      if (modulesPath == null || modulesPath.trim().isEmpty()) {
         modulesPath = javaHome + File.separator + "jmods";
      }

      File modulesDir = new File(modulesPath);
      if (modulesDir.exists()) {
         String[] modules = modulesDir.list(MODULES_FILTER);
         if (modules != null) {
            for (String module : modules) {
               list.add(modulesDir.getPath() + File.separatorChar + module);
            }
         }
      }
   }

   public static String getClassPath() {
      String classPathProp = System.getProperty("java.class.path");
      String bootClassPathProp = System.getProperty("sun.boot.class.path");
      String extDirs = System.getProperty("java.ext.dirs");
      String javaHome = System.getProperty("java.home");
      List<String> list = new ArrayList<>();
      Path modulesPath = Paths.get(javaHome).resolve("lib/modules");
      if (Files.exists(modulesPath) && Files.isRegularFile(modulesPath)) {
         list.add(modulesPath.toAbsolutePath().toString());
      }

      addJdkModules(javaHome, list);
      getPathComponents(classPathProp, list);
      getPathComponents(bootClassPathProp, list);
      List<String> dirs = new ArrayList<>();
      getPathComponents(extDirs, dirs);

      for (String d : dirs) {
         File extDir = new File(d);
         String[] extensions = extDir.list(ARCHIVE_FILTER);
         if (extensions != null) {
            for (String extension : extensions) {
               list.add(extDir.getPath() + File.separatorChar + extension);
            }
         }
      }

      StringBuilder buf = new StringBuilder();
      String separator = "";

      for (String path : list) {
         buf.append(separator);
         separator = File.pathSeparator;
         buf.append(path);
      }

      return buf.toString().intern();
   }

   private static void getPathComponents(String path, List<String> list) {
      if (path != null) {
         StringTokenizer tokenizer = new StringTokenizer(path, File.pathSeparator);

         while (tokenizer.hasMoreTokens()) {
            String name = tokenizer.nextToken();
            File file = new File(name);
            if (file.exists()) {
               list.add(name);
            }
         }
      }
   }

   static String packageToFolder(String name) {
      return name.replace('.', '/');
   }

   @Deprecated
   public ClassPath() {
      this(getClassPath());
   }

   public ClassPath(ClassPath parent, String classPath) {
      this(classPath);
      this.parent = parent;
   }

   public ClassPath(String classPath) {
      this.classPath = classPath;
      List<ClassPath.AbstractPathEntry> list = new ArrayList<>();
      StringTokenizer tokenizer = new StringTokenizer(classPath, File.pathSeparator);

      while (tokenizer.hasMoreTokens()) {
         String path = tokenizer.nextToken();
         if (!path.isEmpty()) {
            File file = new File(path);

            try {
               if (file.exists()) {
                  if (file.isDirectory()) {
                     list.add(new ClassPath.Dir(path));
                  } else if (path.endsWith(".jmod")) {
                     list.add(new ClassPath.Module(new ZipFile(file)));
                  } else if (path.endsWith(ModularRuntimeImage.MODULES_PATH)) {
                     list.add(new ClassPath.JrtModules(ModularRuntimeImage.MODULES_PATH));
                  } else {
                     list.add(new ClassPath.Jar(new ZipFile(file)));
                  }
               }
            } catch (IOException e) {
               if (path.endsWith(".zip") || path.endsWith(".jar")) {
                  System.err.println("CLASSPATH component " + file + ": " + e);
               }
            }
         }
      }

      this.paths = new ClassPath.AbstractPathEntry[list.size()];
      list.toArray(this.paths);
   }

   @Override
   public void close() throws IOException {
      if (this.paths != null) {
         for (ClassPath.AbstractPathEntry path : this.paths) {
            path.close();
         }
      }
   }

   @Override
   public boolean equals(Object o) {
      if (o instanceof ClassPath) {
         ClassPath cp = (ClassPath)o;
         return this.classPath.equals(cp.toString());
      } else {
         return false;
      }
   }

   public byte[] getBytes(String name) throws IOException {
      return this.getBytes(name, ".class");
   }

   public byte[] getBytes(String name, String suffix) throws IOException {
      DataInputStream dis = null;

      try (InputStream inputStream = this.getInputStream(name, suffix)) {
         if (inputStream == null) {
            throw new IOException("Couldn't find: " + name + suffix);
         }

         dis = new DataInputStream(inputStream);
         byte[] bytes = new byte[inputStream.available()];
         dis.readFully(bytes);
         return bytes;
      } finally {
         if (dis != null) {
            dis.close();
         }
      }
   }

   public ClassPath.ClassFile getClassFile(String name) throws IOException {
      return this.getClassFile(name, ".class");
   }

   public ClassPath.ClassFile getClassFile(String name, String suffix) throws IOException {
      ClassPath.ClassFile cf = null;
      if (this.parent != null) {
         cf = this.parent.getClassFileInternal(name, suffix);
      }

      if (cf == null) {
         cf = this.getClassFileInternal(name, suffix);
      }

      if (cf != null) {
         return cf;
      } else {
         throw new IOException("Couldn't find: " + name + suffix);
      }
   }

   private ClassPath.ClassFile getClassFileInternal(String name, String suffix) {
      for (ClassPath.AbstractPathEntry path : this.paths) {
         ClassPath.ClassFile cf = path.getClassFile(name, suffix);
         if (cf != null) {
            return cf;
         }
      }

      return null;
   }

   public InputStream getInputStream(String name) throws IOException {
      return this.getInputStream(packageToFolder(name), ".class");
   }

   public InputStream getInputStream(String name, String suffix) throws IOException {
      InputStream inputStream = null;

      try {
         inputStream = this.getClass().getClassLoader().getResourceAsStream(name + suffix);
      } catch (Exception var5) {
      }

      return inputStream != null ? inputStream : this.getClassFile(name, suffix).getInputStream();
   }

   public String getPath(String name) throws IOException {
      int index = name.lastIndexOf(46);
      String suffix = "";
      if (index > 0) {
         suffix = name.substring(index);
         name = name.substring(0, index);
      }

      return this.getPath(name, suffix);
   }

   public String getPath(String name, String suffix) throws IOException {
      return this.getClassFile(name, suffix).getPath();
   }

   public URL getResource(String name) {
      for (ClassPath.AbstractPathEntry path : this.paths) {
         URL url;
         if ((url = path.getResource(name)) != null) {
            return url;
         }
      }

      return null;
   }

   public InputStream getResourceAsStream(String name) {
      for (ClassPath.AbstractPathEntry path : this.paths) {
         InputStream is;
         if ((is = path.getResourceAsStream(name)) != null) {
            return is;
         }
      }

      return null;
   }

   public Enumeration<URL> getResources(String name) {
      Vector<URL> results = new Vector<>();

      for (ClassPath.AbstractPathEntry path : this.paths) {
         URL url;
         if ((url = path.getResource(name)) != null) {
            results.add(url);
         }
      }

      return results.elements();
   }

   @Override
   public int hashCode() {
      return this.parent != null ? this.classPath.hashCode() + this.parent.hashCode() : this.classPath.hashCode();
   }

   @Override
   public String toString() {
      return this.parent != null ? this.parent + File.pathSeparator + this.classPath : this.classPath;
   }

   private abstract static class AbstractPathEntry implements Closeable {
      private AbstractPathEntry() {
      }

      abstract ClassPath.ClassFile getClassFile(String var1, String var2);

      abstract URL getResource(String var1);

      abstract InputStream getResourceAsStream(String var1);
   }

   private abstract static class AbstractZip extends ClassPath.AbstractPathEntry {
      private final ZipFile zipFile;

      AbstractZip(ZipFile zipFile) {
         this.zipFile = Objects.requireNonNull(zipFile, "zipFile");
      }

      @Override
      public void close() throws IOException {
         if (this.zipFile != null) {
            this.zipFile.close();
         }
      }

      @Override
      ClassPath.ClassFile getClassFile(String name, String suffix) {
         final ZipEntry entry = this.zipFile.getEntry(this.toEntryName(name, suffix));
         return entry == null ? null : new ClassPath.ClassFile() {
            @Override
            public String getBase() {
               return AbstractZip.this.zipFile.getName();
            }

            @Override
            public InputStream getInputStream() throws IOException {
               return AbstractZip.this.zipFile.getInputStream(entry);
            }

            @Override
            public String getPath() {
               return entry.toString();
            }

            @Override
            public long getSize() {
               return entry.getSize();
            }

            @Override
            public long getTime() {
               return entry.getTime();
            }
         };
      }

      @Override
      URL getResource(String name) {
         ZipEntry entry = this.zipFile.getEntry(name);

         try {
            return entry != null ? new URL("jar:file:" + this.zipFile.getName() + "!/" + name) : null;
         } catch (MalformedURLException e) {
            return null;
         }
      }

      @Override
      InputStream getResourceAsStream(String name) {
         ZipEntry entry = this.zipFile.getEntry(name);

         try {
            return entry != null ? this.zipFile.getInputStream(entry) : null;
         } catch (IOException e) {
            return null;
         }
      }

      protected abstract String toEntryName(String var1, String var2);

      @Override
      public String toString() {
         return this.zipFile.getName();
      }
   }

   public interface ClassFile {
      String getBase();

      InputStream getInputStream() throws IOException;

      String getPath();

      long getSize();

      long getTime();
   }

   private static class Dir extends ClassPath.AbstractPathEntry {
      private final String dir;

      Dir(String d) {
         this.dir = d;
      }

      @Override
      public void close() throws IOException {
      }

      @Override
      ClassPath.ClassFile getClassFile(String name, String suffix) {
         final File file = new File(this.dir + File.separatorChar + name.replace('.', File.separatorChar) + suffix);
         return file.exists() ? new ClassPath.ClassFile() {
            @Override
            public String getBase() {
               return Dir.this.dir;
            }

            @Override
            public InputStream getInputStream() throws IOException {
               return new FileInputStream(file);
            }

            @Override
            public String getPath() {
               try {
                  return file.getCanonicalPath();
               } catch (IOException e) {
                  return null;
               }
            }

            @Override
            public long getSize() {
               return file.length();
            }

            @Override
            public long getTime() {
               return file.lastModified();
            }
         } : null;
      }

      @Override
      URL getResource(String name) {
         File file = this.toFile(name);

         try {
            return file.exists() ? file.toURI().toURL() : null;
         } catch (MalformedURLException e) {
            return null;
         }
      }

      @Override
      InputStream getResourceAsStream(String name) {
         File file = this.toFile(name);

         try {
            return file.exists() ? new FileInputStream(file) : null;
         } catch (IOException e) {
            return null;
         }
      }

      private File toFile(String name) {
         return new File(this.dir + File.separatorChar + name.replace('/', File.separatorChar));
      }

      @Override
      public String toString() {
         return this.dir;
      }
   }

   private static class Jar extends ClassPath.AbstractZip {
      Jar(ZipFile zip) {
         super(zip);
      }

      @Override
      protected String toEntryName(String name, String suffix) {
         return ClassPath.packageToFolder(name) + suffix;
      }
   }

   private static class JrtModule extends ClassPath.AbstractPathEntry {
      private final Path modulePath;

      public JrtModule(Path modulePath) {
         this.modulePath = Objects.requireNonNull(modulePath, "modulePath");
      }

      @Override
      public void close() throws IOException {
      }

      @Override
      ClassPath.ClassFile getClassFile(String name, String suffix) {
         final Path resolved = this.modulePath.resolve(ClassPath.packageToFolder(name) + suffix);
         return Files.exists(resolved) ? new ClassPath.ClassFile() {
            @Override
            public String getBase() {
               return Objects.toString(resolved.getFileName(), null);
            }

            @Override
            public InputStream getInputStream() throws IOException {
               return Files.newInputStream(resolved);
            }

            @Override
            public String getPath() {
               return resolved.toString();
            }

            @Override
            public long getSize() {
               try {
                  return Files.size(resolved);
               } catch (IOException e) {
                  return 0L;
               }
            }

            @Override
            public long getTime() {
               try {
                  return Files.getLastModifiedTime(resolved).toMillis();
               } catch (IOException e) {
                  return 0L;
               }
            }
         } : null;
      }

      @Override
      URL getResource(String name) {
         Path resovled = this.modulePath.resolve(name);

         try {
            return Files.exists(resovled) ? new URL("jrt:" + this.modulePath + "/" + name) : null;
         } catch (MalformedURLException e) {
            return null;
         }
      }

      @Override
      InputStream getResourceAsStream(String name) {
         try {
            return Files.newInputStream(this.modulePath.resolve(name));
         } catch (IOException e) {
            return null;
         }
      }

      @Override
      public String toString() {
         return this.modulePath.toString();
      }
   }

   private static class JrtModules extends ClassPath.AbstractPathEntry {
      private final ModularRuntimeImage modularRuntimeImage = new ModularRuntimeImage();
      private final ClassPath.JrtModule[] modules;

      public JrtModules(String path) throws IOException {
         this.modules = this.modularRuntimeImage.list(path).stream().map(ClassPath.JrtModule::new).toArray(ClassPath.JrtModule[]::new);
      }

      @Override
      public void close() throws IOException {
         if (this.modules != null) {
            for (ClassPath.JrtModule module : this.modules) {
               module.close();
            }
         }

         if (this.modularRuntimeImage != null) {
            this.modularRuntimeImage.close();
         }
      }

      @Override
      ClassPath.ClassFile getClassFile(String name, String suffix) {
         for (ClassPath.JrtModule module : this.modules) {
            ClassPath.ClassFile classFile = module.getClassFile(name, suffix);
            if (classFile != null) {
               return classFile;
            }
         }

         return null;
      }

      @Override
      URL getResource(String name) {
         for (ClassPath.JrtModule module : this.modules) {
            URL url = module.getResource(name);
            if (url != null) {
               return url;
            }
         }

         return null;
      }

      @Override
      InputStream getResourceAsStream(String name) {
         for (ClassPath.JrtModule module : this.modules) {
            InputStream inputStream = module.getResourceAsStream(name);
            if (inputStream != null) {
               return inputStream;
            }
         }

         return null;
      }

      @Override
      public String toString() {
         return Arrays.toString(this.modules);
      }
   }

   private static class Module extends ClassPath.AbstractZip {
      Module(ZipFile zip) {
         super(zip);
      }

      @Override
      protected String toEntryName(String name, String suffix) {
         return "classes/" + ClassPath.packageToFolder(name) + suffix;
      }
   }
}
