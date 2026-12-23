package crash_assistant_relocated_libs.jexl3.parser;

public class ASTCaseExpression extends ASTCaseStatement {
   public ASTCaseExpression(int id) {
      super(id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
