package crash_assistant_relocated_libs.jexl3.parser;

public class ASTRangeNode extends JexlNode {
   public ASTRangeNode(int id) {
      super(id);
   }

   public ASTRangeNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
