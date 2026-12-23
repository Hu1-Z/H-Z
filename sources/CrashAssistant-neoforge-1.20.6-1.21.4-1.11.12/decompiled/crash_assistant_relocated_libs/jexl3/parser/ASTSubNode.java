package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSubNode extends JexlNode {
   public ASTSubNode(int id) {
      super(id);
   }

   public ASTSubNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
