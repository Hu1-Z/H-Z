package org.luaj.vm2;

public class Upvaldesc {
   public LuaString name;
   public final boolean instack;
   public final short idx;

   public Upvaldesc(LuaString name, boolean instack, int idx) {
      this.name = name;
      this.instack = instack;
      this.idx = (short)idx;
   }

   @Override
   public String toString() {
      return this.idx + (this.instack ? " instack " : " closed ") + this.name;
   }
}
