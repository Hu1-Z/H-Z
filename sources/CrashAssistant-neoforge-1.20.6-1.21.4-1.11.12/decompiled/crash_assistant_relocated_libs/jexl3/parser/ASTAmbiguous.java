package crash_assistant_relocated_libs.jexl3.parser;

public final class ASTAmbiguous extends JexlNode {
   private static final long serialVersionUID = 1L;

   ASTAmbiguous(int id) {
      super(id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
