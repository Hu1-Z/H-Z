package org.luaj.vm2.lib.jse;

import org.luaj.vm2.lib.StringLib;

public class JseStringLib extends StringLib {
   @Override
   protected String format(String src, double x) {
      String out;
      try {
         out = String.format(src, x);
      } catch (Throwable e) {
         out = super.format(src, x);
      }

      return out;
   }
}
