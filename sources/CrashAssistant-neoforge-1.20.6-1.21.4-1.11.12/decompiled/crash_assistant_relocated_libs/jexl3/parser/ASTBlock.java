package crash_assistant_relocated_libs.jexl3.parser;

public class ASTBlock extends JexlLexicalNode {
   private static final long serialVersionUID = 1L;

   public ASTBlock(int id) {
      super(id);
   }

   public ASTBlock(Parser p, int id) {
      super(id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
