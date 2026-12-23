package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetXorNode extends JexlNode {
   public ASTSetXorNode(int id) {
      super(id);
   }

   public ASTSetXorNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
