package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetModNode extends JexlNode {
   public ASTSetModNode(int id) {
      super(id);
   }

   public ASTSetModNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
