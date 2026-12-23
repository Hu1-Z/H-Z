package crash_assistant_relocated_libs.jexl3.parser;

public class ASTWhileStatement extends JexlNode {
   public ASTWhileStatement(int id) {
      super(id);
   }

   public ASTWhileStatement(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
