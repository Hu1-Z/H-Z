package crash_assistant_relocated_libs.jexl3.parser;

public class ASTAndNode extends JexlNode {
   public ASTAndNode(int id) {
      super(id);
   }

   public ASTAndNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
