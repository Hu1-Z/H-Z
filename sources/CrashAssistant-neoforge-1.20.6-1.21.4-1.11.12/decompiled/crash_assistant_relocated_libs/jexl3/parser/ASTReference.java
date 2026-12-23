package crash_assistant_relocated_libs.jexl3.parser;

public class ASTReference extends JexlNode {
   public ASTReference(int id) {
      super(id);
   }

   public ASTReference(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
