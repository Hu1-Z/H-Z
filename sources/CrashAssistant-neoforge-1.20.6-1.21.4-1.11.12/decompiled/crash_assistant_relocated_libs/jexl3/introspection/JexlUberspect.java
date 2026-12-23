package crash_assistant_relocated_libs.jexl3.introspection;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlOperator;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public interface JexlUberspect {
   List<JexlUberspect.PropertyResolver> POJO = Collections.unmodifiableList(
      Arrays.asList(
         JexlUberspect.JexlResolver.PROPERTY,
         JexlUberspect.JexlResolver.MAP,
         JexlUberspect.JexlResolver.LIST,
         JexlUberspect.JexlResolver.DUCK,
         JexlUberspect.JexlResolver.FIELD,
         JexlUberspect.JexlResolver.CONTAINER
      )
   );
   List<JexlUberspect.PropertyResolver> MAP = Collections.unmodifiableList(
      Arrays.asList(
         JexlUberspect.JexlResolver.MAP,
         JexlUberspect.JexlResolver.LIST,
         JexlUberspect.JexlResolver.DUCK,
         JexlUberspect.JexlResolver.PROPERTY,
         JexlUberspect.JexlResolver.FIELD,
         JexlUberspect.JexlResolver.CONTAINER
      )
   );
   JexlUberspect.ResolverStrategy JEXL_STRATEGY = (op, obj) -> {
      if (op == JexlOperator.ARRAY_GET) {
         return MAP;
      } else if (op == JexlOperator.ARRAY_SET) {
         return MAP;
      } else {
         return op == null && obj instanceof Map ? MAP : POJO;
      }
   };
   JexlUberspect.ResolverStrategy MAP_STRATEGY = (op, obj) -> {
      if (op == JexlOperator.ARRAY_GET) {
         return MAP;
      } else if (op == JexlOperator.ARRAY_SET) {
         return MAP;
      } else {
         return obj instanceof Map ? MAP : POJO;
      }
   };

   JexlArithmetic.Uberspect getArithmetic(JexlArithmetic var1);

   default JexlOperator.Uberspect getOperator(JexlArithmetic arithmetic) {
      return null;
   }

   default Class<?> getClassByName(String className) {
      try {
         return Class.forName(className, false, this.getClassLoader());
      } catch (ClassNotFoundException ignore) {
         return null;
      }
   }

   ClassLoader getClassLoader();

   JexlMethod getConstructor(Object var1, Object... var2);

   Iterator<?> getIterator(Object var1);

   JexlMethod getMethod(Object var1, String var2, Object... var3);

   JexlPropertyGet getPropertyGet(List<JexlUberspect.PropertyResolver> var1, Object var2, Object var3);

   JexlPropertyGet getPropertyGet(Object var1, Object var2);

   JexlPropertySet getPropertySet(List<JexlUberspect.PropertyResolver> var1, Object var2, Object var3, Object var4);

   JexlPropertySet getPropertySet(Object var1, Object var2, Object var3);

   List<JexlUberspect.PropertyResolver> getResolvers(JexlOperator var1, Object var2);

   int getVersion();

   void setClassLoader(ClassLoader var1);

   interface ClassConstantResolver extends JexlUberspect.ClassNameResolver {
      Object resolveConstant(String var1);
   }

   interface ClassNameResolver {
      String resolveClassName(String var1);
   }

   interface ConstantResolverFactory {
      JexlUberspect.ClassConstantResolver createConstantResolver(Collection<String> var1);
   }

   enum JexlResolver implements JexlUberspect.PropertyResolver {
      PROPERTY,
      MAP,
      LIST,
      DUCK,
      FIELD,
      CONTAINER;

      @Override
      public final JexlPropertyGet getPropertyGet(JexlUberspect uber, Object obj, Object identifier) {
         return uber.getPropertyGet(Collections.singletonList(this), obj, identifier);
      }

      @Override
      public final JexlPropertySet getPropertySet(JexlUberspect uber, Object obj, Object identifier, Object arg) {
         return uber.getPropertySet(Collections.singletonList(this), obj, identifier, arg);
      }
   }

   interface PropertyResolver {
      JexlPropertyGet getPropertyGet(JexlUberspect var1, Object var2, Object var3);

      JexlPropertySet getPropertySet(JexlUberspect var1, Object var2, Object var3, Object var4);
   }

   interface ResolverStrategy {
      List<JexlUberspect.PropertyResolver> apply(JexlOperator var1, Object var2);
   }
}
