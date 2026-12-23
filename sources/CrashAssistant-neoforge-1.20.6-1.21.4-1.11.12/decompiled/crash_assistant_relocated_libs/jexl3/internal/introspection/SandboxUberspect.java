package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlOperator;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertySet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlSandbox;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public final class SandboxUberspect implements JexlUberspect {
   private final JexlUberspect uberspect;
   private final JexlSandbox sandbox;

   private static boolean eq(Object lhs, Object rhs) {
      return lhs == rhs;
   }

   public SandboxUberspect(JexlUberspect theUberspect, JexlSandbox theSandbox) {
      Objects.requireNonNull(theSandbox, "theSandbox");
      Objects.requireNonNull(theUberspect, "theUberspect");
      this.uberspect = theUberspect;
      this.sandbox = theSandbox.copy();
   }

   @Override
   public JexlArithmetic.Uberspect getArithmetic(JexlArithmetic arithmetic) {
      return this.uberspect.getArithmetic(arithmetic);
   }

   @Override
   public Class<?> getClassByName(String className) {
      return this.uberspect.getClassByName(className);
   }

   @Override
   public ClassLoader getClassLoader() {
      return this.uberspect.getClassLoader();
   }

   @Override
   public JexlMethod getConstructor(Object ctorHandle, Object... args) {
      String className;
      if (ctorHandle instanceof Class) {
         className = this.sandbox.execute((Class<?>)ctorHandle, "");
      } else if (ctorHandle != null) {
         className = this.sandbox.execute(ctorHandle.toString(), "");
      } else {
         className = null;
      }

      return className != null && className != "?" ? this.uberspect.getConstructor(className, args) : null;
   }

   @Override
   public Iterator<?> getIterator(Object obj) {
      return this.uberspect.getIterator(obj);
   }

   @Override
   public JexlMethod getMethod(Object obj, String method, Object... args) {
      if (obj != null && method != null) {
         Class<?> clazz = obj instanceof Class ? (Class)obj : obj.getClass();
         String actual = this.sandbox.execute(clazz, method);
         if (actual != null && actual != "?") {
            return this.uberspect.getMethod(obj, actual, args);
         }
      }

      return null;
   }

   @Override
   public JexlPropertyGet getPropertyGet(List<JexlUberspect.PropertyResolver> resolvers, Object obj, Object identifier) {
      if (obj != null) {
         Class<?> clazz = obj instanceof Class ? (Class)obj : obj.getClass();
         if (identifier != null) {
            String property = identifier.toString();
            String actual = this.sandbox.read(clazz, property);
            if (actual != null) {
               Object pty = eq(actual, property) ? identifier : actual;
               return this.uberspect.getPropertyGet(resolvers, obj, pty);
            }
         } else {
            String actual = this.sandbox.read(clazz, null);
            if (actual != "?") {
               return this.uberspect.getPropertyGet(resolvers, obj, null);
            }
         }
      }

      return null;
   }

   @Override
   public JexlPropertyGet getPropertyGet(Object obj, Object identifier) {
      return this.getPropertyGet(null, obj, identifier);
   }

   @Override
   public JexlPropertySet getPropertySet(List<JexlUberspect.PropertyResolver> resolvers, Object obj, Object identifier, Object arg) {
      if (obj != null) {
         Class<?> clazz = obj instanceof Class ? (Class)obj : obj.getClass();
         if (identifier != null) {
            String property = identifier.toString();
            String actual = this.sandbox.write(clazz, property);
            if (actual != null) {
               Object pty = eq(actual, property) ? identifier : actual;
               return this.uberspect.getPropertySet(resolvers, obj, pty, arg);
            }
         } else {
            String actual = this.sandbox.write(clazz, null);
            if (actual != "?") {
               return this.uberspect.getPropertySet(resolvers, obj, null, arg);
            }
         }
      }

      return null;
   }

   @Override
   public JexlPropertySet getPropertySet(Object obj, Object identifier, Object arg) {
      return this.getPropertySet(null, obj, identifier, arg);
   }

   @Override
   public List<JexlUberspect.PropertyResolver> getResolvers(JexlOperator op, Object obj) {
      return this.uberspect.getResolvers(op, obj);
   }

   @Override
   public int getVersion() {
      return this.uberspect.getVersion();
   }

   @Override
   public void setClassLoader(ClassLoader loader) {
      this.uberspect.setClassLoader(loader);
   }
}
