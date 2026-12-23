package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.JxltEngine;
import crash_assistant_relocated_libs.jexl3.internal.Scope;

public class ASTIdentifierAccessJxlt extends ASTIdentifierAccess implements JexlNode.JxltHandle {
   protected transient JxltEngine.Expression jxltExpression;

   ASTIdentifierAccessJxlt(int id) {
      super(id);
   }

   @Override
   public String getExpressionSource() {
      return this.getName();
   }

   @Override
   public JxltEngine.Expression getExpression() {
      return this.jxltExpression;
   }

   @Override
   public boolean isExpression() {
      return true;
   }

   @Override
   public void setExpression(JxltEngine.Expression tp) {
      this.jxltExpression = tp;
   }

   public void setIdentifier(String src, Scope scope) {
      super.setIdentifier(src);
      this.jxltExpression = JexlParser.parseInterpolation(this.jexlInfo(), src, scope);
   }
}
