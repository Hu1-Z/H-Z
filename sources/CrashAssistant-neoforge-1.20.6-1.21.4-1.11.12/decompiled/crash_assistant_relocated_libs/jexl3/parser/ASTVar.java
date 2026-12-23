package crash_assistant_relocated_libs.jexl3.parser;

public class ASTVar extends ASTIdentifier {
   private static final long serialVersionUID = 1L;

   public ASTVar(int id) {
      super(id);
   }

   public ASTVar(Parser p, int id) {
      super(id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
