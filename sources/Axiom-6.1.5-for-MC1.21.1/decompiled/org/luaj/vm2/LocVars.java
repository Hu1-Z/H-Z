package org.luaj.vm2;

public class LocVars {
   public LuaString varname;
   public int startpc;
   public int endpc;

   public LocVars(LuaString varname, int startpc, int endpc) {
      this.varname = varname;
      this.startpc = startpc;
      this.endpc = endpc;
   }

   public String tojstring() {
      return this.varname + " " + this.startpc + "-" + this.endpc;
   }
}
