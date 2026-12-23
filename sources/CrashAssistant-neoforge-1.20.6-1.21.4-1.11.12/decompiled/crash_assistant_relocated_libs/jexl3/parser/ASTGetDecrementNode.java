package crash_assistant_relocated_libs.jexl3.parser;

public class ASTGetDecrementNode extends JexlNode {
   public ASTGetDecrementNode(int id) {
      super(id);
   }

   public ASTGetDecrementNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
