package crash_assistant_relocated_libs.jexl3.parser;

public class ASTGetIncrementNode extends JexlNode {
   public ASTGetIncrementNode(int id) {
      super(id);
   }

   public ASTGetIncrementNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
