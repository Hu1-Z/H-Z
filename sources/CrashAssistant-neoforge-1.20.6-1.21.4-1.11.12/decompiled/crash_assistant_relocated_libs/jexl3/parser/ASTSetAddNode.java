package crash_assistant_relocated_libs.jexl3.parser;

public class ASTSetAddNode extends JexlNode {
   public ASTSetAddNode(int id) {
      super(id);
   }

   public ASTSetAddNode(Parser p, int id) {
      super(p, id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }
}
