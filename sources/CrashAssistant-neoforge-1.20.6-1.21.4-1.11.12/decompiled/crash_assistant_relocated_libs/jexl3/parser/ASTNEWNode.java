package crash_assistant_relocated_libs.jexl3.parser;

public class ASTNEWNode extends JexlNode {
   public ASTNEWNode(int id) {
      super(id);
   }

   public ASTNEWNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
