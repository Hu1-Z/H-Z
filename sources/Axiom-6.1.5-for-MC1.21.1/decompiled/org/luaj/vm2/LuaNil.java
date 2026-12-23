package org.luaj.vm2;

public class LuaNil extends LuaValue {
   static final LuaNil _NIL = new LuaNil();
   public static LuaValue s_metatable;

   LuaNil() {
   }

   @Override
   public int type() {
      return 0;
   }

   @Override
   public String toString() {
      return "nil";
   }

   @Override
   public String typename() {
      return "nil";
   }

   @Override
   public String tojstring() {
      return "nil";
   }

   @Override
   public LuaValue not() {
      return LuaValue.TRUE;
   }

   @Override
   public boolean toboolean() {
      return false;
   }

   @Override
   public boolean isnil() {
      return true;
   }

   @Override
   public LuaValue getmetatable() {
      return s_metatable;
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof LuaNil;
   }

   @Override
   public LuaValue checknotnil() {
      return this.argerror("value");
   }

   @Override
   public boolean isvalidkey() {
      return false;
   }

   @Override
   public boolean optboolean(boolean defval) {
      return defval;
   }

   @Override
   public LuaClosure optclosure(LuaClosure defval) {
      return defval;
   }

   @Override
   public double optdouble(double defval) {
      return defval;
   }

   @Override
   public LuaFunction optfunction(LuaFunction defval) {
      return defval;
   }

   @Override
   public int optint(int defval) {
      return defval;
   }

   @Override
   public LuaInteger optinteger(LuaInteger defval) {
      return defval;
   }

   @Override
   public long optlong(long defval) {
      return defval;
   }

   @Override
   public LuaNumber optnumber(LuaNumber defval) {
      return defval;
   }

   @Override
   public LuaTable opttable(LuaTable defval) {
      return defval;
   }

   @Override
   public LuaThread optthread(LuaThread defval) {
      return defval;
   }

   @Override
   public String optjstring(String defval) {
      return defval;
   }

   @Override
   public LuaString optstring(LuaString defval) {
      return defval;
   }

   @Override
   public Object optuserdata(Object defval) {
      return defval;
   }

   @Override
   public Object optuserdata(Class c, Object defval) {
      return defval;
   }

   @Override
   public LuaValue optvalue(LuaValue defval) {
      return defval;
   }
}
