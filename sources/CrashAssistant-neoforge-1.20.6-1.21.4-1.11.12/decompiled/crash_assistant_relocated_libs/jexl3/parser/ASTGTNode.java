package crash_assistant_relocated_libs.jexl3.parser;

public class ASTGTNode extends JexlNode {
   public ASTGTNode(int id) {
      super(id);
   }

   public ASTGTNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
