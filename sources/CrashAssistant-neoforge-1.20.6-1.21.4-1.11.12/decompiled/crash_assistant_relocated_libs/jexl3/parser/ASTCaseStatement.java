package crash_assistant_relocated_libs.jexl3.parser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ASTCaseStatement extends JexlNode {
   protected List<Object> values = Collections.emptyList();

   public ASTCaseStatement(int id) {
      super(id);
   }

   @Override
   public Object jjtAccept(ParserVisitor visitor, Object data) {
      return visitor.visit(this, data);
   }

   void setValues(List<Object> values) {
      if (values == null) {
         this.values = Collections.emptyList();
      } else if (values.size() == 1) {
         this.values = Collections.singletonList(values.get(0));
      } else {
         this.values = new ArrayList<>(values);
      }
   }

   public List<Object> getValues() {
      return Collections.unmodifiableList(this.values);
   }
}
