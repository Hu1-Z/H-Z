package crash_assistant_relocated_libs.jexl3.parser;

public class ASTEWNode extends JexlNode {
   public ASTEWNode(int id) {
      super(id);
   }

   public ASTEWNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
