package crash_assistant_relocated_libs.jexl3.parser;

public class ASTLTNode extends JexlNode {
   public ASTLTNode(int id) {
      super(id);
   }

   public ASTLTNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
