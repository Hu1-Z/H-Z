package crash_assistant_relocated_libs.jexl3.parser;

public final class ASTArrayLiteral extends ExtensibleNode {
   private static final long serialVersionUID = 1L;

   ASTArrayLiteral(int id) {
      super(id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
