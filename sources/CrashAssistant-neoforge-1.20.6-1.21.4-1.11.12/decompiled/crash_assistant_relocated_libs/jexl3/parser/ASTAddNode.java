package crash_assistant_relocated_libs.jexl3.parser;

public class ASTAddNode extends JexlNode {
   public ASTAddNode(int id) {
      super(id);
   }

   public ASTAddNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
