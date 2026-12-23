package org.mozilla.javascript;

final class Arguments extends IdScriptableObject {
   private static final long serialVersionUID = 4275508002492040609L;
   private static final String FTAG = "Arguments";
   private static final int Id_callee = 1;
   private static final int Id_length = 2;
   private static final int Id_caller = 3;
   private static final int MAX_INSTANCE_ID = 3;
   private static BaseFunction iteratorMethod = new BaseFunction() {
      private static final long serialVersionUID = 4239122318596177391L;

      @Override
      public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
         return new NativeArrayIterator(scope, thisObj, NativeArrayIterator.ARRAY_ITERATOR_TYPE.VALUES);
      }
   };
   private Object callerObj;
   private Object calleeObj;
   private Object lengthObj;
   private int callerAttr = 2;
   private int calleeAttr = 2;
   private int lengthAttr = 2;
   private NativeCall activation;
   private Object[] args;

   public Arguments(NativeCall activation) {
      this.activation = activation;
      Scriptable parent = activation.getParentScope();
      this.setParentScope(parent);
      this.setPrototype(ScriptableObject.getObjectPrototype(parent));
      this.args = activation.originalArgs;
      this.lengthObj = this.args.length;
      NativeFunction f = activation.function;
      this.calleeObj = f;
      int version = f.getLanguageVersion();
      if (version <= 130 && version != 0) {
         this.callerObj = null;
      } else {
         this.callerObj = NOT_FOUND;
      }

      this.defineProperty(SymbolKey.ITERATOR, iteratorMethod, 2);
   }

   @Override
   public String getClassName() {
      return "Arguments";
   }

   private Object arg(int index) {
      return index >= 0 && this.args.length > index ? this.args[index] : NOT_FOUND;
   }

   private void putIntoActivation(int index, Object value) {
      String argName = this.activation.function.getParamOrVarName(index);
      this.activation.put(argName, this.activation, value);
   }

   private Object getFromActivation(int index) {
      String argName = this.activation.function.getParamOrVarName(index);
      return this.activation.get(argName, this.activation);
   }

   private void replaceArg(int index, Object value) {
      if (this.sharedWithActivation(index)) {
         this.putIntoActivation(index, value);
      }

      synchronized (this) {
         if (this.args == this.activation.originalArgs) {
            this.args = (Object[])this.args.clone();
         }

         this.args[index] = value;
      }
   }

   private void removeArg(int index) {
      synchronized (this) {
         if (this.args[index] != NOT_FOUND) {
            if (this.args == this.activation.originalArgs) {
               this.args = (Object[])this.args.clone();
            }

            this.args[index] = NOT_FOUND;
         }
      }
   }

   @Override
   public boolean has(int index, Scriptable start) {
      return this.arg(index) != NOT_FOUND ? true : super.has(index, start);
   }

   @Override
   public Object get(int index, Scriptable start) {
      Object value = this.arg(index);
      if (value == NOT_FOUND) {
         return super.get(index, start);
      } else {
         return this.sharedWithActivation(index) ? this.getFromActivation(index) : value;
      }
   }

   private boolean sharedWithActivation(int index) {
      Context cx = Context.getContext();
      if (cx.isStrictMode()) {
         return false;
      }

      NativeFunction f = this.activation.function;
      int definedCount = f.getParamCount();
      if (index >= definedCount) {
         return false;
      }

      if (index < definedCount - 1) {
         String argName = f.getParamOrVarName(index);

         for (int i = index + 1; i < definedCount; i++) {
            if (argName.equals(f.getParamOrVarName(i))) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public void put(int index, Scriptable start, Object value) {
      if (this.arg(index) == NOT_FOUND) {
         super.put(index, start, value);
      } else {
         this.replaceArg(index, value);
      }
   }

   @Override
   public void put(String name, Scriptable start, Object value) {
      super.put(name, start, value);
   }

   @Override
   public void delete(int index) {
      if (0 <= index && index < this.args.length) {
         this.removeArg(index);
      }

      super.delete(index);
   }

   @Override
   protected int getMaxInstanceId() {
      return 3;
   }

   @Override
   protected int findInstanceIdInfo(String s) {
      int id = 0;
      String X = null;
      int s_length = s.length();
      if (s_length == 6) {
         int c = s.charAt(5);
         if (c == 101) {
            X = "callee";
            id = 1;
         } else if (c == 104) {
            X = "length";
            id = 2;
         } else if (c == 114) {
            X = "caller";
            id = 3;
         }
      }

      if (X != null && X != s && !X.equals(s)) {
         id = 0;
      }

      Context cx = Context.getContext();
      if (!cx.isStrictMode() || id != 1 && id != 3) {
         if (id == 0) {
            return super.findInstanceIdInfo(s);
         }

         int attr;
         switch (id) {
            case 1:
               attr = this.calleeAttr;
               break;
            case 2:
               attr = this.lengthAttr;
               break;
            case 3:
               attr = this.callerAttr;
               break;
            default:
               throw new IllegalStateException();
         }

         return instanceIdInfo(attr, id);
      } else {
         return super.findInstanceIdInfo(s);
      }
   }

   @Override
   protected String getInstanceIdName(int id) {
      switch (id) {
         case 1:
            return "callee";
         case 2:
            return "length";
         case 3:
            return "caller";
         default:
            return null;
      }
   }

   @Override
   protected Object getInstanceIdValue(int id) {
      switch (id) {
         case 1:
            return this.calleeObj;
         case 2:
            return this.lengthObj;
         case 3:
            Object value = this.callerObj;
            if (value == UniqueTag.NULL_VALUE) {
               value = null;
            } else if (value == null) {
               NativeCall caller = this.activation.parentActivationCall;
               if (caller != null) {
                  value = caller.get("arguments", caller);
               }
            }

            return value;
         default:
            return super.getInstanceIdValue(id);
      }
   }

   @Override
   protected void setInstanceIdValue(int id, Object value) {
      switch (id) {
         case 1:
            this.calleeObj = value;
            return;
         case 2:
            this.lengthObj = value;
            return;
         case 3:
            this.callerObj = value != null ? value : UniqueTag.NULL_VALUE;
            return;
         default:
            super.setInstanceIdValue(id, value);
      }
   }

   @Override
   protected void setInstanceIdAttributes(int id, int attr) {
      switch (id) {
         case 1:
            this.calleeAttr = attr;
            return;
         case 2:
            this.lengthAttr = attr;
            return;
         case 3:
            this.callerAttr = attr;
            return;
         default:
            super.setInstanceIdAttributes(id, attr);
      }
   }

   @Override
   Object[] getIds(boolean getNonEnumerable, boolean getSymbols) {
      Object[] ids = super.getIds(getNonEnumerable, getSymbols);
      if (this.args.length != 0) {
         boolean[] present = new boolean[this.args.length];
         int extraCount = this.args.length;

         for (int i = 0; i != ids.length; i++) {
            Object id = ids[i];
            if (id instanceof Integer) {
               int index = (Integer)id;
               if (0 <= index && index < this.args.length && !present[index]) {
                  present[index] = true;
                  extraCount--;
               }
            }
         }

         if (!getNonEnumerable) {
            for (int i = 0; i < present.length; i++) {
               if (!present[i] && super.has(i, this)) {
                  present[i] = true;
                  extraCount--;
               }
            }
         }

         if (extraCount != 0) {
            Object[] tmp = new Object[extraCount + ids.length];
            System.arraycopy(ids, 0, tmp, extraCount, ids.length);
            ids = tmp;
            int offset = 0;

            for (int i = 0; i != this.args.length; i++) {
               if (!present[i]) {
                  ids[offset] = i;
                  offset++;
               }
            }

            if (offset != extraCount) {
               Kit.codeBug();
            }
         }
      }

      return ids;
   }

   @Override
   protected ScriptableObject getOwnPropertyDescriptor(Context cx, Object id) {
      if (!ScriptRuntime.isSymbol(id) && !(id instanceof Scriptable)) {
         double d = ScriptRuntime.toNumber(id);
         int index = (int)d;
         if (d != index) {
            return super.getOwnPropertyDescriptor(cx, id);
         }

         Object value = this.arg(index);
         if (value == NOT_FOUND) {
            return super.getOwnPropertyDescriptor(cx, id);
         }

         if (this.sharedWithActivation(index)) {
            value = this.getFromActivation(index);
         }

         if (super.has(index, this)) {
            ScriptableObject desc = super.getOwnPropertyDescriptor(cx, id);
            desc.put("value", desc, value);
            return desc;
         }

         Scriptable scope = this.getParentScope();
         if (scope == null) {
            scope = this;
         }

         return buildDataDescriptor(scope, value, 0);
      } else {
         return super.getOwnPropertyDescriptor(cx, id);
      }
   }

   @Override
   protected void defineOwnProperty(Context cx, Object id, ScriptableObject desc, boolean checkValid) {
      super.defineOwnProperty(cx, id, desc, checkValid);
      if (!ScriptRuntime.isSymbol(id)) {
         double d = ScriptRuntime.toNumber(id);
         int index = (int)d;
         if (d == index) {
            Object value = this.arg(index);
            if (value != NOT_FOUND) {
               if (this.isAccessorDescriptor(desc)) {
                  this.removeArg(index);
               } else {
                  Object newValue = getProperty(desc, "value");
                  if (newValue != NOT_FOUND) {
                     this.replaceArg(index, newValue);
                     if (isFalse(getProperty(desc, "writable"))) {
                        this.removeArg(index);
                     }
                  }
               }
            }
         }
      }
   }

   void defineAttributesForStrictMode() {
      Context cx = Context.getContext();
      if (cx.isStrictMode()) {
         this.setGetterOrSetter("caller", 0, new Arguments.ThrowTypeError("caller"), true);
         this.setGetterOrSetter("caller", 0, new Arguments.ThrowTypeError("caller"), false);
         this.setGetterOrSetter("callee", 0, new Arguments.ThrowTypeError("callee"), true);
         this.setGetterOrSetter("callee", 0, new Arguments.ThrowTypeError("callee"), false);
         this.setAttributes("caller", 6);
         this.setAttributes("callee", 6);
         this.callerObj = null;
         this.calleeObj = null;
      }
   }

   private static class ThrowTypeError extends BaseFunction {
      private static final long serialVersionUID = -744615873947395749L;
      private String propertyName;

      ThrowTypeError(String propertyName) {
         this.propertyName = propertyName;
      }

      @Override
      public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
         throw ScriptRuntime.typeError1("msg.arguments.not.access.strict", this.propertyName);
      }
   }
}
