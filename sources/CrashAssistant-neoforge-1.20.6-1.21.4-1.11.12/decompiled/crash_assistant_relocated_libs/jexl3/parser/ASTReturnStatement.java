package crash_assistant_relocated_libs.jexl3.parser;

public class ASTReturnStatement extends JexlNode {
   public ASTReturnStatement(int id) {
      super(id);
   }

   public ASTReturnStatement(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
