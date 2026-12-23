package crash_assistant_relocated_libs.jexl3.parser;

public class ASTNullpNode extends JexlNode {
   public ASTNullpNode(int id) {
      super(id);
   }

   public ASTNullpNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
