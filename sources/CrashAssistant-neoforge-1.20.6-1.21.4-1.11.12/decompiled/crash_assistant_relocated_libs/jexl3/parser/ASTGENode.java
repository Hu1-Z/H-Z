package crash_assistant_relocated_libs.jexl3.parser;

public class ASTGENode extends JexlNode {
   public ASTGENode(int id) {
      super(id);
   }

   public ASTGENode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
