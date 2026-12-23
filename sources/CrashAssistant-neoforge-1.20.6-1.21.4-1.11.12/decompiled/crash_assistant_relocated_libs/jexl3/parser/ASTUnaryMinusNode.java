package crash_assistant_relocated_libs.jexl3.parser;

public class ASTUnaryMinusNode extends JexlNode {
   public ASTUnaryMinusNode(int id) {
      super(id);
   }

   public ASTUnaryMinusNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
