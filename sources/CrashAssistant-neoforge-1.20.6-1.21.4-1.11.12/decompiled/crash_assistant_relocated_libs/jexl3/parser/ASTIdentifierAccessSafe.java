package crash_assistant_relocated_libs.jexl3.parser;

public class ASTIdentifierAccessSafe extends ASTIdentifierAccess {
   private static final long serialVersionUID = 1L;

   ASTIdentifierAccessSafe(int id) {
      super(id);
   }

   @Override
   public boolean isSafe() {
      return true;
   }
}
