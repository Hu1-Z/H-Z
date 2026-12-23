package crash_assistant_relocated_libs.jexl3.parser;

public class ASTDoWhileStatement extends JexlNode {
   public ASTDoWhileStatement(int id) {
      super(id);
   }

   public ASTDoWhileStatement(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
