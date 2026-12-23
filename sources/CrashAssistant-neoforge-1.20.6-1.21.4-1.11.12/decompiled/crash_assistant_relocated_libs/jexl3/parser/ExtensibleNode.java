package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.internal.Debugger;

public class ExtensibleNode extends JexlNode {
   protected boolean constant;
   private boolean extended;

   public ExtensibleNode(int id) {
      super(id);
   }

   @Override
   protected boolean isConstant(boolean literal) {
      return this.constant;
   }

   public boolean isExtended() {
      return this.extended;
   }

   @Override
   public void jjtClose() {
      this.constant = super.isConstant(true);
   }

   public void setExtended(boolean e) {
      this.extended = e;
   }

   @Override
   public String toString() {
      Debugger dbg = new Debugger();
      return dbg.data(this);
   }
}
