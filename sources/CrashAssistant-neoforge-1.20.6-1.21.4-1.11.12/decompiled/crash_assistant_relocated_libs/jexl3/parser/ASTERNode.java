package crash_assistant_relocated_libs.jexl3.parser;

public class ASTERNode extends JexlNode {
   public ASTERNode(int id) {
      super(id);
   }

   public ASTERNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
