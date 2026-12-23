package crash_assistant_relocated_libs.jexl3.parser;

public class ASTEmptyFunction extends JexlNode {
   public ASTEmptyFunction(int id) {
      super(id);
   }

   public ASTEmptyFunction(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
