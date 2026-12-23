package crash_assistant_relocated_libs.jexl3;

import java.util.concurrent.Callable;

public interface JexlExpression {
   Callable<Object> callable(JexlContext var1);

   Object evaluate(JexlContext var1);

   String getParsedText();

   String getSourceText();
}
