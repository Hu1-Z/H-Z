package crash_assistant_relocated_libs.jexl3.parser;

public class ASTShiftLeftNode extends JexlNode {
   public ASTShiftLeftNode(int id) {
      super(id);
   }

   public ASTShiftLeftNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
