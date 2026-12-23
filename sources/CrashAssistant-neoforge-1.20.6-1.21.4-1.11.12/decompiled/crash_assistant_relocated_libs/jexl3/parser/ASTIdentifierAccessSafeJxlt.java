package crash_assistant_relocated_libs.jexl3.parser;

public class ASTIdentifierAccessSafeJxlt extends ASTIdentifierAccessJxlt {
   private static final long serialVersionUID = 1L;

   ASTIdentifierAccessSafeJxlt(int id) {
      super(id);
   }

   @Override
   public boolean isSafe() {
      return true;
   }
}
