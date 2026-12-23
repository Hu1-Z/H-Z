package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.annotations.NoJexl;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiPredicate;

public class Permissions implements JexlPermissions {
   static final Permissions.NoJexlClass NOJEXL_CLASS = new Permissions.NoJexlClass(Collections.emptySet(), Collections.emptySet()) {
      @Override
      boolean deny(Constructor<?> method) {
         return true;
      }

      @Override
      boolean deny(Field field) {
         return true;
      }

      @Override
      boolean deny(Method method) {
         return true;
      }
   };
   static final Permissions.NoJexlClass JEXL_CLASS = new Permissions.JexlClass(Collections.emptySet(), Collections.emptySet()) {
      @Override
      boolean deny(Constructor<?> method) {
         return false;
      }

      @Override
      boolean deny(Field field) {
         return false;
      }

      @Override
      boolean deny(Method method) {
         return false;
      }
   };
   static final Permissions.NoJexlPackage NOJEXL_PACKAGE = new Permissions.NoJexlPackage(Collections.emptyMap()) {
      @Override
      Permissions.NoJexlClass getNoJexl(Class<?> clazz) {
         return Permissions.NOJEXL_CLASS;
      }
   };
   static final Permissions.NoJexlPackage JEXL_PACKAGE = new Permissions.NoJexlPackage(Collections.emptyMap()) {
      @Override
      Permissions.NoJexlClass getNoJexl(Class<?> clazz) {
         return Permissions.JEXL_CLASS;
      }

      @Override
      boolean isPositive() {
         return true;
      }

      @Override
      public Permissions.NoJexlPackage copy() {
         return this;
      }
   };
   static final Permissions UNRESTRICTED = new Permissions();
   private final Map<String, Permissions.NoJexlPackage> packages;
   private final Set<String> allowed;

   static <T extends Permissions.Copyable<T>> Map<String, T> copyMap(Map<String, T> map) {
      Map<String, T> copy = new HashMap<>(map.size());

      for (Entry<String, T> entry : map.entrySet()) {
         copy.put(entry.getKey(), entry.getValue().copy());
      }

      return copy;
   }

   protected Permissions() {
      this.allowed = Collections.emptySet();
      this.packages = Collections.emptyMap();
   }

   protected Permissions(Set<String> perimeter, Map<String, Permissions.NoJexlPackage> nojexl) {
      this.allowed = perimeter;
      this.packages = nojexl;
   }

   public Permissions compose(String... src) {
      return new PermissionsParser().parse(new HashSet<>(this.allowed), copyMap(this.packages), src);
   }

   static String classKey(Class<?> clazz) {
      return classKey(clazz, null);
   }

   static String classKey(Class<?> clazz, StringBuilder strb) {
      StringBuilder keyb = strb;
      Class<?> outer = clazz.getEnclosingClass();
      if (outer != null) {
         if (keyb == null) {
            keyb = new StringBuilder();
         }

         classKey(outer, keyb);
         keyb.append('$');
      }

      if (keyb != null) {
         keyb.append(clazz.getSimpleName());
         return keyb.toString();
      } else {
         return clazz.getSimpleName();
      }
   }

   static boolean wildcardAllow(Set<String> allowed, String name) {
      boolean found = allowed == null || allowed.isEmpty() || allowed.contains(name);
      if (!found) {
         String wildcard = name;

         for (int i = name.length(); !found && i > 0; i = wildcard.lastIndexOf(46)) {
            wildcard = wildcard.substring(0, i);
            found = allowed.contains(wildcard + ".*");
         }
      }

      return found;
   }

   private Permissions.NoJexlPackage getNoJexlPackage(String packageName) {
      return this.packages.getOrDefault(packageName, JEXL_PACKAGE);
   }

   Map<String, Permissions.NoJexlPackage> getPackages() {
      return this.packages == null ? Collections.emptyMap() : Collections.unmodifiableMap(this.packages);
   }

   Set<String> getWildcards() {
      return this.allowed == null ? Collections.emptySet() : Collections.unmodifiableSet(this.allowed);
   }

   private boolean allowedPackage(String packageName) {
      if ((!this.allowed.isEmpty() || !this.packages.isEmpty()) && (this.allowed.isEmpty() || !wildcardAllow(this.allowed, packageName))) {
         Permissions.NoJexlPackage njp = this.packages.get(packageName);
         return njp != null && njp.isPositive();
      } else {
         return true;
      }
   }

