package crash_assistant_relocated_libs.jexl3.parser;

public final class ASTStringLiteral extends JexlNode implements JexlNode.Constant<String> {
   private static final long serialVersionUID = 1L;
   private String literal;

   ASTStringLiteral(int id) {
      super(id);
   }

   public String getLiteral() {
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
      this.literal = literal;
   }

   @Override
   public String toString() {
      return this.literal;
   }
}
