package crash_assistant_relocated_libs.jexl3.parser;

public class ASTEQNode extends JexlNode {
   public ASTEQNode(int id) {
      super(id);
   }

   public ASTEQNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
