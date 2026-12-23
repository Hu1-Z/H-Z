package crash_assistant_relocated_libs.jexl3.parser;

public class ASTAssignment extends JexlNode {
   public ASTAssignment(int id) {
      super(id);
   }

   public ASTAssignment(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
