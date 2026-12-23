package crash_assistant_relocated_libs.jexl3.parser;

public class ASTArguments extends JexlNode {
   public ASTArguments(int id) {
      super(id);
   }

   public ASTArguments(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
