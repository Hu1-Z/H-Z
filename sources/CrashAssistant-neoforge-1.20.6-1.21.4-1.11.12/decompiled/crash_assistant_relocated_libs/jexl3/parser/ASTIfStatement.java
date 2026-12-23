package crash_assistant_relocated_libs.jexl3.parser;

public class ASTIfStatement extends JexlNode {
   public ASTIfStatement(int id) {
      super(id);
   }

   public ASTIfStatement(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
