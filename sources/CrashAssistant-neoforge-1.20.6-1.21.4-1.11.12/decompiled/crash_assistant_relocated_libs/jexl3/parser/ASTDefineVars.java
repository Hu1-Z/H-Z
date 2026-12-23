package crash_assistant_relocated_libs.jexl3.parser;

public class ASTDefineVars extends JexlNode {
   public ASTDefineVars(int id) {
      super(id);
   }

   public ASTDefineVars(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
