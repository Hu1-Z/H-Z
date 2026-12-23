package crash_assistant_relocated_libs.jexl3.parser;

public class ASTBitwiseXorNode extends JexlNode {
   public ASTBitwiseXorNode(int id) {
      super(id);
   }

   public ASTBitwiseXorNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
