package crash_assistant_relocated_libs.jexl3.parser;

public class ASTFunctionNode extends JexlNode {
   public ASTFunctionNode(int id) {
      super(id);
   }

   public ASTFunctionNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
