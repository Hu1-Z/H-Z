package crash_assistant_relocated_libs.jexl3.parser;

public class ASTShiftRightUnsignedNode extends JexlNode {
   public ASTShiftRightUnsignedNode(int id) {
      super(id);
   }

   public ASTShiftRightUnsignedNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
