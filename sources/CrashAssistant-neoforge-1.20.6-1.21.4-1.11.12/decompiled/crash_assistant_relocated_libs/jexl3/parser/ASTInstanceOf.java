package crash_assistant_relocated_libs.jexl3.parser;

public class ASTInstanceOf extends JexlNode {
   public ASTInstanceOf(int id) {
      super(id);
   }

   public ASTInstanceOf(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
