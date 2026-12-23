package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.JxltEngine;
import crash_assistant_relocated_libs.jexl3.internal.Scope;

public final class ASTJxltLiteral extends JexlNode implements JexlNode.JxltHandle {
   private static final long serialVersionUID = 1L;
   private String literal;
   private transient JxltEngine.Expression jxltExpression;

   ASTJxltLiteral(int id) {
      super(id);
   }

   @Override
   public String getExpressionSource() {
      return this.literal;
   }

   @Override
   public JxltEngine.Expression getExpression() {
      return this.jxltExpression;
   }

   public String getLiteral() {
      return this.literal;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   @Override
   public void setExpression(JxltEngine.Expression e) {
      this.jxltExpression = e;
   }

   void setLiteral(String src, Scope scope) {
      this.literal = src;
      this.jxltExpression = JexlParser.parseInterpolation(this.jexlInfo(), src, scope);
   }

   @Override
   public String toString() {
      return this.literal;
   }
}
