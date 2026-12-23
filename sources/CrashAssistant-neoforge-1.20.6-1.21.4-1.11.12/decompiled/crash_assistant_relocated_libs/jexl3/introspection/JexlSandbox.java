package crash_assistant_relocated_libs.jexl3.introspection;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public final class JexlSandbox {
   public static final String NULL = "?";
   static final JexlSandbox.Names ALLOW_NAMES = new JexlSandbox.Names() {
      @Override
      public boolean add(String name) {
         return false;
      }

      @Override
      public String toString() {
         return "allowAll";
      }
   };
   private static final JexlSandbox.Names BLOCK_NAMES = new JexlSandbox.Names() {
      @Override
      public boolean add(String name) {
         return false;
      }

      @Override
      public String get(String name) {
         return name == null ? "?" : null;
      }

      @Override
      public String toString() {
         return "blockAll";
      }
   };
   private static final JexlSandbox.Permissions BLOCK_ALL = new JexlSandbox.Permissions(false, BLOCK_NAMES, BLOCK_NAMES, BLOCK_NAMES);
   private static final JexlSandbox.Permissions ALLOW_ALL = new JexlSandbox.Permissions(false, ALLOW_NAMES, ALLOW_NAMES, ALLOW_NAMES);
   private final Map<String, JexlSandbox.Permissions> sandbox;
   private final boolean inherit;
   private final boolean allow;

   public JexlSandbox() {
      this(true, false, null);
   }

   public JexlSandbox(boolean ab) {
      this(ab, false, null);
   }

   public JexlSandbox(boolean ab, boolean inh) {
      this(ab, inh, null);
   }

   private JexlSandbox(boolean ab, boolean inh, Map<String, JexlSandbox.Permissions> map) {
      this.allow = ab;
      this.inherit = inh;
      this.sandbox = map != null ? map : new HashMap<>();
   }

   static Class<?> forName(String cname) {
      try {
         return Class.forName(cname);
      } catch (Exception xany) {
         return null;
      }
   }

   public JexlSandbox.Permissions allow(String clazz) {
      return this.permissions(clazz, true, true, true);
   }

   public JexlSandbox.Permissions block(String clazz) {
      return this.permissions(clazz, false, false, false);
   }

   public JexlSandbox copy() {
      Map<String, JexlSandbox.Permissions> map = new ConcurrentHashMap<>();

      for (Entry<String, JexlSandbox.Permissions> entry : this.sandbox.entrySet()) {
         map.put(entry.getKey(), entry.getValue().copy());
      }

      return new JexlSandbox(this.allow, this.inherit, map);
   }

   public String execute(Class<?> clazz, String name) {
      String m = this.get(clazz).execute().get(name);
      return "".equals(name) && m != null ? clazz.getName() : m;
   }

   @Deprecated
   public String execute(String clazz, String name) {
      String m = this.get(clazz).execute().get(name);
      return "".equals(name) && m != null ? clazz : m;
   }

   public JexlSandbox.Permissions get(String clazz) {
      return this.get(forName(clazz));
   }

   public JexlSandbox.Permissions get(Class<?> clazz) {
      return this.compute(clazz, true);
   }

   private static JexlSandbox.Permissions inheritable(JexlSandbox.Permissions p) {
      return p != null && p.isInheritable() ? p : null;
   }

   private JexlSandbox.Permissions compute(Class<?> clazz, boolean store) {
      if (clazz == null) {
         return BLOCK_ALL;
      }

      String className = clazz.getName();
      JexlSandbox.Permissions permissions = this.sandbox.get(className);
      if (permissions == null) {
         if (this.inherit) {
            Class<?>[] interfaces = clazz.getInterfaces();

            for (int i = 0; permissions == null && i < interfaces.length; i++) {
               permissions = inheritable(this.compute(interfaces[i], false));
            }

            if (permissions == null) {
               Class<?> superClazz = clazz.getSuperclass();
               if (null != superClazz) {
                  permissions = inheritable(this.compute(superClazz, false));
               }
            }
         }

         if (permissions == null) {
            permissions = this.allow ? ALLOW_ALL : BLOCK_ALL;
         }

         if (store) {
            this.sandbox.put(className, permissions);
         }
      }

      return permissions;
   }

   public JexlSandbox.Permissions permissions(String clazz, boolean readFlag, boolean writeFlag, boolean executeFlag) {
      return this.permissions(clazz, this.inherit, readFlag, writeFlag, executeFlag);
   }

   public JexlSandbox.Permissions permissions(String clazz, boolean inhf, boolean readf, boolean writef, boolean execf) {
      JexlSandbox.Permissions box = new JexlSandbox.Permissions(inhf, readf, writef, execf);
      this.sandbox.put(clazz, box);
      return box;
   }

   public String read(Class<?> clazz, String name) {
      return this.get(clazz).read().get(name);
   }

   public String write(Class<?> clazz, String name) {
      return this.get(clazz).write().get(name);
   }

   @Deprecated
   public String write(String clazz, String name) {
      return this.get(clazz).write().get(name);
   }

   @Deprecated
   public JexlSandbox.Permissions black(String clazz) {
      return this.block(clazz);
   }

   @Deprecated
   public String read(String clazz, String name) {
      return this.get(clazz).read().get(name);
   }

   @Deprecated
   public JexlSandbox.Permissions white(String clazz) {
      return this.allow(clazz);
   }

   static class AllowSet extends JexlSandbox.Names {
      private Map<String, String> names;

      @Override
      public boolean add(String name) {
         if (this.names == null) {
            this.names = new HashMap<>();
         }

         return this.names.put(name, name) == null;
      }

      @Override
      public boolean alias(String name, String alias) {
         if (this.names == null) {
            this.names = new HashMap<>();
         }

         return this.names.put(alias, name) == null;
      }

      @Override
      protected JexlSandbox.Names copy() {
         JexlSandbox.AllowSet copy = new JexlSandbox.AllowSet();
         copy.names = this.names == null ? null : new HashMap<>(this.names);
         return copy;
      }

      @Override
      public String get(String name) {
         if (this.names == null) {
            return name;
         }

         String actual = this.names.get(name);
         return name == null && actual == null && !this.names.containsKey(null) ? "?" : actual;
      }

      @Override
      public String toString() {
         return "allow{" + (this.names == null ? "all" : Objects.toString(this.names.entrySet())) + "}";
      }
   }

   @Deprecated
   public static final class BlackSet extends JexlSandbox.BlockSet {
   }

   static class BlockSet extends JexlSandbox.Names {
      private Set<String> names;

      @Override
      public boolean add(String name) {
         if (this.names == null) {
            this.names = new HashSet<>();
         }

         return this.names.add(name);
      }

      @Override
      protected JexlSandbox.Names copy() {
         JexlSandbox.BlockSet copy = new JexlSandbox.BlockSet();
         copy.names = this.names == null ? null : new HashSet<>(this.names);
         return copy;
      }

      @Override
      public String get(String name) {
         if (this.names != null && !this.names.contains(name)) {
            return name;
         } else {
            return name != null ? null : "?";
         }
      }

      @Override
      public String toString() {
         return "block{" + (this.names == null ? "all" : Objects.toString(this.names)) + "}";
      }
   }

   public abstract static class Names {
      public abstract boolean add(String var1);

      public boolean alias(String name, String alias) {
         return false;
      }

      protected JexlSandbox.Names copy() {
         return this;
      }

      public String get(String name) {
         return name;
      }
   }

   public static final class Permissions {
      private final boolean inheritable;
      private final JexlSandbox.Names read;
      private final JexlSandbox.Names write;
      private final JexlSandbox.Names execute;

      Permissions(boolean inherit, boolean readFlag, boolean writeFlag, boolean executeFlag) {
         this(
            inherit,
            readFlag ? new JexlSandbox.AllowSet() : new JexlSandbox.BlockSet(),
            writeFlag ? new JexlSandbox.AllowSet() : new JexlSandbox.BlockSet(),
            executeFlag ? new JexlSandbox.AllowSet() : new JexlSandbox.BlockSet()
         );
      }

      Permissions(boolean inherit, JexlSandbox.Names nread, JexlSandbox.Names nwrite, JexlSandbox.Names nexecute) {
         this.read = nread != null ? nread : JexlSandbox.ALLOW_NAMES;
         this.write = nwrite != null ? nwrite : JexlSandbox.ALLOW_NAMES;
         this.execute = nexecute != null ? nexecute : JexlSandbox.ALLOW_NAMES;
         this.inheritable = inherit;
      }

      JexlSandbox.Permissions copy() {
         return new JexlSandbox.Permissions(this.inheritable, this.read.copy(), this.write.copy(), this.execute.copy());
      }

      public JexlSandbox.Names execute() {
         return this.execute;
      }

      public JexlSandbox.Permissions execute(String... methodNames) {
         for (String methodName : methodNames) {
            this.execute.add(methodName);
         }

         return this;
      }

      public boolean isInheritable() {
         return this.inheritable;
      }

      public JexlSandbox.Names read() {
         return this.read;
      }

      public JexlSandbox.Permissions read(String... propertyNames) {
         for (String propertyName : propertyNames) {
            this.read.add(propertyName);
         }

         return this;
      }

      public JexlSandbox.Names write() {
         return this.write;
      }

      public JexlSandbox.Permissions write(String... propertyNames) {
         for (String propertyName : propertyNames) {
            this.write.add(propertyName);
         }

         return this;
      }
   }

   @Deprecated
   public static final class WhiteSet extends JexlSandbox.AllowSet {
   }
}
