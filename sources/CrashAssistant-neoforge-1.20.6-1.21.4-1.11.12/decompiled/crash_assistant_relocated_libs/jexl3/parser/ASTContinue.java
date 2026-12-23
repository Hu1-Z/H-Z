package crash_assistant_relocated_libs.jexl3.parser;

public class ASTContinue extends JexlNode {
   public ASTContinue(int id) {
      super(id);
   }

   public ASTContinue(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
