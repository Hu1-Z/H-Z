package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetShiftRightNode extends JexlNode {
   public ASTSetShiftRightNode(int id) {
      super(id);
   }

   public ASTSetShiftRightNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
