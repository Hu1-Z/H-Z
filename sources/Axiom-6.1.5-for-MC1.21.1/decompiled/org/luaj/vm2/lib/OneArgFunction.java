package org.luaj.vm2.lib;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public abstract class OneArgFunction extends LibFunction {
   @Override
   public abstract LuaValue call(LuaValue var1);

   @Override
   public final LuaValue call() {
      return this.call(NIL);
   }

   @Override
   public final LuaValue call(LuaValue arg1, LuaValue arg2) {
      return this.call(arg1);
   }

   @Override
   public LuaValue call(LuaValue arg1, LuaValue arg2, LuaValue arg3) {
      return this.call(arg1);
   }

   @Override
   public Varargs invoke(Varargs varargs) {
      return this.call(varargs.arg1());
   }
}
