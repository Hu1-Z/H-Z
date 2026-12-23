package crash_assistant_relocated_libs.jexl3.parser;

public class ASTTernaryNode extends JexlNode {
   public ASTTernaryNode(int id) {
      super(id);
   }

   public ASTTernaryNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
