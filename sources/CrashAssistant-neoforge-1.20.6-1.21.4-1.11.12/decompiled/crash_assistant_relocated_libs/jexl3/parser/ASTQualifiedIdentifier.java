package crash_assistant_relocated_libs.jexl3.parser;

public class ASTQualifiedIdentifier extends JexlNode {
   private static final long serialVersionUID = 1L;
   protected String name;

   ASTQualifiedIdentifier(int id) {
      super(id);
   }

   public String getName() {
      return this.name;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   public void setName(String qualified) {
      this.name = qualified;
   }

   @Override
   public String toString() {
      return this.name;
   }
}
