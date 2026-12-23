package crash_assistant_relocated_libs.jexl3.parser;

public class ASTNRNode extends JexlNode {
   public ASTNRNode(int id) {
      super(id);
   }

   public ASTNRNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
