package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;

public class LuaMaskElement implements MaskElement {
   private final String script;

   public LuaMaskElement(String script) {
      this.script = script;
   }

   @Override
   public boolean test(MaskContext context) {
      return context.runScript(this);
   }

   public String getScript() {
      return this.script;
   }
}
