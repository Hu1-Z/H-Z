package crash_assistant_relocated_libs.jexl3.parser;

public class ASTForeachStatement extends JexlLexicalNode {
   private static final long serialVersionUID = 1L;
   private int loopForm;

   public ASTForeachStatement(int id) {
      super(id);
   }

   public ASTForeachStatement(Parser p, int id) {
      super(id);
   }

   public int getLoopForm() {
      return this.loopForm;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   void setLoopForm(int form) {
      this.loopForm = form;
   }
}
