package crash_assistant_relocated_libs.jexl3.parser;

public final class ASTNumberLiteral extends JexlNode implements JexlNode.Constant<Number> {
   private static final long serialVersionUID = 1L;
   private final NumberParser nlp = new NumberParser();

   ASTNumberLiteral(int id) {
      super(id);
   }

   public Number getLiteral() {
      return this.nlp.getLiteralValue();
   }

   public Class<? extends Number> getLiteralClass() {
      return this.nlp.getLiteralClass();
   }

   @Override
   protected boolean isConstant(boolean literal) {
      return true;
   }

   public boolean isInteger() {
      return this.nlp.isInteger();
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   void setNatural(String s) {
      this.nlp.assignNatural(s);
   }

   void setReal(String s) {
      this.nlp.assignReal(s);
   }

   @Override
   public String toString() {
      return this.nlp.toString();
   }
}
