package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class FqcnResolver implements JexlUberspect.ClassConstantResolver {
   private final JexlUberspect uberspect;
   private final Set<String> imports = Collections.synchronizedSet(new LinkedHashSet<>());
   private final Map<String, String> fqcns = new ConcurrentHashMap<>();
   private final FqcnResolver parent;

   FqcnResolver(FqcnResolver solver) {
      this.parent = Objects.requireNonNull(solver, "solver");
      this.uberspect = solver.uberspect;
   }

   FqcnResolver(JexlUberspect uber, Iterable<String> packages) {
      this.uberspect = Objects.requireNonNull(uber, "uberspect");
      this.parent = null;
      this.importCheck(packages);
   }

   String getQualifiedName(String name) {
      String fqcn;
      return this.parent != null && (fqcn = this.parent.getQualifiedName(name)) != null ? fqcn : this.fqcns.computeIfAbsent(name, this::solveClassName);
   }

   private String solveClassName(String name) {
      for (String pkg : this.imports) {
         for (char dot : new char[]{'.', '$'}) {
            Class<?> clazz = this.uberspect.getClassByName(pkg + dot + name);
            if (clazz != null) {
               return clazz.getName();
            }
         }
      }

      return null;
   }

   private void importCheck(Iterable<String> names) {
      if (names != null) {
         names.forEach(this::importCheck);
      }
   }

   private void importCheck(String name) {
      if (name != null && !name.isEmpty()) {
         Package pkg = Package.getPackage(name);
         if (pkg == null) {
            Class<?> clazz = this.uberspect.getClassByName(name);
            if (clazz == null) {
               throw new JexlException(null, "Cannot import '" + name + "' as it is neither a package nor a class");
            }

            this.fqcns.put(name, clazz.getName());
         }

         this.imports.add(name);
      }
   }

   FqcnResolver importPackages(Iterable<String> packages) {
      if (packages != null) {
         if (this.parent == null) {
            this.importCheck(packages);
         } else {
            packages.forEach(pkg -> {
               if (!this.parent.isImporting(pkg)) {
                  this.importCheck(pkg);
               }
            });
         }
      }

      return this;
   }

   boolean isImporting(String pkg) {
      return this.parent != null && this.parent.isImporting(pkg) ? true : this.imports.contains(pkg);
   }

   @Override
   public String resolveClassName(String name) {
      return this.getQualifiedName(name);
   }

   @Override
   public Object resolveConstant(String cname) {
      return this.getConstant(cname.split("\\."));
   }

   private Object getConstant(String... ids) {
      if (ids.length == 1) {
         String pname = ids[0];

         for (String cname : this.fqcns.keySet()) {
            Object constant = this.getConstant(cname, pname);
            if (constant != JexlEngine.TRY_FAILED) {
               return constant;
            }
         }
      } else if (ids.length == 2) {
         String cname = ids[0];
         String id = ids[1];
         String fqcn = this.resolveClassName(cname);
         if (fqcn != null) {
            Class<?> clazz = this.uberspect.getClassByName(fqcn);
            if (clazz != null) {
               JexlPropertyGet getter = this.uberspect.getPropertyGet(clazz, id);
               if (getter != null && getter.isConstant()) {
                  try {
                     return getter.invoke(clazz);
                  } catch (Exception var8) {
                  }
               }
            }
         }
      }

      return JexlEngine.TRY_FAILED;
   }
}
