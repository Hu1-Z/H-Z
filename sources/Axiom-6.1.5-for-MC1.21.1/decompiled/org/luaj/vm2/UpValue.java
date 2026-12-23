package org.luaj.vm2;

public final class UpValue {
   LuaValue[] array;
   int index;

   public UpValue(LuaValue[] stack, int index) {
      this.array = stack;
      this.index = index;
   }

   @Override
   public String toString() {
      return this.index + "/" + this.array.length + " " + this.array[this.index];
   }

   public String tojstring() {
      return this.array[this.index].tojstring();
   }

   public LuaValue getValue() {
      return this.array[this.index];
   }

   public void setValue(LuaValue value) {
      this.array[this.index] = value;
   }

   public void close() {
      LuaValue[] old = this.array;
      this.array = new LuaValue[]{old[this.index]};
      old[this.index] = null;
      this.index = 0;
   }
}
