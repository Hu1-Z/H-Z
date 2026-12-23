package org.mozilla.javascript;

import java.util.List;

public class NativeJavaList extends NativeJavaObject {
   private List<Object> list;

   public NativeJavaList(Scriptable scope, Object list) {
      super(scope, list, list.getClass());
      assert list instanceof List;
      this.list = (List<Object>)list;
   }

   @Override
   public String getClassName() {
      return "JavaList";
   }

   @Override
   public boolean has(String name, Scriptable start) {
      return name.equals("length") ? true : super.has(name, start);
   }

   @Override
   public boolean has(int index, Scriptable start) {
      return this.isWithValidIndex(index) ? true : super.has(index, start);
   }

   @Override
   public boolean has(Symbol key, Scriptable start) {
      return SymbolKey.IS_CONCAT_SPREADABLE.equals(key) ? true : super.has(key, start);
   }

   @Override
   public Object get(String name, Scriptable start) {
      return "length".equals(name) ? this.list.size() : super.get(name, start);
   }

   @Override
   public Object get(int index, Scriptable start) {
      if (this.isWithValidIndex(index)) {
         Context cx = Context.getContext();
         Object obj = this.list.get(index);
         return cx.getWrapFactory().wrap(cx, this, obj, obj.getClass());
      } else {
         return Undefined.instance;
      }
   }

   @Override
   public Object get(Symbol key, Scriptable start) {
      return SymbolKey.IS_CONCAT_SPREADABLE.equals(key) ? Boolean.TRUE : super.get(key, start);
   }

   @Override
   public void put(int index, Scriptable start, Object value) {
      if (this.isWithValidIndex(index)) {
         this.list.set(index, Context.jsToJava(value, Object.class));
      } else {
         super.put(index, start, value);
      }
   }

   @Override
   public Object[] getIds() {
      List<?> list = (List<?>)this.javaObject;
      Object[] result = new Object[list.size()];
      int i = list.size();

      while (--i >= 0) {
         result[i] = i;
      }

      return result;
   }

   private boolean isWithValidIndex(int index) {
      return index >= 0 && index < this.list.size();
   }
}
