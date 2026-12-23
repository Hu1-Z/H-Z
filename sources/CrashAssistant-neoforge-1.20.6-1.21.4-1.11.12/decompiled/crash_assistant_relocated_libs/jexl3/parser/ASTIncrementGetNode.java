package crash_assistant_relocated_libs.jexl3.parser;

public class ASTIncrementGetNode extends JexlNode {
   public ASTIncrementGetNode(int id) {
      super(id);
   }

   public ASTIncrementGetNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
