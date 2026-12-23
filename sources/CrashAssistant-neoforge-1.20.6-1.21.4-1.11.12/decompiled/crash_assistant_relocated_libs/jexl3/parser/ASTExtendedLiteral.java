package crash_assistant_relocated_libs.jexl3.parser;

public class ASTExtendedLiteral extends JexlNode {
   public ASTExtendedLiteral(int id) {
      super(id);
   }

   public ASTExtendedLiteral(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
