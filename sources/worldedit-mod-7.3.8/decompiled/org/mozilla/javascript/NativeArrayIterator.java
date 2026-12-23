package org.mozilla.javascript;

public final class NativeArrayIterator extends ES6Iterator {
   private static final long serialVersionUID = 1L;
   private static final String ITERATOR_TAG = "ArrayIterator";
   private NativeArrayIterator.ARRAY_ITERATOR_TYPE type;
   private Scriptable arrayLike;
   private int index;

   static void init(ScriptableObject scope, boolean sealed) {
      ES6Iterator.init(scope, sealed, new NativeArrayIterator(), "ArrayIterator");
   }

   private NativeArrayIterator() {
   }

   public NativeArrayIterator(Scriptable scope, Scriptable arrayLike, NativeArrayIterator.ARRAY_ITERATOR_TYPE type) {
      super(scope, "ArrayIterator");
      this.index = 0;
      this.arrayLike = arrayLike;
      this.type = type;
   }

   @Override
   public String getClassName() {
      return "Array Iterator";
   }

   @Override
   protected boolean isDone(Context cx, Scriptable scope) {
      return this.index >= NativeArray.getLengthProperty(cx, this.arrayLike, false);
   }

   @Override
   protected Object nextValue(Context cx, Scriptable scope) {
      if (this.type == NativeArrayIterator.ARRAY_ITERATOR_TYPE.KEYS) {
         return this.index++;
      }

      Object value = this.arrayLike.get(this.index, this.arrayLike);
      if (value == Scriptable.NOT_FOUND) {
         value = Undefined.instance;
      }

      if (this.type == NativeArrayIterator.ARRAY_ITERATOR_TYPE.ENTRIES) {
         value = cx.newArray(scope, new Object[]{this.index, value});
      }

      this.index++;
      return value;
   }

   @Override
   protected String getTag() {
      return "ArrayIterator";
   }

   public enum ARRAY_ITERATOR_TYPE {
      ENTRIES,
      KEYS,
      VALUES;
   }
}
