package crash_assistant_relocated_libs.jexl3.parser;

public class ASTTrueNode extends JexlNode {
   public ASTTrueNode(int id) {
      super(id);
   }

   public ASTTrueNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
