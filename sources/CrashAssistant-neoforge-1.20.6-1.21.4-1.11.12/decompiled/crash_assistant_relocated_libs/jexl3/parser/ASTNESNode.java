package crash_assistant_relocated_libs.jexl3.parser;

public class ASTNESNode extends JexlNode {
   public ASTNESNode(int id) {
      super(id);
   }

   public ASTNESNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
