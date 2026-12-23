package crash_assistant_relocated_libs.jexl3.parser;

public class ASTThrowStatement extends JexlNode {
   public ASTThrowStatement(int id) {
      super(id);
   }

   public ASTThrowStatement(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
