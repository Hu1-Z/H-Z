package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetOrNode extends JexlNode {
   public ASTSetOrNode(int id) {
      super(id);
   }

   public ASTSetOrNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
