package crash_assistant_relocated_libs.jexl3.parser;

public class ASTMulNode extends JexlNode {
   public ASTMulNode(int id) {
      super(id);
   }

   public ASTMulNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
