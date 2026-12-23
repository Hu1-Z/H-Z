package org.mozilla.javascript;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import org.mozilla.javascript.regexp.NativeRegExp;

public class NativeArray extends IdScriptableObject implements List {
   private static final long serialVersionUID = 7331366857676127338L;
   private static final Object ARRAY_TAG = "Array";
   private static final Long NEGATIVE_ONE = -1L;
   private static final int Id_length = 1;
   private static final int MAX_INSTANCE_ID = 1;
   private static final Comparator<Object> STRING_COMPARATOR = new NativeArray.StringLikeComparator();
   private static final Comparator<Object> DEFAULT_COMPARATOR = new NativeArray.ElementComparator();
   private static final int Id_constructor = 1;
   private static final int Id_toString = 2;
   private static final int Id_toLocaleString = 3;
   private static final int Id_toSource = 4;
   private static final int Id_join = 5;
   private static final int Id_reverse = 6;
   private static final int Id_sort = 7;
   private static final int Id_push = 8;
   private static final int Id_pop = 9;
   private static final int Id_shift = 10;
   private static final int Id_unshift = 11;
   private static final int Id_splice = 12;
   private static final int Id_concat = 13;
   private static final int Id_slice = 14;
   private static final int Id_indexOf = 15;
   private static final int Id_lastIndexOf = 16;
   private static final int Id_every = 17;
   private static final int Id_filter = 18;
   private static final int Id_forEach = 19;
   private static final int Id_map = 20;
   private static final int Id_some = 21;
   private static final int Id_find = 22;
   private static final int Id_findIndex = 23;
   private static final int Id_reduce = 24;
   private static final int Id_reduceRight = 25;
   private static final int Id_fill = 26;
   private static final int Id_keys = 27;
   private static final int Id_values = 28;
   private static final int Id_entries = 29;
   private static final int Id_includes = 30;
   private static final int Id_copyWithin = 31;
   private static final int SymbolId_iterator = 32;
   private static final int MAX_PROTOTYPE_ID = 32;
   private static final int ConstructorId_join = -5;
   private static final int ConstructorId_reverse = -6;
   private static final int ConstructorId_sort = -7;
   private static final int ConstructorId_push = -8;
   private static final int ConstructorId_pop = -9;
   private static final int ConstructorId_shift = -10;
   private static final int ConstructorId_unshift = -11;
   private static final int ConstructorId_splice = -12;
   private static final int ConstructorId_concat = -13;
   private static final int ConstructorId_slice = -14;
   private static final int ConstructorId_indexOf = -15;
   private static final int ConstructorId_lastIndexOf = -16;
   private static final int ConstructorId_every = -17;
   private static final int ConstructorId_filter = -18;
   private static final int ConstructorId_forEach = -19;
   private static final int ConstructorId_map = -20;
   private static final int ConstructorId_some = -21;
   private static final int ConstructorId_find = -22;
   private static final int ConstructorId_findIndex = -23;
   private static final int ConstructorId_reduce = -24;
   private static final int ConstructorId_reduceRight = -25;
   private static final int ConstructorId_isArray = -26;
   private static final int ConstructorId_of = -27;
   private static final int ConstructorId_from = -28;
   private long length;
   private int lengthAttr = 6;
   private Object[] dense;
   private boolean denseOnly;
   private static int maximumInitialCapacity = 10000;
   private static final int DEFAULT_INITIAL_CAPACITY = 10;
   private static final double GROW_FACTOR = 1.5;
   private static final int MAX_PRE_GROW_SIZE = 1431655764;

   static void init(Scriptable scope, boolean sealed) {
      NativeArray obj = new NativeArray(0L);
      obj.exportAsJSClass(32, scope, sealed);
   }

   static int getMaximumInitialCapacity() {
      return maximumInitialCapacity;
   }

   static void setMaximumInitialCapacity(int maximumInitialCapacity) {
      NativeArray.maximumInitialCapacity = maximumInitialCapacity;
   }

   public NativeArray(long lengthArg) {
      this.denseOnly = lengthArg <= maximumInitialCapacity;
      if (this.denseOnly) {
         int intLength = (int)lengthArg;
         if (intLength < 10) {
            intLength = 10;
         }

         this.dense = new Object[intLength];
         Arrays.fill(this.dense, Scriptable.NOT_FOUND);
      }

      this.length = lengthArg;
   }

   public NativeArray(Object[] array) {
      this.denseOnly = true;
      this.dense = array;
      this.length = array.length;
   }

   @Override
   public String getClassName() {
      return "Array";
   }

   @Override
   protected int getMaxInstanceId() {
      return 1;
   }

   @Override
   protected void setInstanceIdAttributes(int id, int attr) {
      if (id == 1) {
         this.lengthAttr = attr;
      }
   }

   @Override
   protected int findInstanceIdInfo(String s) {
      return s.equals("length") ? instanceIdInfo(this.lengthAttr, 1) : super.findInstanceIdInfo(s);
   }

   @Override
   protected String getInstanceIdName(int id) {
      return id == 1 ? "length" : super.getInstanceIdName(id);
   }

   @Override
   protected Object getInstanceIdValue(int id) {
      return id == 1 ? ScriptRuntime.wrapNumber(this.length) : super.getInstanceIdValue(id);
   }

   @Override
   protected void setInstanceIdValue(int id, Object value) {
      if (id == 1) {
         this.setLength(value);
      } else {
         super.setInstanceIdValue(id, value);
      }
   }

