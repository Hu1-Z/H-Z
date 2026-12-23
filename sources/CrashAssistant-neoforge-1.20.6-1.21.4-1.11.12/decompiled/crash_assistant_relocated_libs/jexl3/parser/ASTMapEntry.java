package crash_assistant_relocated_libs.jexl3.parser;

public class ASTMapEntry extends JexlNode {
   public ASTMapEntry(int id) {
      super(id);
   }

   public ASTMapEntry(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
