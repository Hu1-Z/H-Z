package crash_assistant_relocated_libs.jexl3.parser;

public class ASTModNode extends JexlNode {
   public ASTModNode(int id) {
      super(id);
   }

   public ASTModNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
