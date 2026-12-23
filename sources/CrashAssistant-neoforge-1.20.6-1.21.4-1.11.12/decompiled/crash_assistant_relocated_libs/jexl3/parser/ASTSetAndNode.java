package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetAndNode extends JexlNode {
   public ASTSetAndNode(int id) {
      super(id);
   }

   public ASTSetAndNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
