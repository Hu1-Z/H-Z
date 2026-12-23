package crash_assistant_relocated_libs.jexl3.parser;

public class ASTEQSNode extends JexlNode {
   public ASTEQSNode(int id) {
      super(id);
   }

   public ASTEQSNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
