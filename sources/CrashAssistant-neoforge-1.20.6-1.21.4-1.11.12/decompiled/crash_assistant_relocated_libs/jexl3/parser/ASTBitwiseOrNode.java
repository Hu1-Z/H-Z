package crash_assistant_relocated_libs.jexl3.parser;

public class ASTBitwiseOrNode extends JexlNode {
   public ASTBitwiseOrNode(int id) {
      super(id);
   }

   public ASTBitwiseOrNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
