package org.luaj.vm2.lib;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public abstract class ZeroArgFunction extends LibFunction {
   @Override
   public abstract LuaValue call();

   @Override
   public LuaValue call(LuaValue arg) {
      return this.call();
   }

   @Override
   public LuaValue call(LuaValue arg1, LuaValue arg2) {
      return this.call();
   }

   @Override
   public LuaValue call(LuaValue arg1, LuaValue arg2, LuaValue arg3) {
      return this.call();
   }

   @Override
   public Varargs invoke(Varargs varargs) {
      return this.call();
   }
}
