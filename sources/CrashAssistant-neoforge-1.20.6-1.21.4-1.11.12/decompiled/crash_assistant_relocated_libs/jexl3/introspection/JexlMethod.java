package crash_assistant_relocated_libs.jexl3.introspection;

import crash_assistant_relocated_libs.jexl3.JexlException;

public interface JexlMethod {
   Class<?> getReturnType();

   Object invoke(Object var1, Object... var2) throws Exception;

   boolean isCacheable();

   boolean tryFailed(Object var1);

   Object tryInvoke(String var1, Object var2, Object... var3) throws JexlException.TryFailed;
}
