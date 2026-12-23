package crash_assistant_relocated_libs.jexl3;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;

public interface JexlScript {
   Callable<Object> callable(JexlContext var1);

   Callable<Object> callable(JexlContext var1, Object... var2);

   JexlScript curry(Object... var1);

   Object execute(JexlContext var1);

   Object execute(JexlContext var1, Object... var2);

   String[] getLocalVariables();

   String[] getParameters();

   String getParsedText();

   String getParsedText(int var1);

   Map<String, Object> getPragmas();

   String getSourceText();

   String[] getUnboundParameters();

   Set<List<String>> getVariables();
}
