package org.mozilla.javascript;

import java.util.Iterator;

public class NativeMap extends IdScriptableObject {
   private static final long serialVersionUID = 1171922614280016891L;
   private static final Object MAP_TAG = "Map";
   static final String ITERATOR_TAG = "Map Iterator";
   private static final Object NULL_VALUE = new Object();
   private final Hashtable entries = new Hashtable();
   private boolean instanceOfMap = false;
   private static final int Id_constructor = 1;
   private static final int Id_set = 2;
   private static final int Id_get = 3;
   private static final int Id_delete = 4;
   private static final int Id_has = 5;
   private static final int Id_clear = 6;
   private static final int Id_keys = 7;
   private static final int Id_values = 8;
   private static final int Id_entries = 9;
   private static final int Id_forEach = 10;
   private static final int SymbolId_getSize = 11;
   private static final int SymbolId_toStringTag = 12;
   private static final int MAX_PROTOTYPE_ID = 12;

   static void init(Context cx, Scriptable scope, boolean sealed) {
      NativeMap obj = new NativeMap();
      obj.exportAsJSClass(12, scope, false);
      ScriptableObject desc = (ScriptableObject)cx.newObject(scope);
      desc.put("enumerable", desc, Boolean.FALSE);
      desc.put("configurable", desc, Boolean.TRUE);
      desc.put("get", desc, obj.get(NativeSet.GETSIZE, obj));
      obj.defineOwnProperty(cx, "size", desc);
      if (sealed) {
         obj.sealObject();
      }
   }

   @Override
   public String getClassName() {
      return "Map";
   }

   @Override
   public Object execIdCall(IdFunctionObject f, Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      if (!f.hasTag(MAP_TAG)) {
         return super.execIdCall(f, cx, scope, thisObj, args);
      }

      int id = f.methodId();
      switch (id) {
         case 1:
            if (thisObj == null) {
               NativeMap nm = new NativeMap();
               nm.instanceOfMap = true;
               if (args.length > 0) {
                  loadFromIterable(cx, scope, nm, args[0]);
               }

               return nm;
            }

            throw ScriptRuntime.typeError1("msg.no.new", "Map");
         case 2:
            return realThis(thisObj, f).js_set(args.length > 0 ? args[0] : Undefined.instance, args.length > 1 ? args[1] : Undefined.instance);
         case 3:
            return realThis(thisObj, f).js_get(args.length > 0 ? args[0] : Undefined.instance);
         case 4:
            return realThis(thisObj, f).js_delete(args.length > 0 ? args[0] : Undefined.instance);
         case 5:
            return realThis(thisObj, f).js_has(args.length > 0 ? args[0] : Undefined.instance);
         case 6:
            return realThis(thisObj, f).js_clear();
         case 7:
            return realThis(thisObj, f).js_iterator(scope, NativeCollectionIterator.Type.KEYS);
         case 8:
            return realThis(thisObj, f).js_iterator(scope, NativeCollectionIterator.Type.VALUES);
         case 9:
            return realThis(thisObj, f).js_iterator(scope, NativeCollectionIterator.Type.BOTH);
         case 10:
            return realThis(thisObj, f).js_forEach(cx, scope, args.length > 0 ? args[0] : Undefined.instance, args.length > 1 ? args[1] : Undefined.instance);
         case 11:
            return realThis(thisObj, f).js_getSize();
         default:
            throw new IllegalArgumentException("Map.prototype has no method: " + f.getFunctionName());
      }
   }

   private Object js_set(Object k, Object v) {
      Object value = v == null ? NULL_VALUE : v;
      Object key = k;
      if (key instanceof Number && ((Number)key).doubleValue() == ScriptRuntime.negativeZero) {
         key = ScriptRuntime.zeroObj;
      }

      this.entries.put(key, value);
      return this;
   }

   private Object js_delete(Object arg) {
      Object e = this.entries.delete(arg);
      return e != null;
   }

   private Object js_get(Object arg) {
      Object val = this.entries.get(arg);
      if (val == null) {
         return Undefined.instance;
      } else {
         return val == NULL_VALUE ? null : val;
      }
   }

   private Object js_has(Object arg) {
      return this.entries.has(arg);
   }

   private Object js_getSize() {
      return this.entries.size();
   }

   private Object js_iterator(Scriptable scope, NativeCollectionIterator.Type type) {
      return new NativeCollectionIterator(scope, "Map Iterator", type, this.entries.iterator());
   }

   private Object js_clear() {
      this.entries.clear();
      return Undefined.instance;
   }

   private Object js_forEach(Context cx, Scriptable scope, Object arg1, Object arg2) {
      if (!(arg1 instanceof Callable)) {
         throw ScriptRuntime.typeError2("msg.isnt.function", arg1, ScriptRuntime.typeof(arg1));
      }

      Callable f = (Callable)arg1;
      boolean isStrict = cx.isStrictMode();
      Iterator<Hashtable.Entry> i = this.entries.iterator();

      while (i.hasNext()) {
         Scriptable thisObj = ScriptRuntime.toObjectOrNull(cx, arg2, scope);
         if (thisObj == null && !isStrict) {
            thisObj = scope;
         }

         if (thisObj == null) {
            thisObj = Undefined.SCRIPTABLE_UNDEFINED;
         }

         Hashtable.Entry e = i.next();
         Object val = e.value;
         if (val == NULL_VALUE) {
            val = null;
         }

         f.call(cx, scope, thisObj, new Object[]{val, e.key, this});
      }

      return Undefined.instance;
   }

