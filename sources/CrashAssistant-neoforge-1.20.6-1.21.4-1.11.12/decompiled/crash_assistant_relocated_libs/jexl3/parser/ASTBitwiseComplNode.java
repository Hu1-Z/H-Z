package crash_assistant_relocated_libs.jexl3.parser;

public class ASTBitwiseComplNode extends JexlNode {
   public ASTBitwiseComplNode(int id) {
      super(id);
   }

   public ASTBitwiseComplNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
