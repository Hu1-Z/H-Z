package crash_assistant_relocated_libs.jexl3.parser;

public final class ASTJexlLambda extends ASTJexlScript {
   private static final long serialVersionUID = 1L;

   ASTJexlLambda(int id) {
      super(id);
   }

   @Override
   protected boolean isConstant(boolean literal) {
      return this.getCapturedVariables().length == 0;
   }

   public boolean isTopLevel() {
      return this.jjtGetParent() == null;
   }
}
