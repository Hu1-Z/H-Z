package crash_assistant_relocated_libs.jexl3.parser;

public class ASTTryResources extends JexlLexicalNode {
   private static final long serialVersionUID = 1L;

   public ASTTryResources(int id) {
      super(id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
