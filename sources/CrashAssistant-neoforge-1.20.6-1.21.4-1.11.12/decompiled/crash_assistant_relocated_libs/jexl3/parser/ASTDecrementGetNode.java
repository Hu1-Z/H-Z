package crash_assistant_relocated_libs.jexl3.parser;

public class ASTDecrementGetNode extends JexlNode {
   public ASTDecrementGetNode(int id) {
      super(id);
   }

   public ASTDecrementGetNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
