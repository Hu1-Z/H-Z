package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetShiftRightUnsignedNode extends JexlNode {
   public ASTSetShiftRightUnsignedNode(int id) {
      super(id);
   }

   public ASTSetShiftRightUnsignedNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
