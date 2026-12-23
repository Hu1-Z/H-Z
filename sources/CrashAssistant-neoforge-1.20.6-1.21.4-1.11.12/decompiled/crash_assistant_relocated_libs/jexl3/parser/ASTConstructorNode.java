package crash_assistant_relocated_libs.jexl3.parser;

public class ASTConstructorNode extends JexlNode {
   public ASTConstructorNode(int id) {
      super(id);
   }

   public ASTConstructorNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
