package org.mozilla.javascript;

public final class NativeStringIterator extends ES6Iterator {
   private static final long serialVersionUID = 1L;
   private static final String ITERATOR_TAG = "StringIterator";
   private String string;
   private int index;

   static void init(ScriptableObject scope, boolean sealed) {
      ES6Iterator.init(scope, sealed, new NativeStringIterator(), "StringIterator");
   }

   private NativeStringIterator() {
   }

   NativeStringIterator(Scriptable scope, Object stringLike) {
      super(scope, "StringIterator");
      this.index = 0;
      this.string = ScriptRuntime.toString(stringLike);
   }

   @Override
   public String getClassName() {
      return "String Iterator";
   }

   @Override
   protected boolean isDone(Context cx, Scriptable scope) {
      return this.index >= this.string.length();
   }

   @Override
   protected Object nextValue(Context cx, Scriptable scope) {
      int newIndex = this.string.offsetByCodePoints(this.index, 1);
      Object value = this.string.substring(this.index, newIndex);
      this.index = newIndex;
      return value;
   }

   @Override
   protected String getTag() {
      return "StringIterator";
   }
}
