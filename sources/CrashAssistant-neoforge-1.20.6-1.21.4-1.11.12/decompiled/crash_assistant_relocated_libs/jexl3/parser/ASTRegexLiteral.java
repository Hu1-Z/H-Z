package crash_assistant_relocated_libs.jexl3.parser;

import java.util.Objects;
import java.util.regex.Pattern;

public final class ASTRegexLiteral extends JexlNode implements JexlNode.Constant<Pattern> {
   private static final long serialVersionUID = 1L;
   private Pattern literal;

   ASTRegexLiteral(int id) {
      super(id);
   }

   public Pattern getLiteral() {
      return this.literal;
   }

   @Override
   protected boolean isConstant(boolean literal) {
      return true;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   void setLiteral(String literal) {
      this.literal = Pattern.compile(literal);
   }

   @Override
   public String toString() {
      return Objects.toString(this.literal, "");
   }
}
