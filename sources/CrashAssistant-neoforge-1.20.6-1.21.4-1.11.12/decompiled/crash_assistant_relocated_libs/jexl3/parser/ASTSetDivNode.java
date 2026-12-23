package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetDivNode extends JexlNode {
   public ASTSetDivNode(int id) {
      super(id);
   }

   public ASTSetDivNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
