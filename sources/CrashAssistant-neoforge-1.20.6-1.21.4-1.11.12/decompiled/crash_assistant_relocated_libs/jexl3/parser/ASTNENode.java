package crash_assistant_relocated_libs.jexl3.parser;

public class ASTNENode extends JexlNode {
   public ASTNENode(int id) {
      super(id);
   }

   public ASTNENode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
