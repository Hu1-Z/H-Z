package org.mozilla.javascript;

public abstract class ES6Iterator extends IdScriptableObject {
   private static final long serialVersionUID = 2438373029140003950L;
   protected boolean exhausted = false;
   private String tag;
   private static final int Id_next = 1;
   private static final int SymbolId_iterator = 2;
   private static final int SymbolId_toStringTag = 3;
   private static final int MAX_PROTOTYPE_ID = 3;
   public static final String NEXT_METHOD = "next";
   public static final String DONE_PROPERTY = "done";
   public static final String RETURN_PROPERTY = "return";
   public static final String VALUE_PROPERTY = "value";
   public static final String RETURN_METHOD = "return";

   protected static void init(ScriptableObject scope, boolean sealed, IdScriptableObject prototype, String tag) {
      if (scope != null) {
         prototype.setParentScope(scope);
         prototype.setPrototype(getObjectPrototype(scope));
      }

      prototype.activatePrototypeMap(3);
      if (sealed) {
         prototype.sealObject();
      }

      if (scope != null) {
         scope.associateValue(tag, prototype);
      }
   }

   protected ES6Iterator() {
   }

   protected ES6Iterator(Scriptable scope, String tag) {
      this.tag = tag;
      Scriptable top = ScriptableObject.getTopLevelScope(scope);
      this.setParentScope(top);
      IdScriptableObject prototype = (IdScriptableObject)ScriptableObject.getTopScopeValue(top, tag);
      this.setPrototype(prototype);
   }

   @Override
   protected void initPrototypeId(int id) {
      switch (id) {
         case 1:
            this.initPrototypeMethod(this.getTag(), id, "next", 0);
            return;
         case 2:
            this.initPrototypeMethod(this.getTag(), id, SymbolKey.ITERATOR, "[Symbol.iterator]", 3);
            return;
         case 3:
            this.initPrototypeValue(3, SymbolKey.TO_STRING_TAG, this.getClassName(), 3);
            return;
         default:
            throw new IllegalArgumentException(String.valueOf(id));
      }
   }

   @Override
   public Object execIdCall(IdFunctionObject f, Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      if (!f.hasTag(this.getTag())) {
         return super.execIdCall(f, cx, scope, thisObj, args);
      }

      int id = f.methodId();
      if (!(thisObj instanceof ES6Iterator)) {
         throw incompatibleCallError(f);
      }

      ES6Iterator iterator = (ES6Iterator)thisObj;
      switch (id) {
         case 1:
            return iterator.next(cx, scope);
         case 2:
            return iterator;
         default:
            throw new IllegalArgumentException(String.valueOf(id));
      }
   }

   @Override
   protected int findPrototypeId(Symbol k) {
      if (SymbolKey.ITERATOR.equals(k)) {
         return 2;
      } else {
         return SymbolKey.TO_STRING_TAG.equals(k) ? 3 : 0;
      }
   }

   @Override
   protected int findPrototypeId(String s) {
      return "next".equals(s) ? 1 : 0;
   }

   protected abstract boolean isDone(Context var1, Scriptable var2);

   protected abstract Object nextValue(Context var1, Scriptable var2);

   protected Object next(Context cx, Scriptable scope) {
      Object value = Undefined.instance;
      boolean done = this.isDone(cx, scope) || this.exhausted;
      if (!done) {
         value = this.nextValue(cx, scope);
      } else {
         this.exhausted = true;
      }

      return makeIteratorResult(cx, scope, done, value);
   }

   protected String getTag() {
      return this.tag;
   }

   static Scriptable makeIteratorResult(Context cx, Scriptable scope, Boolean done) {
      return makeIteratorResult(cx, scope, done, Undefined.instance);
   }

   static Scriptable makeIteratorResult(Context cx, Scriptable scope, Boolean done, Object value) {
      Scriptable iteratorResult = cx.newObject(scope);
      ScriptableObject.putProperty(iteratorResult, "value", value);
      ScriptableObject.putProperty(iteratorResult, "done", done);
      return iteratorResult;
   }
}
