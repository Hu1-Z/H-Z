package crash_assistant_relocated_libs.jexl3.parser;

public class ASTBreak extends JexlNode {
   public ASTBreak(int id) {
      super(id);
   }

   public ASTBreak(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
