package crash_assistant_relocated_libs.jexl3.parser;

public class ASTAnnotatedStatement extends JexlNode {
   public ASTAnnotatedStatement(int id) {
      super(id);
   }

   public ASTAnnotatedStatement(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
