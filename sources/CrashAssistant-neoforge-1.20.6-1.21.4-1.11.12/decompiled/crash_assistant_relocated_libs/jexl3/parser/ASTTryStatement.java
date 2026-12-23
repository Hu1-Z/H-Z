package crash_assistant_relocated_libs.jexl3.parser;

public class ASTTryStatement extends JexlLexicalNode {
   private static final long serialVersionUID = 1L;
   private int tryForm;

   public ASTTryStatement(int id) {
      super(id);
   }

   public void catchClause() {
      this.tryForm |= 1;
   }

   public void finallyClause() {
      this.tryForm |= 2;
   }

   public boolean hasCatchClause() {
      return (this.tryForm & 1) != 0;
   }

   public boolean hasFinallyClause() {
      return (this.tryForm & 2) != 0;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
