package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetMultNode extends JexlNode {
   public ASTSetMultNode(int id) {
      super(id);
   }

   public ASTSetMultNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
