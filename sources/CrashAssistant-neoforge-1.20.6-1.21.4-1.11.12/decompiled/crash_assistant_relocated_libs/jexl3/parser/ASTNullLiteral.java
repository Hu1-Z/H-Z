package crash_assistant_relocated_libs.jexl3.parser;

public class ASTNullLiteral extends JexlNode {
   public ASTNullLiteral(int id) {
      super(id);
   }

   public ASTNullLiteral(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