   @Override
   protected void fillConstructorProperties(IdFunctionObject ctor) {
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -5, "join", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -6, "reverse", 0);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -7, "sort", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -8, "push", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -9, "pop", 0);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -10, "shift", 0);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -11, "unshift", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -12, "splice", 2);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -13, "concat", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -14, "slice", 2);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -15, "indexOf", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -16, "lastIndexOf", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -17, "every", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -18, "filter", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -19, "forEach", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -20, "map", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -21, "some", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -22, "find", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -23, "findIndex", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -24, "reduce", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -25, "reduceRight", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -26, "isArray", 1);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -27, "of", 0);
      this.addIdFunctionProperty(ctor, ARRAY_TAG, -28, "from", 1);
      super.fillConstructorProperties(ctor);
   }

   @Override
   protected void initPrototypeId(int id) {
      if (id == 32) {
         this.initPrototypeMethod(ARRAY_TAG, id, SymbolKey.ITERATOR, "[Symbol.iterator]", 0);
      } else {
         String fnName = null;
         String s;
         int arity;
         switch (id) {
            case 1:
               arity = 1;
               s = "constructor";
               break;
            case 2:
               arity = 0;
               s = "toString";
               break;
            case 3:
               arity = 0;
               s = "toLocaleString";
               break;
            case 4:
               arity = 0;
               s = "toSource";
               break;
            case 5:
               arity = 1;
               s = "join";
               break;
            case 6:
               arity = 0;
               s = "reverse";
               break;
            case 7:
               arity = 1;
               s = "sort";
               break;
            case 8:
               arity = 1;
               s = "push";
               break;
            case 9:
               arity = 0;
               s = "pop";
               break;
            case 10:
               arity = 0;
               s = "shift";
               break;
            case 11:
               arity = 1;
               s = "unshift";
               break;
            case 12:
               arity = 2;
               s = "splice";
               break;
            case 13:
               arity = 1;
               s = "concat";
               break;
            case 14:
               arity = 2;
               s = "slice";
               break;
            case 15:
               arity = 1;
               s = "indexOf";
               break;
            case 16:
               arity = 1;
               s = "lastIndexOf";
               break;
            case 17:
               arity = 1;
               s = "every";
               break;
            case 18:
               arity = 1;
               s = "filter";
               break;
            case 19:
               arity = 1;
               s = "forEach";
               break;
            case 20:
               arity = 1;
               s = "map";
               break;
            case 21:
               arity = 1;
               s = "some";
               break;
            case 22:
               arity = 1;
               s = "find";
               break;
            case 23:
               arity = 1;
               s = "findIndex";
               break;
            case 24:
               arity = 1;
               s = "reduce";
               break;
            case 25:
               arity = 1;
               s = "reduceRight";
               break;
            case 26:
               arity = 1;
               s = "fill";
               break;
            case 27:
               arity = 0;
               s = "keys";
               break;
            case 28:
               arity = 0;
               s = "values";
               break;
            case 29:
               arity = 0;
               s = "entries";
               break;
            case 30:
               arity = 1;
               s = "includes";
               break;
            case 31:
               arity = 2;
               s = "copyWithin";
               break;
            default:
               throw new IllegalArgumentException(String.valueOf(id));
         }

         this.initPrototypeMethod(ARRAY_TAG, id, s, fnName, arity);
      }
   }

   @Override
   public Object execIdCall(IdFunctionObject f, Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      if (!f.hasTag(ARRAY_TAG)) {
         return super.execIdCall(f, cx, scope, thisObj, args);
      }

      int id = f.methodId();

      while (true) {
         switch (id) {
            case -28:
               return js_from(cx, scope, thisObj, args);
            case -27:
               return js_of(cx, scope, thisObj, args);
            case -26:
               return args.length > 0 && js_isArray(args[0]);
            case -25:
            case -24:
            case -23:
            case -22:
            case -21:
            case -20:
            case -19:
            case -18:
            case -17:
            case -16:
            case -15:
            case -14:
            case -13:
            case -12:
            case -11:
            case -10:
            case -9:
            case -8:
            case -7:
            case -6:
            case -5:
               if (args.length > 0) {
                  thisObj = ScriptRuntime.toObject(cx, scope, args[0]);
                  Object[] newArgs = new Object[args.length - 1];

                  for (int i = 0; i < newArgs.length; i++) {
                     newArgs[i] = args[i + 1];
                  }

                  args = newArgs;
               }

               id = -id;
               break;
            case -4:
            case -3:
            case -2:
            case -1:
            case 0:
            default:
               throw new IllegalArgumentException("Array.prototype has no method: " + f.getFunctionName());
            case 1:
               boolean inNewExpr = thisObj == null;
               if (!inNewExpr) {
                  return f.construct(cx, scope, args);
               }

               return jsConstructor(cx, scope, args);
            case 2:
               return toStringHelper(cx, scope, thisObj, cx.hasFeature(4), false);
            case 3:
               return toStringHelper(cx, scope, thisObj, false, true);
            case 4:
               return toStringHelper(cx, scope, thisObj, true, false);
            case 5:
               return js_join(cx, scope, thisObj, args);
            case 6:
               return js_reverse(cx, scope, thisObj, args);
            case 7:
               return js_sort(cx, scope, thisObj, args);
            case 8:
               return js_push(cx, scope, thisObj, args);
            case 9:
               return js_pop(cx, scope, thisObj, args);
            case 10:
               return js_shift(cx, scope, thisObj, args);
            case 11:
               return js_unshift(cx, scope, thisObj, args);
            case 12:
               return js_splice(cx, scope, thisObj, args);
            case 13:
               return js_concat(cx, scope, thisObj, args);
            case 14:
               return js_slice(cx, scope, thisObj, args);
            case 15:
               return js_indexOf(cx, scope, thisObj, args);
            case 16:
               return js_lastIndexOf(cx, scope, thisObj, args);
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
               return iterativeMethod(cx, f, scope, thisObj, args);
            case 24:
            case 25:
               return reduceMethod(cx, id, scope, thisObj, args);
            case 26:
               return js_fill(cx, scope, thisObj, args);
            case 27:
               thisObj = ScriptRuntime.toObject(cx, scope, thisObj);
               return new NativeArrayIterator(scope, thisObj, NativeArrayIterator.ARRAY_ITERATOR_TYPE.KEYS);
            case 28:
            case 32:
               thisObj = ScriptRuntime.toObject(cx, scope, thisObj);
               return new NativeArrayIterator(scope, thisObj, NativeArrayIterator.ARRAY_ITERATOR_TYPE.VALUES);
            case 29:
               thisObj = ScriptRuntime.toObject(cx, scope, thisObj);
               return new NativeArrayIterator(scope, thisObj, NativeArrayIterator.ARRAY_ITERATOR_TYPE.ENTRIES);
            case 30:
               return js_includes(cx, scope, thisObj, args);
            case 31:
               return js_copyWithin(cx, scope, thisObj, args);
         }
      }
   }

   @Override
   public Object get(int index, Scriptable start) {
      if (!this.denseOnly && this.isGetterOrSetter(null, index, false)) {
         return super.get(index, start);
      } else {
         return this.dense != null && 0 <= index && index < this.dense.length ? this.dense[index] : super.get(index, start);
      }
   }

   @Override
   public boolean has(int index, Scriptable start) {
      if (!this.denseOnly && this.isGetterOrSetter(null, index, false)) {
         return super.has(index, start);
      } else {
         return this.dense != null && 0 <= index && index < this.dense.length ? this.dense[index] != NOT_FOUND : super.has(index, start);
      }
   }

   private static long toArrayIndex(Object id) {
      if (id instanceof String) {
         return toArrayIndex((String)id);
      } else {
         return id instanceof Number ? toArrayIndex(((Number)id).doubleValue()) : -1L;
      }
   }

   private static long toArrayIndex(String id) {
      long index = toArrayIndex(ScriptRuntime.toNumber(id));
      return Long.toString(index).equals(id) ? index : -1L;
   }

   private static long toArrayIndex(double d) {
      if (!Double.isNaN(d)) {
         long index = ScriptRuntime.toUint32(d);
         if (index == d && index != 4294967295L) {
            return index;
         }
      }

      return -1L;
   }

   private static int toDenseIndex(Object id) {
      long index = toArrayIndex(id);
      return 0L <= index && index < 2147483647L ? (int)index : -1;
   }

   @Override
   public void put(String id, Scriptable start, Object value) {
      super.put(id, start, value);
      if (start == this) {
         long index = toArrayIndex(id);
         if (index >= this.length) {
            this.length = index + 1L;
            this.denseOnly = false;
         }
      }
   }

   private boolean ensureCapacity(int capacity) {
      if (capacity > this.dense.length) {
         if (capacity > 1431655764) {
            this.denseOnly = false;
            return false;
         }

         capacity = Math.max(capacity, (int)(this.dense.length * 1.5));
         Object[] newDense = new Object[capacity];
         System.arraycopy(this.dense, 0, newDense, 0, this.dense.length);
         Arrays.fill(newDense, this.dense.length, newDense.length, Scriptable.NOT_FOUND);
         this.dense = newDense;
      }

      return true;
   }

   @Override
   public void put(int index, Scriptable start, Object value) {
      if (start == this && !this.isSealed() && this.dense != null && 0 <= index && (this.denseOnly || !this.isGetterOrSetter(null, index, true))) {
         if (!this.isExtensible() && this.length <= index) {
            return;
         }

         if (index < this.dense.length) {
            this.dense[index] = value;
            if (this.length <= index) {
               this.length = index + 1L;
            }

            return;
         }

         if (this.denseOnly && index < this.dense.length * 1.5 && this.ensureCapacity(index + 1)) {
            this.dense[index] = value;
            this.length = index + 1L;
            return;
         }

         this.denseOnly = false;
      }

      super.put(index, start, value);
      if (start == this && (this.lengthAttr & 1) == 0 && this.length <= index) {
         this.length = index + 1L;
      }
   }

   @Override
   public void delete(int index) {
      if (this.dense == null || 0 > index || index >= this.dense.length || this.isSealed() || !this.denseOnly && this.isGetterOrSetter(null, index, true)) {
         super.delete(index);
      } else {
         this.dense[index] = NOT_FOUND;
      }
   }

   @Override
   public Object[] getIds(boolean nonEnumerable, boolean getSymbols) {
      Object[] superIds = super.getIds(nonEnumerable, getSymbols);
      if (this.dense == null) {
         return superIds;
      }

      int N = this.dense.length;
      long currentLength = this.length;
      if (N > currentLength) {
         N = (int)currentLength;
      }

      if (N == 0) {
         return superIds;
      }

      int superLength = superIds.length;
      Object[] ids = new Object[N + superLength];
      int presentCount = 0;

      for (int i = 0; i != N; i++) {
         if (this.dense[i] != NOT_FOUND) {
            ids[presentCount] = i;
            presentCount++;
         }
      }

      if (presentCount != N) {
         Object[] tmp = new Object[presentCount + superLength];
         System.arraycopy(ids, 0, tmp, 0, presentCount);
         ids = tmp;
      }

      System.arraycopy(superIds, 0, ids, presentCount, superLength);
      return ids;
   }

   public List<Integer> getIndexIds() {
      Object[] ids = this.getIds();
      List<Integer> indices = new ArrayList<>(ids.length);

      for (Object id : ids) {
         int int32Id = ScriptRuntime.toInt32(id);
         if (int32Id >= 0 && ScriptRuntime.toString(int32Id).equals(ScriptRuntime.toString(id))) {
            indices.add(int32Id);
         }
      }

      return indices;
   }

   @Override
   public Object getDefaultValue(Class<?> hint) {
      if (hint == ScriptRuntime.NumberClass) {
         Context cx = Context.getContext();
         if (cx.getLanguageVersion() == 120) {
            return this.length;
         }
      }

      return super.getDefaultValue(hint);
   }

   private ScriptableObject defaultIndexPropertyDescriptor(Object value) {
      Scriptable scope = this.getParentScope();
      if (scope == null) {
         scope = this;
      }

      ScriptableObject desc = new NativeObject();
      ScriptRuntime.setBuiltinProtoAndParent(desc, scope, TopLevel.Builtins.Object);
      desc.defineProperty("value", value, 0);
      desc.defineProperty("writable", Boolean.TRUE, 0);
      desc.defineProperty("enumerable", Boolean.TRUE, 0);
      desc.defineProperty("configurable", Boolean.TRUE, 0);
      return desc;
   }

   @Override
   public int getAttributes(int index) {
      return this.dense != null && index >= 0 && index < this.dense.length && this.dense[index] != NOT_FOUND ? 0 : super.getAttributes(index);
   }

   @Override
   protected ScriptableObject getOwnPropertyDescriptor(Context cx, Object id) {
      if (this.dense != null) {
         int index = toDenseIndex(id);
         if (0 <= index && index < this.dense.length && this.dense[index] != NOT_FOUND) {
            Object value = this.dense[index];
            return this.defaultIndexPropertyDescriptor(value);
         }
      }

      return super.getOwnPropertyDescriptor(cx, id);
   }

   @Override
   protected void defineOwnProperty(Context cx, Object id, ScriptableObject desc, boolean checkValid) {
      if (this.dense != null) {
         Object[] values = this.dense;
         this.dense = null;
         this.denseOnly = false;

         for (int i = 0; i < values.length; i++) {
            if (values[i] != NOT_FOUND) {
               this.put(i, this, values[i]);
            }
         }
      }

      long index = toArrayIndex(id);
      if (index >= this.length) {
         this.length = index + 1L;
      }

      super.defineOwnProperty(cx, id, desc, checkValid);
   }

   private static Object jsConstructor(Context cx, Scriptable scope, Object[] args) {
      if (args.length == 0) {
         return new NativeArray(0L);
      }

      if (cx.getLanguageVersion() == 120) {
         return new NativeArray(args);
      }

      Object arg0 = args[0];
      if (args.length <= 1 && arg0 instanceof Number) {
         long len = ScriptRuntime.toUint32(arg0);
         if (len != ((Number)arg0).doubleValue()) {
            String msg = ScriptRuntime.getMessage0("msg.arraylength.bad");
            throw ScriptRuntime.rangeError(msg);
         } else {
            return new NativeArray(len);
         }
      } else {
         return new NativeArray(args);
      }
   }

   private static Scriptable callConstructorOrCreateArray(Context cx, Scriptable scope, Scriptable arg, long length, boolean lengthAlways) {
      Scriptable result = null;
      if (arg instanceof Function) {
         try {
            Object[] args = !lengthAlways && length <= 0L ? ScriptRuntime.emptyArgs : new Object[]{length};
            result = ((Function)arg).construct(cx, scope, args);
         } catch (EcmaError ee) {
            if (!"TypeError".equals(ee.getName())) {
               throw ee;
            }
         }
      }

      if (result == null) {
         result = cx.newArray(scope, length > 2147483647L ? 0 : (int)length);
      }

      return result;
   }

   private static Object js_from(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable items = ScriptRuntime.toObject(scope, args.length >= 1 ? args[0] : Undefined.instance);
      Object mapArg = args.length >= 2 ? args[1] : Undefined.instance;
      Scriptable thisArg = Undefined.SCRIPTABLE_UNDEFINED;
      boolean mapping = !Undefined.isUndefined(mapArg);
      Function mapFn = null;
      if (mapping) {
         if (!(mapArg instanceof Function)) {
            throw ScriptRuntime.typeError0("msg.map.function.not");
         }

         mapFn = (Function)mapArg;
         if (args.length >= 3) {
            thisArg = ensureScriptable(args[2]);
         }
      }

      Object iteratorProp = ScriptableObject.getProperty(items, SymbolKey.ITERATOR);
      if (!(items instanceof NativeArray) && iteratorProp != Scriptable.NOT_FOUND && !Undefined.isUndefined(iteratorProp)) {
         Object iterator = ScriptRuntime.callIterator(items, cx, scope);
         if (!Undefined.isUndefined(iterator)) {
            Scriptable result = callConstructorOrCreateArray(cx, scope, thisObj, 0L, false);
            long k = 0L;

            try (IteratorLikeIterable it = new IteratorLikeIterable(cx, scope, iterator)) {
               for (Object temp : it) {
                  if (mapping) {
                     temp = mapFn.call(cx, scope, thisArg, new Object[]{temp, k});
                  }

                  defineElem(cx, result, k, temp);
                  k++;
               }
            }

            setLengthProperty(cx, result, k);
            return result;
         }
      }

      long length = getLengthProperty(cx, items, false);
      Scriptable result = callConstructorOrCreateArray(cx, scope, thisObj, length, true);

      for (long k = 0L; k < length; k++) {
         Object temp = getRawElem(items, k);
         if (temp != Scriptable.NOT_FOUND) {
            if (mapping) {
               temp = mapFn.call(cx, scope, thisArg, new Object[]{temp, k});
            }

            defineElem(cx, result, k, temp);
         }
      }

      setLengthProperty(cx, result, length);
      return result;
   }

   private static Object js_of(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable result = callConstructorOrCreateArray(cx, scope, thisObj, args.length, true);

      for (int i = 0; i < args.length; i++) {
         defineElem(cx, result, i, args[i]);
      }

      setLengthProperty(cx, result, args.length);
      return result;
   }

   public long getLength() {
      return this.length;
   }

   @Deprecated
   public long jsGet_length() {
      return this.getLength();
   }

   void setDenseOnly(boolean denseOnly) {
      if (denseOnly && !this.denseOnly) {
         throw new IllegalArgumentException();
      }

      this.denseOnly = denseOnly;
   }

   private void setLength(Object val) {
      if ((this.lengthAttr & 1) == 0) {
         double d = ScriptRuntime.toNumber(val);
         long longVal = ScriptRuntime.toUint32(d);
         if (longVal != d) {
            String msg = ScriptRuntime.getMessage0("msg.arraylength.bad");
            throw ScriptRuntime.rangeError(msg);
         }

         if (this.denseOnly) {
            if (longVal < this.length) {
               Arrays.fill(this.dense, (int)longVal, this.dense.length, NOT_FOUND);
               this.length = longVal;
               return;
            }

            if (longVal < 1431655764L && longVal < this.length * 1.5 && this.ensureCapacity((int)longVal)) {
               this.length = longVal;
               return;
            }

            this.denseOnly = false;
         }

         if (longVal < this.length) {
            if (this.length - longVal > 4096L) {
               Object[] e = this.getIds();

               for (int i = 0; i < e.length; i++) {
                  Object id = e[i];
                  if (id instanceof String) {
                     String strId = (String)id;
                     long index = toArrayIndex(strId);
                     if (index >= longVal) {
                        this.delete(strId);
                     }
                  } else {
                     int index = (Integer)id;
                     if (index >= longVal) {
                        this.delete(index);
                     }
                  }
               }
            } else {
               for (long i = longVal; i < this.length; i++) {
                  deleteElem(this, i);
               }
            }
         }

         this.length = longVal;
      }
   }

   static long getLengthProperty(Context cx, Scriptable obj, boolean throwIfTooLarge) {
      if (obj instanceof NativeString) {
         return ((NativeString)obj).getLength();
      }

      if (obj instanceof NativeArray) {
         return ((NativeArray)obj).getLength();
      }

      Object len = ScriptableObject.getProperty(obj, "length");
      if (len == Scriptable.NOT_FOUND) {
         return 0L;
      }

      double doubleLen = ScriptRuntime.toNumber(len);
      if (doubleLen > 9.007199254740991E15) {
         if (throwIfTooLarge) {
            String msg = ScriptRuntime.getMessage0("msg.arraylength.bad");
            throw ScriptRuntime.rangeError(msg);
         } else {
            return 2147483647L;
         }
      } else {
         return doubleLen < 0.0 ? 0L : ScriptRuntime.toUint32(len);
      }
   }

   private static Object setLengthProperty(Context cx, Scriptable target, long length) {
      Object len = ScriptRuntime.wrapNumber(length);
      ScriptableObject.putProperty(target, "length", len);
      return len;
   }

   private static void deleteElem(Scriptable target, long index) {
      int i = (int)index;
      if (i == index) {
         target.delete(i);
      } else {
         target.delete(Long.toString(index));
      }
   }

   private static Object getElem(Context cx, Scriptable target, long index) {
      Object elem = getRawElem(target, index);
      return elem != Scriptable.NOT_FOUND ? elem : Undefined.instance;
   }

   private static Object getRawElem(Scriptable target, long index) {
      return index > 2147483647L ? ScriptableObject.getProperty(target, Long.toString(index)) : ScriptableObject.getProperty(target, (int)index);
   }

   private static void defineElem(Context cx, Scriptable target, long index, Object value) {
      if (index > 2147483647L) {
         String id = Long.toString(index);
         target.put(id, target, value);
      } else {
         target.put((int)index, target, value);
      }
   }

   private static void setElem(Context cx, Scriptable target, long index, Object value) {
      if (index > 2147483647L) {
         String id = Long.toString(index);
         ScriptableObject.putProperty(target, id, value);
      } else {
         ScriptableObject.putProperty(target, (int)index, value);
      }
   }

   private static void setRawElem(Context cx, Scriptable target, long index, Object value) {
      if (value == NOT_FOUND) {
         deleteElem(target, index);
      } else {
         setElem(cx, target, index, value);
      }
   }

   private static String toStringHelper(Context cx, Scriptable scope, Scriptable thisObj, boolean toSource, boolean toLocale) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      long length = getLengthProperty(cx, o, false);
      StringBuilder result = new StringBuilder(256);
      String separator;
      if (toSource) {
         result.append('[');
         separator = ", ";
      } else {
         separator = ",";
      }

      boolean haslast = false;
      long i = 0L;
      boolean toplevel;
      boolean iterating;
      if (cx.iterating == null) {
         toplevel = true;
         iterating = false;
         cx.iterating = new ObjToIntMap(31);
      } else {
         toplevel = false;
         iterating = cx.iterating.has(o);
      }

      try {
         if (!iterating) {
            cx.iterating.put(o, 0);
            boolean skipUndefinedAndNull = !toSource || cx.getLanguageVersion() < 150;

            for (i = 0L; i < length; i++) {
               if (i > 0L) {
                  result.append(separator);
               }

               Object elem = getRawElem(o, i);
               if (elem != NOT_FOUND && (!skipUndefinedAndNull || elem != null && elem != Undefined.instance)) {
                  haslast = true;
                  if (toSource) {
                     result.append(ScriptRuntime.uneval(cx, scope, elem));
                  } else if (elem instanceof String) {
                     result.append((String)elem);
                  } else {
                     if (toLocale) {
                        Callable fun = ScriptRuntime.getPropFunctionAndThis(elem, "toLocaleString", cx, scope);
                        Scriptable funThis = ScriptRuntime.lastStoredScriptable(cx);
                        elem = fun.call(cx, scope, funThis, ScriptRuntime.emptyArgs);
                     }

                     result.append(ScriptRuntime.toString(elem));
                  }
               } else {
                  haslast = false;
               }
            }

            cx.iterating.remove(o);
         }
      } finally {
         if (toplevel) {
            cx.iterating = null;
         }
      }

      if (toSource) {
         if (!haslast && i > 0L) {
            result.append(", ]");
         } else {
            result.append(']');
         }
      }

      return result.toString();
   }

   private static String js_join(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      long llength = getLengthProperty(cx, o, false);
      int length = (int)llength;
      if (llength != length) {
         throw Context.reportRuntimeError1("msg.arraylength.too.big", String.valueOf(llength));
      }

      String separator = args.length >= 1 && args[0] != Undefined.instance ? ScriptRuntime.toString(args[0]) : ",";
      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly) {
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < length; i++) {
               if (i != 0) {
                  sb.append(separator);
               }

               if (i < na.dense.length) {
                  Object temp = na.dense[i];
                  if (temp != null && temp != Undefined.instance && temp != Scriptable.NOT_FOUND) {
                     sb.append(ScriptRuntime.toString(temp));
                  }
               }
            }

            return sb.toString();
         }
      }

      if (length == 0) {
         return "";
      }

      String[] buf = new String[length];
      int total_size = 0;

      for (int i = 0; i != length; i++) {
         Object temp = getElem(cx, o, i);
         if (temp != null && temp != Undefined.instance) {
            String str = ScriptRuntime.toString(temp);
            total_size += str.length();
            buf[i] = str;
         }
      }

      total_size += (length - 1) * separator.length();
      StringBuilder sb = new StringBuilder(total_size);

      for (int i = 0; i != length; i++) {
         if (i != 0) {
            sb.append(separator);
         }

         String str = buf[i];
         if (str != null) {
            sb.append(str);
         }
      }

      return sb.toString();
   }

   private static Scriptable js_reverse(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly) {
            int i = 0;

            for (int j = (int)na.length - 1; i < j; j--) {
               Object temp = na.dense[i];
               na.dense[i] = na.dense[j];
               na.dense[j] = temp;
               i++;
            }

            return o;
         }
      }

      long len = getLengthProperty(cx, o, false);
      long half = len / 2L;

      for (long i = 0L; i < half; i++) {
         long j = len - i - 1L;
         Object temp1 = getRawElem(o, i);
         Object temp2 = getRawElem(o, j);
         setRawElem(cx, o, i, temp2);
         setRawElem(cx, o, j, temp1);
      }

      return o;
   }

   private static Scriptable js_sort(final Context cx, final Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      Comparator<Object> comparator;
      if (args.length > 0 && Undefined.instance != args[0]) {
         final Callable jsCompareFunction = ScriptRuntime.getValueFunctionAndThis(args[0], cx);
         final Scriptable funThis = ScriptRuntime.lastStoredScriptable(cx);
         final Object[] cmpBuf = new Object[2];
         comparator = new NativeArray.ElementComparator(new Comparator<Object>() {
            @Override
            public int compare(Object x, Object y) {
               cmpBuf[0] = x;
               cmpBuf[1] = y;
               Object ret = jsCompareFunction.call(cx, scope, funThis, cmpBuf);
               double d = ScriptRuntime.toNumber(ret);
               int cmp = Double.compare(d, 0.0);
               if (cmp < 0) {
                  return -1;
               } else {
                  return cmp > 0 ? 1 : 0;
               }
            }
         });
      } else {
         comparator = DEFAULT_COMPARATOR;
      }

      long llength = getLengthProperty(cx, o, false);
      int length = (int)llength;
      if (llength != length) {
         throw Context.reportRuntimeError1("msg.arraylength.too.big", String.valueOf(llength));
      }

      Object[] working = new Object[length];

      for (int i = 0; i != length; i++) {
         working[i] = getRawElem(o, i);
      }

      Sorting.get().hybridSort(working, comparator);

      for (int i = 0; i < length; i++) {
         setRawElem(cx, o, i, working[i]);
      }

      return o;
   }

   private static Object js_push(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly && na.ensureCapacity((int)na.length + args.length)) {
            for (int i = 0; i < args.length; i++) {
               na.dense[(int)(na.length++)] = args[i];
            }

            return ScriptRuntime.wrapNumber(na.length);
         }
      }

      long length = getLengthProperty(cx, o, false);

      for (int i = 0; i < args.length; i++) {
         setElem(cx, o, length + i, args[i]);
      }

      length += args.length;
      Object lengthObj = setLengthProperty(cx, o, length);
      if (cx.getLanguageVersion() == 120) {
         return args.length == 0 ? Undefined.instance : args[args.length - 1];
      } else {
         return lengthObj;
      }
   }

   private static Object js_pop(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly && na.length > 0L) {
            na.length--;
            Object result = na.dense[(int)na.length];
            na.dense[(int)na.length] = NOT_FOUND;
            return result;
         }
      }

      long length = getLengthProperty(cx, o, false);
      Object result;
      if (length > 0L) {
         result = getElem(cx, o, --length);
         deleteElem(o, length);
      } else {
         result = Undefined.instance;
      }

      setLengthProperty(cx, o, length);
      return result;
   }

   private static Object js_shift(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly && na.length > 0L) {
            na.length--;
            Object result = na.dense[0];
            System.arraycopy(na.dense, 1, na.dense, 0, (int)na.length);
            na.dense[(int)na.length] = NOT_FOUND;
            return result == NOT_FOUND ? Undefined.instance : result;
         }
      }

      long length = getLengthProperty(cx, o, false);
      Object result;
      if (length > 0L) {
         long i = 0L;
         length--;
         result = getElem(cx, o, i);
         if (length > 0L) {
            for (long var13 = 1L; var13 <= length; var13++) {
               Object temp = getRawElem(o, var13);
               setRawElem(cx, o, var13 - 1L, temp);
            }
         }

         deleteElem(o, length);
      } else {
         result = Undefined.instance;
      }

      setLengthProperty(cx, o, length);
      return result;
   }

   private static Object js_unshift(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly && na.ensureCapacity((int)na.length + args.length)) {
            System.arraycopy(na.dense, 0, na.dense, args.length, (int)na.length);

            for (int i = 0; i < args.length; i++) {
               na.dense[i] = args[i];
            }

            na.length += args.length;
            return ScriptRuntime.wrapNumber(na.length);
         }
      }

      long length = getLengthProperty(cx, o, false);
      int argc = args.length;
      if (args.length > 0) {
         if (length > 0L) {
            for (long last = length - 1L; last >= 0L; last--) {
               Object temp = getRawElem(o, last);
               setRawElem(cx, o, last + argc, temp);
            }
         }

         for (int i = 0; i < args.length; i++) {
            setElem(cx, o, i, args[i]);
         }
      }

      length += args.length;
      return setLengthProperty(cx, o, length);
   }

   private static Object js_splice(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      NativeArray na = null;
      boolean denseMode = false;
      if (o instanceof NativeArray) {
         na = (NativeArray)o;
         denseMode = na.denseOnly;
      }

      scope = getTopLevelScope(scope);
      int argc = args.length;
      if (argc == 0) {
         return cx.newArray(scope, 0);
      }

      long length = getLengthProperty(cx, o, false);
      long begin = toSliceIndex(ScriptRuntime.toInteger(args[0]), length);
      argc--;
      long count;
      if (args.length == 1) {
         count = length - begin;
      } else {
         double dcount = ScriptRuntime.toInteger(args[1]);
         if (dcount < 0.0) {
            count = 0L;
         } else if (dcount > length - begin) {
            count = length - begin;
         } else {
            count = (long)dcount;
         }

         argc--;
      }

      long end = begin + count;
      Object result;
      if (count != 0L) {
         if (count == 1L && cx.getLanguageVersion() == 120) {
            result = getElem(cx, o, begin);
         } else if (denseMode) {
            int intLen = (int)(end - begin);
            Object[] copy = new Object[intLen];
            System.arraycopy(na.dense, (int)begin, copy, 0, intLen);
            result = cx.newArray(scope, copy);
         } else {
            Scriptable resultArray = cx.newArray(scope, 0);

            for (long last = begin; last != end; last++) {
               Object temp = getRawElem(o, last);
               if (temp != NOT_FOUND) {
                  setElem(cx, resultArray, last - begin, temp);
               }
            }

            setLengthProperty(cx, resultArray, end - begin);
            result = resultArray;
         }
      } else if (cx.getLanguageVersion() == 120) {
         result = Undefined.instance;
      } else {
         result = cx.newArray(scope, 0);
      }

      long delta = argc - count;
      if (denseMode && length + delta < 2147483647L && na.ensureCapacity((int)(length + delta))) {
         System.arraycopy(na.dense, (int)end, na.dense, (int)(begin + argc), (int)(length - end));
         if (argc > 0) {
            System.arraycopy(args, 2, na.dense, (int)begin, argc);
         }

         if (delta < 0L) {
            Arrays.fill(na.dense, (int)(length + delta), (int)length, NOT_FOUND);
         }

         na.length = length + delta;
         return result;
      } else {
         if (delta > 0L) {
            for (long last = length - 1L; last >= end; last--) {
               Object temp = getRawElem(o, last);
               setRawElem(cx, o, last + delta, temp);
            }
         } else if (delta < 0L) {
            for (long last = end; last < length; last++) {
               Object temp = getRawElem(o, last);
               setRawElem(cx, o, last + delta, temp);
            }

            for (long k = length - 1L; k >= length + delta; k--) {
               deleteElem(o, k);
            }
         }

         int argoffset = args.length - argc;

         for (int i = 0; i < argc; i++) {
            setElem(cx, o, begin + i, args[i + argoffset]);
         }

         setLengthProperty(cx, o, length + delta);
         return result;
      }
   }

   private static boolean isConcatSpreadable(Context cx, Scriptable scope, Object val) {
      if (val instanceof Scriptable) {
         Object spreadable = ScriptableObject.getProperty((Scriptable)val, SymbolKey.IS_CONCAT_SPREADABLE);
         if (spreadable != Scriptable.NOT_FOUND && !Undefined.isUndefined(spreadable)) {
            return ScriptRuntime.toBoolean(spreadable);
         }
      }

      if (cx.getLanguageVersion() < 200) {
         Function ctor = ScriptRuntime.getExistingCtor(cx, scope, "Array");
         if (ScriptRuntime.instanceOf(val, ctor, cx)) {
            return true;
         }
      }

      return js_isArray(val);
   }

   private static long concatSpreadArg(Context cx, Scriptable result, Scriptable arg, long offset) {
      long srclen = getLengthProperty(cx, arg, false);
      long newlen = srclen + offset;
      if (newlen <= 2147483647L && result instanceof NativeArray) {
         NativeArray denseResult = (NativeArray)result;
         if (denseResult.denseOnly && arg instanceof NativeArray) {
            NativeArray denseArg = (NativeArray)arg;
            if (denseArg.denseOnly) {
               denseResult.ensureCapacity((int)newlen);
               System.arraycopy(denseArg.dense, 0, denseResult.dense, (int)offset, (int)srclen);
               return newlen;
            }
         }
      }

      long dstpos = offset;

      for (long srcpos = 0L; srcpos < srclen; dstpos++) {
         Object temp = getRawElem(arg, srcpos);
         if (temp != Scriptable.NOT_FOUND) {
            defineElem(cx, result, dstpos, temp);
         }

         srcpos++;
      }

      return newlen;
   }

   private static long doConcat(Context cx, Scriptable scope, Scriptable result, Object arg, long offset) {
      if (isConcatSpreadable(cx, scope, arg)) {
         return concatSpreadArg(cx, result, (Scriptable)arg, offset);
      }

      defineElem(cx, result, offset, arg);
      return offset + 1L;
   }

   private static Scriptable js_concat(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      scope = getTopLevelScope(scope);
      Scriptable result = cx.newArray(scope, 0);
      long length = doConcat(cx, scope, result, o, 0L);

      for (Object arg : args) {
         length = doConcat(cx, scope, result, arg, length);
      }

      setLengthProperty(cx, result, length);
      return result;
   }

   private static Scriptable js_slice(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      Scriptable result = cx.newArray(scope, 0);
      long len = getLengthProperty(cx, o, false);
      long begin;
      long end;
      if (args.length == 0) {
         begin = 0L;
         end = len;
      } else {
         begin = toSliceIndex(ScriptRuntime.toInteger(args[0]), len);
         if (args.length != 1 && args[1] != Undefined.instance) {
            end = toSliceIndex(ScriptRuntime.toInteger(args[1]), len);
         } else {
            end = len;
         }
      }

      for (long slot = begin; slot < end; slot++) {
         Object temp = getRawElem(o, slot);
         if (temp != NOT_FOUND) {
            defineElem(cx, result, slot - begin, temp);
         }
      }

      setLengthProperty(cx, result, Math.max(0L, end - begin));
      return result;
   }

   private static long toSliceIndex(double value, long length) {
      long result;
      if (value < 0.0) {
         if (value + length < 0.0) {
            result = 0L;
         } else {
            result = (long)(value + length);
         }
      } else if (value > length) {
         result = length;
      } else {
         result = (long)value;
      }

      return result;
   }

   private static Object js_indexOf(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Object compareTo = args.length > 0 ? args[0] : Undefined.instance;
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      long length = getLengthProperty(cx, o, false);
      long start;
      if (args.length < 2) {
         start = 0L;
      } else {
         start = (long)ScriptRuntime.toInteger(args[1]);
         if (start < 0L) {
            start += length;
            if (start < 0L) {
               start = 0L;
            }
         }

         if (start > length - 1L) {
            return NEGATIVE_ONE;
         }
      }

      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly) {
            Scriptable proto = na.getPrototype();

            for (int i = (int)start; i < length; i++) {
               Object val = na.dense[i];
               if (val == NOT_FOUND && proto != null) {
                  val = ScriptableObject.getProperty(proto, i);
               }

               if (val != NOT_FOUND && ScriptRuntime.shallowEq(val, compareTo)) {
                  return (long)i;
               }
            }

            return NEGATIVE_ONE;
         }
      }

      for (long i = start; i < length; i++) {
         Object val = getRawElem(o, i);
         if (val != NOT_FOUND && ScriptRuntime.shallowEq(val, compareTo)) {
            return i;
         }
      }

      return NEGATIVE_ONE;
   }

   private static Object js_lastIndexOf(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Object compareTo = args.length > 0 ? args[0] : Undefined.instance;
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      long length = getLengthProperty(cx, o, false);
      long start;
      if (args.length < 2) {
         start = length - 1L;
      } else {
         start = (long)ScriptRuntime.toInteger(args[1]);
         if (start >= length) {
            start = length - 1L;
         } else if (start < 0L) {
            start += length;
         }

         if (start < 0L) {
            return NEGATIVE_ONE;
         }
      }

      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly) {
            Scriptable proto = na.getPrototype();

            for (int i = (int)start; i >= 0; i--) {
               Object val = na.dense[i];
               if (val == NOT_FOUND && proto != null) {
                  val = ScriptableObject.getProperty(proto, i);
               }

               if (val != NOT_FOUND && ScriptRuntime.shallowEq(val, compareTo)) {
                  return (long)i;
               }
            }

            return NEGATIVE_ONE;
         }
      }

      for (long i = start; i >= 0L; i--) {
         Object val = getRawElem(o, i);
         if (val != NOT_FOUND && ScriptRuntime.shallowEq(val, compareTo)) {
            return i;
         }
      }

      return NEGATIVE_ONE;
   }

   private static Boolean js_includes(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Object compareTo = args.length > 0 ? args[0] : Undefined.instance;
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      long len = ScriptRuntime.toLength(new Object[]{getProperty(thisObj, "length")}, 0);
      if (len == 0L) {
         return Boolean.FALSE;
      }

      long k;
      if (args.length < 2) {
         k = 0L;
      } else {
         k = (long)ScriptRuntime.toInteger(args[1]);
         if (k < 0L) {
            k += len;
            if (k < 0L) {
               k = 0L;
            }
         }

         if (k > len - 1L) {
            return Boolean.FALSE;
         }
      }

      if (o instanceof NativeArray) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly) {
            Scriptable proto = na.getPrototype();

            for (int i = (int)k; i < len; i++) {
               Object elementK = na.dense[i];
               if (elementK == NOT_FOUND && proto != null) {
                  elementK = ScriptableObject.getProperty(proto, i);
               }

               if (elementK == NOT_FOUND) {
                  elementK = Undefined.instance;
               }

               if (ScriptRuntime.sameZero(elementK, compareTo)) {
                  return Boolean.TRUE;
               }
            }

            return Boolean.FALSE;
         }
      }

      while (k < len) {
         Object elementK = getRawElem(o, k);
         if (elementK == NOT_FOUND) {
            elementK = Undefined.instance;
         }

         if (ScriptRuntime.sameZero(elementK, compareTo)) {
            return Boolean.TRUE;
         }

         k++;
      }

      return Boolean.FALSE;
   }

   private static Object js_fill(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      long len = getLengthProperty(cx, o, false);
      long relativeStart = 0L;
      if (args.length >= 2) {
         relativeStart = (long)ScriptRuntime.toInteger(args[1]);
      }

      long k;
      if (relativeStart < 0L) {
         k = Math.max(len + relativeStart, 0L);
      } else {
         k = Math.min(relativeStart, len);
      }

      long relativeEnd = len;
      if (args.length >= 3 && !Undefined.isUndefined(args[2])) {
         relativeEnd = (long)ScriptRuntime.toInteger(args[2]);
      }

      long fin;
      if (relativeEnd < 0L) {
         fin = Math.max(len + relativeEnd, 0L);
      } else {
         fin = Math.min(relativeEnd, len);
      }

      Object value = args.length > 0 ? args[0] : Undefined.instance;

      for (long i = k; i < fin; i++) {
         setRawElem(cx, thisObj, i, value);
      }

      return thisObj;
   }

   private static Object js_copyWithin(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      long len = getLengthProperty(cx, o, false);
      Object targetArg = args.length >= 1 ? args[0] : Undefined.instance;
      long relativeTarget = (long)ScriptRuntime.toInteger(targetArg);
      long to;
      if (relativeTarget < 0L) {
         to = Math.max(len + relativeTarget, 0L);
      } else {
         to = Math.min(relativeTarget, len);
      }

      Object startArg = args.length >= 2 ? args[1] : Undefined.instance;
      long relativeStart = (long)ScriptRuntime.toInteger(startArg);
      long from;
      if (relativeStart < 0L) {
         from = Math.max(len + relativeStart, 0L);
      } else {
         from = Math.min(relativeStart, len);
      }

      long relativeEnd = len;
      if (args.length >= 3 && !Undefined.isUndefined(args[2])) {
         relativeEnd = (long)ScriptRuntime.toInteger(args[2]);
      }

      long fin;
      if (relativeEnd < 0L) {
         fin = Math.max(len + relativeEnd, 0L);
      } else {
         fin = Math.min(relativeEnd, len);
      }

      long count = Math.min(fin - from, len - to);
      int direction = 1;
      if (from < to && to < from + count) {
         direction = -1;
         from = from + count - 1L;
         to = to + count - 1L;
      }

      if (o instanceof NativeArray && count <= 2147483647L) {
         NativeArray na = (NativeArray)o;
         if (na.denseOnly) {
            while (count > 0L) {
               na.dense[(int)to] = na.dense[(int)from];
               from += direction;
               to += direction;
               count--;
            }

            return thisObj;
         }
      }

      while (count > 0L) {
         Object temp = getRawElem(o, from);
         if (temp != Scriptable.NOT_FOUND && !Undefined.isUndefined(temp)) {
            setElem(cx, o, to, temp);
         } else {
            deleteElem(o, to);
         }

         from += direction;
         to += direction;
         count--;
      }

      return thisObj;
   }

   private static Object iterativeMethod(Context cx, IdFunctionObject idFunctionObject, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      int id = Math.abs(idFunctionObject.methodId());
      if (22 == id || 23 == id) {
         ScriptRuntimeES6.requireObjectCoercible(cx, o, idFunctionObject);
      }

      long length = getLengthProperty(cx, o, id == 20);
      Object callbackArg = args.length > 0 ? args[0] : Undefined.instance;
      if (callbackArg != null && callbackArg instanceof Function) {
         if (cx.getLanguageVersion() >= 200 && callbackArg instanceof NativeRegExp) {
            throw ScriptRuntime.notFunctionError(callbackArg);
         }

         Function f = (Function)callbackArg;
         Scriptable parent = ScriptableObject.getTopLevelScope(f);
         Scriptable thisArg;
         if (args.length >= 2 && args[1] != null && args[1] != Undefined.instance) {
            thisArg = ScriptRuntime.toObject(cx, scope, args[1]);
         } else {
            thisArg = parent;
         }

         Scriptable array = null;
         if (id == 18 || id == 20) {
            int resultLength = id == 20 ? (int)length : 0;
            array = cx.newArray(scope, resultLength);
         }

         long j = 0L;

         for (long i = 0L; i < length; i++) {
            Object[] innerArgs = new Object[3];
            Object elem = getRawElem(o, i);
            if (elem == Scriptable.NOT_FOUND) {
               if (id != 22 && id != 23) {
                  continue;
               }

               elem = Undefined.instance;
            }

            innerArgs[0] = elem;
            innerArgs[1] = i;
            innerArgs[2] = o;
            Object result = f.call(cx, parent, thisArg, innerArgs);
            switch (id) {
               case 17:
                  if (!ScriptRuntime.toBoolean(result)) {
                     return Boolean.FALSE;
                  }
                  break;
               case 18:
                  if (ScriptRuntime.toBoolean(result)) {
                     defineElem(cx, array, j++, innerArgs[0]);
                  }
               case 19:
               default:
                  break;
               case 20:
                  defineElem(cx, array, i, result);
                  break;
               case 21:
                  if (ScriptRuntime.toBoolean(result)) {
                     return Boolean.TRUE;
                  }
                  break;
               case 22:
                  if (ScriptRuntime.toBoolean(result)) {
                     return elem;
                  }
                  break;
               case 23:
                  if (ScriptRuntime.toBoolean(result)) {
                     return ScriptRuntime.wrapNumber(i);
                  }
            }
         }

         switch (id) {
            case 17:
               return Boolean.TRUE;
            case 18:
            case 20:
               return array;
            case 19:
            case 22:
            default:
               return Undefined.instance;
            case 21:
               return Boolean.FALSE;
            case 23:
               return ScriptRuntime.wrapNumber(-1.0);
         }
      } else {
         throw ScriptRuntime.notFunctionError(callbackArg);
      }
   }

   private static Object reduceMethod(Context cx, int id, Scriptable scope, Scriptable thisObj, Object[] args) {
      Scriptable o = ScriptRuntime.toObject(cx, scope, thisObj);
      long length = getLengthProperty(cx, o, false);
      Object callbackArg = args.length > 0 ? args[0] : Undefined.instance;
      if (callbackArg != null && callbackArg instanceof Function) {
         Function f = (Function)callbackArg;
         Scriptable parent = ScriptableObject.getTopLevelScope(f);
         boolean movingLeft = id == 24;
         Object value = args.length > 1 ? args[1] : Scriptable.NOT_FOUND;

         for (long i = 0L; i < length; i++) {
            long index = movingLeft ? i : length - 1L - i;
            Object elem = getRawElem(o, index);
            if (elem != Scriptable.NOT_FOUND) {
               if (value == Scriptable.NOT_FOUND) {
                  value = elem;
               } else {
                  Object[] innerArgs = new Object[]{value, elem, index, o};
                  value = f.call(cx, parent, parent, innerArgs);
               }
            }
         }

         if (value == Scriptable.NOT_FOUND) {
            throw ScriptRuntime.typeError0("msg.empty.array.reduce");
         } else {
            return value;
         }
      } else {
         throw ScriptRuntime.notFunctionError(callbackArg);
      }
   }

   private static boolean js_isArray(Object o) {
      return !(o instanceof Scriptable) ? false : "Array".equals(((Scriptable)o).getClassName());
   }

   @Override
   public boolean contains(Object o) {
      return this.indexOf(o) > -1;
   }

   @Override
   public Object[] toArray() {
      return this.toArray(ScriptRuntime.emptyArgs);
   }

   @Override
   public Object[] toArray(Object[] a) {
      long longLen = this.length;
      if (longLen > 2147483647L) {
         throw new IllegalStateException();
      }

      int len = (int)longLen;
      Object[] array = a.length >= len ? a : (Object[])Array.newInstance(a.getClass().getComponentType(), len);

      for (int i = 0; i < len; i++) {
         array[i] = this.get(i);
      }

      return array;
   }

   @Override
   public boolean containsAll(Collection c) {
      for (Object aC : c) {
         if (!this.contains(aC)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public int size() {
      long longLen = this.length;
      if (longLen > 2147483647L) {
         throw new IllegalStateException();
      } else {
         return (int)longLen;
      }
   }

   @Override
   public boolean isEmpty() {
      return this.length == 0L;
   }

   public Object get(long index) {
      if (index >= 0L && index < this.length) {
         Object value = getRawElem(this, index);
         if (value == Scriptable.NOT_FOUND || value == Undefined.instance) {
            return null;
         } else {
            return value instanceof Wrapper ? ((Wrapper)value).unwrap() : value;
         }
      } else {
         throw new IndexOutOfBoundsException();
      }
   }

   @Override
   public Object get(int index) {
      return this.get((long)index);
   }

   @Override
   public int indexOf(Object o) {
      long longLen = this.length;
      if (longLen > 2147483647L) {
         throw new IllegalStateException();
      }

      int len = (int)longLen;
      if (o == null) {
         for (int i = 0; i < len; i++) {
            if (this.get(i) == null) {
               return i;
            }
         }
      } else {
         for (int i = 0; i < len; i++) {
            if (o.equals(this.get(i))) {
               return i;
            }
         }
      }

      return -1;
   }

   @Override
   public int lastIndexOf(Object o) {
      long longLen = this.length;
      if (longLen > 2147483647L) {
         throw new IllegalStateException();
      }

      int len = (int)longLen;
      if (o == null) {
         for (int i = len - 1; i >= 0; i--) {
            if (this.get(i) == null) {
               return i;
            }
         }
      } else {
         for (int i = len - 1; i >= 0; i--) {
            if (o.equals(this.get(i))) {
               return i;
            }
         }
      }

      return -1;
   }

   @Override
   public Iterator iterator() {
      return this.listIterator(0);
   }

   @Override
   public ListIterator listIterator() {
      return this.listIterator(0);
   }

   @Override
   public ListIterator listIterator(final int start) {
      long longLen = this.length;
      if (longLen > 2147483647L) {
         throw new IllegalStateException();
      } else {
         final int len = (int)longLen;
         if (start >= 0 && start <= len) {
            return new ListIterator() {
               int cursor = start;

               @Override
               public boolean hasNext() {
                  return this.cursor < len;
               }

               @Override
               public Object next() {
                  if (this.cursor == len) {
                     throw new NoSuchElementException();
                  } else {
                     return NativeArray.this.get(this.cursor++);
                  }
               }

               @Override
               public boolean hasPrevious() {
                  return this.cursor > 0;
               }

               @Override
               public Object previous() {
                  if (this.cursor == 0) {
                     throw new NoSuchElementException();
                  } else {
                     return NativeArray.this.get(--this.cursor);
                  }
               }

               @Override
               public int nextIndex() {
                  return this.cursor;
               }

               @Override
               public int previousIndex() {
                  return this.cursor - 1;
               }

               @Override
               public void remove() {
                  throw new UnsupportedOperationException();
               }

               @Override
               public void add(Object o) {
                  throw new UnsupportedOperationException();
               }

               @Override
               public void set(Object o) {
                  throw new UnsupportedOperationException();
               }
            };
         } else {
            throw new IndexOutOfBoundsException("Index: " + start);
         }
      }
   }

   @Override
   public boolean add(Object o) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean remove(Object o) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean addAll(Collection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean removeAll(Collection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean retainAll(Collection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void clear() {
      throw new UnsupportedOperationException();
   }

   @Override
   public void add(int index, Object element) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean addAll(int index, Collection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public Object set(int index, Object element) {
      throw new UnsupportedOperationException();
   }

   @Override
   public Object remove(int index) {
      throw new UnsupportedOperationException();
   }

   @Override
   public List subList(int fromIndex, int toIndex) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected int findPrototypeId(Symbol k) {
      return SymbolKey.ITERATOR.equals(k) ? 32 : 0;
   }

   @Override
   protected int findPrototypeId(String s) {
      int id;
      String X;
      id = 0;
      X = null;
      label87:
      switch (s.length()) {
         case 3:
            int cxxx = s.charAt(0);
            if (cxxx == 109) {
               if (s.charAt(2) == 'p' && s.charAt(1) == 'a') {
                  int idx = 20;
                  return idx;
               }
            } else if (cxxx == 112 && s.charAt(2) == 'p' && s.charAt(1) == 'o') {
               int idx = 9;
               return idx;
            }
            break;
         case 4:
            switch (s.charAt(2)) {
               case 'i':
                  X = "join";
                  id = 5;
               case 'j':
               case 'k':
               case 'o':
               case 'p':
               case 'q':
               case 't':
               case 'u':
               case 'v':
               case 'w':
               case 'x':
               default:
                  break label87;
               case 'l':
                  X = "fill";
                  id = 26;
                  break label87;
               case 'm':
                  X = "some";
                  id = 21;
                  break label87;
               case 'n':
                  X = "find";
                  id = 22;
                  break label87;
               case 'r':
                  X = "sort";
                  id = 7;
                  break label87;
               case 's':
                  X = "push";
                  id = 8;
                  break label87;
               case 'y':
                  X = "keys";
                  id = 27;
                  break label87;
            }
         case 5:
            int cxx = s.charAt(1);
            if (cxx == 104) {
               X = "shift";
               id = 10;
            } else if (cxx == 108) {
               X = "slice";
               id = 14;
            } else if (cxx == 118) {
               X = "every";
               id = 17;
            }
            break;
         case 6:
            switch (s.charAt(0)) {
               case 'c':
                  X = "concat";
                  id = 13;
                  break label87;
               case 'f':
                  X = "filter";
                  id = 18;
                  break label87;
               case 'r':
                  X = "reduce";
                  id = 24;
                  break label87;
               case 's':
                  X = "splice";
                  id = 12;
                  break label87;
               case 'v':
                  X = "values";
                  id = 28;
               default:
                  break label87;
            }
         case 7:
            switch (s.charAt(0)) {
               case 'e':
                  X = "entries";
                  id = 29;
                  break label87;
               case 'f':
                  X = "forEach";
                  id = 19;
                  break label87;
               case 'i':
                  X = "indexOf";
                  id = 15;
                  break label87;
               case 'r':
                  X = "reverse";
                  id = 6;
                  break label87;
               case 'u':
                  X = "unshift";
                  id = 11;
               default:
                  break label87;
            }
         case 8:
            int cx = s.charAt(3);
            if (cx == 108) {
               X = "includes";
               id = 30;
            } else if (cx == 111) {
               X = "toSource";
               id = 4;
            } else if (cx == 116) {
               X = "toString";
               id = 2;
            }
            break;
         case 9:
            X = "findIndex";
            id = 23;
            break;
         case 10:
            X = "copyWithin";
            id = 31;
            break;
         case 11:
            int c = s.charAt(0);
            if (c == 99) {
               X = "constructor";
               id = 1;
            } else if (c == 108) {
               X = "lastIndexOf";
               id = 16;
            } else if (c == 114) {
               X = "reduceRight";
               id = 25;
            }
         case 12:
         case 13:
         default:
            break;
         case 14:
            X = "toLocaleString";
            id = 3;
      }

      if (X != null && X != s && !X.equals(s)) {
         id = 0;
      }

      return id;
   }

   public static final class ElementComparator implements Comparator<Object>, Serializable {
      private static final long serialVersionUID = -1189948017688708858L;
      private final Comparator<Object> child;

      public ElementComparator() {
         this.child = NativeArray.STRING_COMPARATOR;
      }

      public ElementComparator(Comparator<Object> c) {
         this.child = c;
      }

      @Override
      public int compare(Object x, Object y) {
         if (x == Undefined.instance) {
            if (y == Undefined.instance) {
               return 0;
            } else {
               return y == Scriptable.NOT_FOUND ? -1 : 1;
            }
         } else if (x == Scriptable.NOT_FOUND) {
            return y == Scriptable.NOT_FOUND ? 0 : 1;
         } else if (y == Scriptable.NOT_FOUND) {
            return -1;
         } else {
            return y == Undefined.instance ? -1 : this.child.compare(x, y);
         }
      }
   }

   public static final class StringLikeComparator implements Comparator<Object>, Serializable {
      private static final long serialVersionUID = 5299017659728190979L;

      @Override
      public int compare(Object x, Object y) {
         String a = ScriptRuntime.toString(x);
         String b = ScriptRuntime.toString(y);
         return a.compareTo(b);
      }
   }
}
