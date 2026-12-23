package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;

public class ASTIdentifierAccess extends JexlNode {
   private static final long serialVersionUID = 1L;
   private String name;
   private Integer identifier;

   ASTIdentifierAccess(int id) {
      super(id);
   }

   public Object getIdentifier() {
      return this.identifier != null ? this.identifier : this.name;
   }

   public String getName() {
      return this.name;
   }

   public boolean isExpression() {
      return false;
   }

   @Override
   public boolean isGlobalVar() {
      return !this.isSafe() && !this.isExpression();
   }

   public boolean isSafe() {
      return false;
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   void setIdentifier(String id) {
      this.name = id;
      this.identifier = JexlArithmetic.parseIdentifier(id);
   }

   @Override
   public String toString() {
      return this.name;
   }
}
