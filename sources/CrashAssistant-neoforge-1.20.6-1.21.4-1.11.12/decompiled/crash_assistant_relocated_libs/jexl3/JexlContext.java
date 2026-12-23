package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

public interface JexlContext {
   Object get(String var1);

   boolean has(String var1);

   void set(String var1, Object var2);

   interface AnnotationProcessor {
      Object processAnnotation(String var1, Object[] var2, Callable<Object> var3) throws Exception;
   }

   interface CancellationHandle {
      AtomicBoolean getCancellation();
   }

   interface ClassNameResolver extends JexlUberspect.ClassNameResolver {
   }

   interface ModuleProcessor {
      Object processModule(JexlEngine var1, JexlInfo var2, String var3, String var4);
   }

   interface NamespaceFunctor {
      Object createFunctor(JexlContext var1);
   }

   interface NamespaceResolver {
      Object resolveNamespace(String var1);
   }

   interface OptionsHandle {
      JexlOptions getEngineOptions();
   }

   interface PragmaProcessor {
      default void processPragma(JexlOptions opts, String key, Object value) {
         this.processPragma(key, value);
      }

      @Deprecated
      void processPragma(String var1, Object var2);
   }

   interface ThreadLocal extends JexlContext {
   }
}
