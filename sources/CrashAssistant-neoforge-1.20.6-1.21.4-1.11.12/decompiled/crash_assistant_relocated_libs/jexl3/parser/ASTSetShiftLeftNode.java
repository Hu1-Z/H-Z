package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetShiftLeftNode extends JexlNode {
   public ASTSetShiftLeftNode(int id) {
      super(id);
   }

   public ASTSetShiftLeftNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
