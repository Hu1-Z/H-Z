package crash_assistant_relocated_libs.jexl3.parser;

public class ASTArrayAccess extends JexlLexicalNode {
   private static final long serialVersionUID = 1L;
   private long safe;

   public ASTArrayAccess(int id) {
      super(id);
   }

   public ASTArrayAccess(Parser p, int id) {
      super(id);
   }

   public boolean isSafeChild(int c) {
      return (this.safe & 1L << c) != 0L;
   }

   @Override
   public boolean isSafeLhs(boolean safe) {
      return this.isSafeChild(0) || super.isSafeLhs(safe);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   void setSafe(long s) {
      this.safe = s;
   }
}
