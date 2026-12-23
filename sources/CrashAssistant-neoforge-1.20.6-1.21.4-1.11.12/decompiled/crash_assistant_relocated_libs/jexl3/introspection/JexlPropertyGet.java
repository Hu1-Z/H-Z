package crash_assistant_relocated_libs.jexl3.introspection;

import crash_assistant_relocated_libs.jexl3.JexlException;

public interface JexlPropertyGet {
   Object invoke(Object var1) throws Exception;

   boolean isCacheable();

   default boolean isConstant() {
      return false;
   }

   boolean tryFailed(Object var1);

   Object tryInvoke(Object var1, Object var2) throws JexlException.TryFailed;
}
