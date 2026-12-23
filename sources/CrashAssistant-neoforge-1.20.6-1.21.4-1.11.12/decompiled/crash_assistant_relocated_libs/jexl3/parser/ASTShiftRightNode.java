package crash_assistant_relocated_libs.jexl3.parser;

public class ASTShiftRightNode extends JexlNode {
   public ASTShiftRightNode(int id) {
      super(id);
   }

   public ASTShiftRightNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
