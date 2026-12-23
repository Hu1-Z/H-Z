package crash_assistant_relocated_libs.jexl3.parser;

public class ASTBitwiseAndNode extends JexlNode {
   public ASTBitwiseAndNode(int id) {
      super(id);
   }

   public ASTBitwiseAndNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
