package crash_assistant_relocated_libs.jexl3.parser;

public class ASTDivNode extends JexlNode {
   public ASTDivNode(int id) {
      super(id);
   }

   public ASTDivNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
