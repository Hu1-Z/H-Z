package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSwitchExpression extends ASTSwitchStatement {
   public ASTSwitchExpression(int id) {
      super(id);
      this.isStatement = false;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
