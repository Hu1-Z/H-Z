package org.luaj.vm2;

public abstract class LuaFunction extends LuaValue {
   public static LuaValue s_metatable;

   @Override
   public int type() {
      return 6;
   }

   @Override
   public String typename() {
      return "function";
   }

   @Override
   public boolean isfunction() {
      return true;
   }

   @Override
   public LuaFunction checkfunction() {
      return this;
   }

   @Override
   public LuaFunction optfunction(LuaFunction defval) {
      return this;
   }

   @Override
   public LuaValue getmetatable() {
      return s_metatable;
   }

   @Override
   public String tojstring() {
      return "function: " + this.classnamestub();
   }

   @Override
   public LuaString strvalue() {
      return valueOf(this.tojstring());
   }

   public String classnamestub() {
      String s = this.getClass().getName();
      int offset = Math.max(s.lastIndexOf(46), s.lastIndexOf(36)) + 1;
      if (s.charAt(offset) == '_') {
         offset++;
      }

      return s.substring(offset);
   }

   public String name() {
      return this.classnamestub();
   }
}
