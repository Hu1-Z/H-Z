package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.JexlFeatures;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.internal.Scope;

public interface JexlScriptParser {
   ASTJexlScript parse(JexlInfo var1, JexlFeatures var2, String var3, Scope var4);

   default ASTJexlScript jxltParse(JexlInfo info, JexlFeatures features, String src, Scope scope) {
      return this.parse(info, features, src, scope);
   }
}