   static void loadFromIterable(Context cx, Scriptable scope, ScriptableObject map, Object arg1) {
      if (arg1 != null && !Undefined.instance.equals(arg1)) {
         Object ito = ScriptRuntime.callIterator(arg1, cx, scope);
         if (!Undefined.instance.equals(ito)) {
            ScriptableObject dummy = ensureScriptableObject(cx.newObject(scope, map.getClassName()));
            Callable set = ScriptRuntime.getPropFunctionAndThis(dummy.getPrototype(), "set", cx, scope);
            ScriptRuntime.lastStoredScriptable(cx);

            try (IteratorLikeIterable it = new IteratorLikeIterable(cx, scope, ito)) {
               for (Object val : it) {
                  Scriptable sVal = ScriptableObject.ensureScriptable(val);
                  if (sVal instanceof Symbol) {
                     throw ScriptRuntime.typeError1("msg.arg.not.object", ScriptRuntime.typeof(sVal));
                  }

                  Object finalKey = sVal.get(0, sVal);
                  if (finalKey == NOT_FOUND) {
                     finalKey = Undefined.instance;
                  }

                  Object finalVal = sVal.get(1, sVal);
                  if (finalVal == NOT_FOUND) {
                     finalVal = Undefined.instance;
                  }

                  set.call(cx, scope, map, new Object[]{finalKey, finalVal});
               }
            }
         }
      }
   }

   private static NativeMap realThis(Scriptable thisObj, IdFunctionObject f) {
      if (thisObj == null) {
         throw incompatibleCallError(f);
      }

      try {
         NativeMap nm = (NativeMap)thisObj;
         if (!nm.instanceOfMap) {
            throw incompatibleCallError(f);
         } else {
            return nm;
         }
      } catch (ClassCastException cce) {
         throw incompatibleCallError(f);
      }
   }

   @Override
   protected void initPrototypeId(int id) {
      switch (id) {
         case 11:
            this.initPrototypeMethod(MAP_TAG, id, NativeSet.GETSIZE, "get size", 0);
            return;
         case 12:
            this.initPrototypeValue(12, SymbolKey.TO_STRING_TAG, this.getClassName(), 3);
            return;
         default:
            String fnName = null;
            String s;
            int arity;
            switch (id) {
               case 1:
                  arity = 0;
                  s = "constructor";
                  break;
               case 2:
                  arity = 2;
                  s = "set";
                  break;
               case 3:
                  arity = 1;
                  s = "get";
                  break;
               case 4:
                  arity = 1;
                  s = "delete";
                  break;
               case 5:
                  arity = 1;
                  s = "has";
                  break;
               case 6:
                  arity = 0;
                  s = "clear";
                  break;
               case 7:
                  arity = 0;
                  s = "keys";
                  break;
               case 8:
                  arity = 0;
                  s = "values";
                  break;
               case 9:
                  arity = 0;
                  s = "entries";
                  break;
               case 10:
                  arity = 1;
                  s = "forEach";
                  break;
               default:
                  throw new IllegalArgumentException(String.valueOf(id));
            }

            this.initPrototypeMethod(MAP_TAG, id, s, fnName, arity);
      }
   }

   @Override
   protected int findPrototypeId(Symbol k) {
      if (NativeSet.GETSIZE.equals(k)) {
         return 11;
      } else if (SymbolKey.ITERATOR.equals(k)) {
         return 9;
      } else {
         return SymbolKey.TO_STRING_TAG.equals(k) ? 12 : 0;
      }
   }

   @Override
   protected int findPrototypeId(String s) {
      int id = 0;
      String X = null;
      switch (s.length()) {
         case 3:
            int cxx = s.charAt(0);
            if (cxx == 103) {
               if (s.charAt(2) == 't' && s.charAt(1) == 'e') {
                  int idx = 3;
                  return idx;
               }
            } else if (cxx == 104) {
               if (s.charAt(2) == 's' && s.charAt(1) == 'a') {
                  int idx = 5;
                  return idx;
               }
            } else if (cxx == 115 && s.charAt(2) == 't' && s.charAt(1) == 'e') {
               int idx = 2;
               return idx;
            }
            break;
         case 4:
            X = "keys";
            id = 7;
            break;
         case 5:
            X = "clear";
            id = 6;
            break;
         case 6:
            int cx = s.charAt(0);
            if (cx == 100) {
               X = "delete";
               id = 4;
            } else if (cx == 118) {
               X = "values";
               id = 8;
            }
            break;
         case 7:
            int c = s.charAt(0);
            if (c == 101) {
               X = "entries";
               id = 9;
            } else if (c == 102) {
               X = "forEach";
               id = 10;
            }
         case 8:
         case 9:
         case 10:
         default:
            break;
         case 11:
            X = "constructor";
            id = 1;
      }

      if (X != null && X != s && !X.equals(s)) {
         id = 0;
      }

      return id;
   }
}
