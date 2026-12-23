package crash_assistant_relocated_libs.jexl3.internal.introspection;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;

final class ClassTool {
   private static final MethodHandle GET_MODULE;
   private static final MethodHandle GET_PKGNAME;
   private static final MethodHandle IS_EXPORTED;
   private static final Object JEXL_MODULE;

   static String getPackageName(Class<?> clz) {
      String pkgName = "";
      if (clz != null) {
         if (GET_PKGNAME != null) {
            try {
               return (String)GET_PKGNAME.invoke((Class)clz);
            } catch (Throwable xany) {
               return "";
            }
         }

         Class<?> clazz = clz;

         while (clazz.isArray()) {
            clazz = clazz.getComponentType();
         }

         if (clazz.isPrimitive()) {
            return "java.lang";
         }

         for (Class<?> walk = clazz.getEnclosingClass(); walk != null; walk = walk.getEnclosingClass()) {
            clazz = walk;
         }

         Package pkg = clazz.getPackage();
         if (pkg == null) {
            String name = clazz.getName();
            int dot = name.lastIndexOf(46);
            if (dot > 0) {
               pkgName = name.substring(0, dot);
            }
         } else {
            pkgName = pkg.getName();
         }
      }

      return pkgName;
   }

   static boolean isExported(Class<?> declarator) {
      if (IS_EXPORTED != null) {
         try {
            Object module = (Object)GET_MODULE.invoke((Class)declarator);
            if (module != null) {
               String pkgName = (String)GET_PKGNAME.invoke((Class)declarator);
               return (Boolean)IS_EXPORTED.invoke((Object)module, (String)pkgName, (Object)JEXL_MODULE);
            }
         } catch (Throwable var3) {
         }
      }

      return true;
   }

   static {
      Lookup LOOKUP = MethodHandles.lookup();
      MethodHandle getModule = null;
      MethodHandle getPackageName = null;
      MethodHandle isExported = null;
      Object myModule = null;

      try {
         Class<?> modulec = ClassTool.class.getClassLoader().loadClass("java.lang.Module");
         if (modulec != null) {
            getModule = LOOKUP.findVirtual(Class.class, "getModule", MethodType.methodType(modulec));
            if (getModule != null) {
               getPackageName = LOOKUP.findVirtual(Class.class, "getPackageName", MethodType.methodType(String.class));
               if (getPackageName != null) {
                  myModule = (Object)getModule.invoke((Class)ClassTool.class);
                  isExported = LOOKUP.findVirtual(modulec, "isExported", MethodType.methodType(boolean.class, String.class, modulec));
               }
            }
         }
      } catch (Throwable var6) {
      }

      JEXL_MODULE = myModule;
      GET_MODULE = getModule;
      GET_PKGNAME = getPackageName;
      IS_EXPORTED = isExported;
   }
}
