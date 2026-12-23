package org.luaj.vm2;

public abstract class LuaNumber extends LuaValue {
   public static LuaValue s_metatable;

   @Override
   public int type() {
      return 3;
   }

   @Override
   public String typename() {
      return "number";
   }

   @Override
   public LuaNumber checknumber() {
      return this;
   }

   @Override
   public LuaNumber checknumber(String errmsg) {
      return this;
   }

   @Override
   public LuaNumber optnumber(LuaNumber defval) {
      return this;
   }

   @Override
   public LuaValue tonumber() {
      return this;
   }

   @Override
   public boolean isnumber() {
      return true;
   }

   @Override
   public boolean isstring() {
      return true;
   }

   @Override
   public LuaValue getmetatable() {
      return s_metatable;
   }

   @Override
   public LuaValue concat(LuaValue rhs) {
      return rhs.concatTo(this);
   }

   @Override
   public Buffer concat(Buffer rhs) {
      return rhs.concatTo(this);
   }

   @Override
   public LuaValue concatTo(LuaNumber lhs) {
      return this.strvalue().concatTo(lhs.strvalue());
   }

   @Override
   public LuaValue concatTo(LuaString lhs) {
      return this.strvalue().concatTo(lhs);
   }
}
