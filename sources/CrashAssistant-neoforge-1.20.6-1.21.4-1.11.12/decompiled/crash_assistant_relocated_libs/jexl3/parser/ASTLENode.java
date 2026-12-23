package crash_assistant_relocated_libs.jexl3.parser;

public class ASTLENode extends JexlNode {
   public ASTLENode(int id) {
      super(id);
   }

   public ASTLENode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
