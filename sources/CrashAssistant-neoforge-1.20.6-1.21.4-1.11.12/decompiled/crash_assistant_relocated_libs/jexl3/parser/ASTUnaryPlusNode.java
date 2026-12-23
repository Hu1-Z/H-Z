package crash_assistant_relocated_libs.jexl3.parser;

public class ASTUnaryPlusNode extends JexlNode {
   public ASTUnaryPlusNode(int id) {
      super(id);
   }

   public ASTUnaryPlusNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
