package crash_assistant_relocated_libs.jexl3.parser;

public class ASTAnnotation extends JexlNode {
   private static final long serialVersionUID = 1L;
   private String name;

   ASTAnnotation(int id) {
      super(id);
   }

   public String getName() {
      return this.name;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   void setName(String identifier) {
      if (identifier.charAt(0) == '@') {
         this.name = identifier.substring(1);
      } else {
         this.name = identifier;
      }
   }

   @Override
   public String toString() {
      return this.name;
   }
}