   private <T> boolean specifiedAllow(Class<?> clazz, T name, BiPredicate<Permissions.NoJexlClass, T> check) {
      String packageName = ClassTool.getPackageName(clazz);
      if (this.allowedPackage(packageName)) {
         return true;
      } else {
         Permissions.NoJexlPackage njp = this.packages.get(packageName);
         if (njp != null && check != null) {
            Permissions.NoJexlClass njc = njp.getNoJexl(clazz);
            return njc != null ? check.test(njc, name) : !njp.hasAllowedClass();
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean allow(Class<?> clazz) {
      if (!this.validate(clazz)) {
         return false;
      }

      if (Proxy.isProxyClass(clazz)) {
         return true;
      }

      if (this.deny(clazz)) {
         return false;
      }

      for (Class<?> walk = clazz.getSuperclass(); walk != null && walk != Object.class; walk = walk.getSuperclass()) {
         if (this.deny(walk)) {
            return false;
         }
      }

      return this.allowedClass(clazz);
   }

   private boolean allowedClass(Class<?> clazz) {
      return this.specifiedAllow(clazz, clazz, (njc, c) -> njc.isPositive() || !njc.isEmpty());
   }

   private boolean allow(Class<?> clazz, Method method, boolean[] explicit) {
      try {
         Method override = clazz.getDeclaredMethod(method.getName(), method.getParameterTypes());
         if (override != method) {
            if (this.denyMethod(override)) {
               return false;
            }

            if (!explicit[0]) {
               explicit[0] = this.specifiedAllow(clazz, override, (njc, m) -> !njc.deny(m));
            }
         }

         return true;
      } catch (NoSuchMethodException ex) {
         return true;
      } catch (SecurityException ex) {
         return false;
      }
   }

   @Override
   public boolean allow(Constructor<?> ctor) {
      if (this.validate(ctor) && !this.deny(ctor)) {
         Class<?> clazz = ctor.getDeclaringClass();
         return this.deny(clazz) ? false : this.specifiedAllow(clazz, clazz, (njc, c) -> !njc.deny(ctor));
      } else {
         return false;
      }
   }

   @Override
   public boolean allow(Field field) {
      if (this.validate(field) && !this.deny(field)) {
         Class<?> clazz = field.getDeclaringClass();
         return this.deny(clazz) ? false : this.specifiedAllow(clazz, field, (njc, m) -> !njc.deny(m));
      } else {
         return false;
      }
   }

   @Override
   public boolean allow(Class<?> clazz, Method method) {
      if (this.validate(clazz) && this.validate(method)) {
         if ((method.getModifiers() & 8) == 0) {
            Class<?> declaring = method.getDeclaringClass();
            if (clazz != declaring) {
               if (this.deny(clazz) || !declaring.isAssignableFrom(clazz)) {
                  return false;
               }

               Permissions.NoJexlClass njc = this.getNoJexl(clazz, null);
               if (njc != null && njc.deny(method)) {
                  return false;
               }
            }
         }

         return this.allow(method);
      } else {
         return false;
      }
   }

   @Override
   public boolean allow(Class<?> clazz, Field field) {
      if (this.validate(clazz) && this.validate(field)) {
         if ((field.getModifiers() & 8) == 0) {
            Class<?> declaring = field.getDeclaringClass();
            if (clazz != declaring) {
               if (this.deny(clazz) || !declaring.isAssignableFrom(clazz)) {
                  return false;
               }

               Permissions.NoJexlClass njc = this.getNoJexl(clazz, null);
               if (njc != null && njc.deny(field)) {
                  return false;
               }
            }
         }

         return this.allow(field);
      } else {
         return false;
      }
   }

   @Override
   public boolean allow(Method method) {
      if (this.validate(method) && !this.denyMethod(method)) {
         Class<?> clazz = method.getDeclaringClass();
         boolean[] explicit = new boolean[]{this.specifiedAllow(clazz, method, (njc, m) -> !njc.deny(m))};

         for (Class<?> inter : clazz.getInterfaces()) {
            if (!this.allow(inter, method, explicit)) {
               return false;
            }
         }

         for (Class<?> var8 = clazz.getSuperclass(); var8 != null; var8 = var8.getSuperclass()) {
            if (!this.allow(var8, method, explicit)) {
               return false;
            }
         }

         return explicit[0];
      } else {
         return false;
      }
   }

   @Override
   public boolean allow(Package pack) {
      if (this.validate(pack) && !this.deny(pack)) {
         String name = pack.getName();
         Permissions.NoJexlPackage njp = this.packages.get(name);
         return njp == null ? this.allowedPackage(name) : !Objects.equals(NOJEXL_PACKAGE, njp);
      } else {
         return false;
      }
   }

   private boolean deny(Class<?> clazz) {
      if (clazz.isArray()) {
         return false;
      }

      NoJexl nojexl = clazz.getAnnotation(NoJexl.class);
      if (nojexl != null) {
         return true;
      }

      Permissions.NoJexlPackage njp = this.packages.get(ClassTool.getPackageName(clazz));
      return njp != null && Objects.equals(NOJEXL_CLASS, njp.getNoJexl(clazz));
   }

   private boolean deny(Constructor<?> ctor) {
      NoJexl nojexl = ctor.getAnnotation(NoJexl.class);
      return nojexl != null ? true : this.getNoJexl(ctor.getDeclaringClass()).deny(ctor);
   }

   private boolean deny(Field field) {
      NoJexl nojexl = field.getAnnotation(NoJexl.class);
      return nojexl != null ? true : this.getNoJexl(field.getDeclaringClass()).deny(field);
   }

   private boolean deny(Method method) {
      NoJexl nojexl = method.getAnnotation(NoJexl.class);
      return nojexl != null ? true : this.getNoJexl(method.getDeclaringClass()).deny(method);
   }

   private boolean deny(Package pack) {
      NoJexl nojexl = pack.getAnnotation(NoJexl.class);
      return nojexl != null ? true : Objects.equals(NOJEXL_PACKAGE, this.packages.get(pack.getName()));
   }

   private boolean denyMethod(Method method) {
      return this.deny(method) || this.deny(method.getDeclaringClass());
   }

   private Permissions.NoJexlClass getNoJexl(Class<?> clazz) {
      return this.getNoJexl(clazz, JEXL_CLASS);
   }

   private Permissions.NoJexlClass getNoJexl(Class<?> clazz, Permissions.NoJexlClass ifNone) {
      String pkgName = ClassTool.getPackageName(clazz);
      Permissions.NoJexlPackage njp = this.getNoJexlPackage(pkgName);
      if (njp != null) {
         Permissions.NoJexlClass njc = njp.getNoJexl(clazz);
         if (njc != null) {
            return njc;
         }
      }

      return ifNone;
   }

   static class AllowedNoJexlClass extends Permissions.NoJexlClass {
      AllowedNoJexlClass() {
      }

      AllowedNoJexlClass(Set<String> methods, Set<String> fields) {
         super(methods, fields);
      }

      public Permissions.AllowedNoJexlClass copy() {
         return new Permissions.AllowedNoJexlClass(new HashSet<>(this.methodNames), new HashSet<>(this.fieldNames));
      }

      @Override
      boolean isPositive() {
         return true;
      }
   }

   interface Copyable<T> {
      T copy();
   }

   static class JexlClass extends Permissions.NoJexlClass {
      JexlClass(Set<String> methods, Set<String> fields) {
         super(methods, fields);
      }

      JexlClass() {
      }

      public Permissions.JexlClass copy() {
         return new Permissions.JexlClass(new HashSet<>(this.methodNames), new HashSet<>(this.fieldNames));
      }

      @Override
      boolean deny(Constructor<?> method) {
         return !super.deny(method);
      }

      @Override
      boolean deny(Field field) {
         return !super.deny(field);
      }

      @Override
      boolean deny(Method method) {
         return !super.deny(method);
      }

      @Override
      boolean isPositive() {
         return true;
      }
   }

   static class JexlPackage extends Permissions.NoJexlPackage {
      JexlPackage(Map<String, Permissions.NoJexlClass> map) {
         super(map);
      }

      @Override
      Permissions.NoJexlClass getNoJexl(Class<?> clazz) {
         Permissions.NoJexlClass njc = this.nojexl.get(Permissions.classKey(clazz));
         return njc != null ? njc : Permissions.JEXL_CLASS;
      }

      @Override
      boolean isPositive() {
         return true;
      }

      public Permissions.JexlPackage copy() {
         return new Permissions.JexlPackage(Permissions.copyMap(this.nojexl));
      }
   }

   static class NoJexlClass implements Permissions.Copyable<Permissions.NoJexlClass> {
      final Set<String> methodNames;
      final Set<String> fieldNames;

      NoJexlClass() {
         this(new HashSet<>(), new HashSet<>());
      }

      NoJexlClass(Set<String> methods, Set<String> fields) {
         this.methodNames = methods;
         this.fieldNames = fields;
      }

      public Permissions.NoJexlClass copy() {
         return new Permissions.NoJexlClass(new HashSet<>(this.methodNames), new HashSet<>(this.fieldNames));
      }

      boolean deny(Constructor<?> method) {
         return this.methodNames.contains(method.getDeclaringClass().getSimpleName());
      }

      boolean deny(Field field) {
         return this.isEmpty() || this.fieldNames.contains(field.getName());
      }

      boolean deny(Method method) {
         return this.isEmpty() || this.methodNames.contains(method.getName());
      }

      boolean isEmpty() {
         return this.methodNames.isEmpty() && this.fieldNames.isEmpty();
      }

      boolean isPositive() {
         return false;
      }
   }

   protected static class NoJexlPackage implements Permissions.Copyable<Permissions.NoJexlPackage> {
      final Map<String, Permissions.NoJexlClass> nojexl;

      NoJexlPackage() {
         this(null);
      }

      NoJexlPackage(Map<String, Permissions.NoJexlClass> map) {
         this.nojexl = map != null && !map.isEmpty() ? map : new HashMap<>();
      }

      void addNoJexl(String key, Permissions.NoJexlClass njc) {
         if (njc == null) {
            this.nojexl.remove(key);
         } else {
            this.nojexl.put(key, njc);
         }
      }

      Permissions.NoJexlClass getNoJexl(Class<?> clazz) {
         return this.nojexl.get(Permissions.classKey(clazz));
      }

      boolean isEmpty() {
         return this.nojexl.isEmpty();
      }

      boolean hasAllowedClass() {
         for (Permissions.NoJexlClass njc : this.nojexl.values()) {
            if (njc.isPositive()) {
               return true;
            }
         }

         return false;
      }

      boolean isPositive() {
         return false;
      }

      public Permissions.NoJexlPackage copy() {
         return new Permissions.NoJexlPackage(Permissions.copyMap(this.nojexl));
      }
   }
}
