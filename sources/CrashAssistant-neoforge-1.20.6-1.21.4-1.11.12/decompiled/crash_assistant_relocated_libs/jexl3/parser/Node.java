package crash_assistant_relocated_libs.jexl3.parser;

import java.io.Serializable;

public interface Node extends Serializable {
   void jjtOpen();

   void jjtClose();

   void jjtSetParent(Node var1);

   Node jjtGetParent();

   void jjtAddChild(Node var1, int var2);

   Node jjtGetChild(int var1);

   int jjtGetNumChildren();

   int getId();

   Object jjtAccept(ParserVisitor var1, Object var2);
}
