package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSizeFunction extends JexlNode {
   public ASTSizeFunction(int id) {
      super(id);
   }

   public ASTSizeFunction(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
