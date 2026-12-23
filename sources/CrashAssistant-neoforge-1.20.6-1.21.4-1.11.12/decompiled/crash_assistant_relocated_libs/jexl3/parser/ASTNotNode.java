package crash_assistant_relocated_libs.jexl3.parser;

public class ASTNotNode extends JexlNode {
   public ASTNotNode(int id) {
      super(id);
   }

   public ASTNotNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
