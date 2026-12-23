package org.mozilla.javascript;

import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Map.Entry;

public class NativeObject extends IdScriptableObject implements Map {
   private static final long serialVersionUID = -6345305608474346996L;
   private static final Object OBJECT_TAG = "Object";
   private static final int ConstructorId_getPrototypeOf = -1;
   private static final int ConstructorId_keys = -2;
   private static final int ConstructorId_getOwnPropertyNames = -3;
   private static final int ConstructorId_getOwnPropertyDescriptor = -4;
   private static final int ConstructorId_defineProperty = -5;
   private static final int ConstructorId_isExtensible = -6;
   private static final int ConstructorId_preventExtensions = -7;
   private static final int ConstructorId_defineProperties = -8;
   private static final int ConstructorId_create = -9;
   private static final int ConstructorId_isSealed = -10;
   private static final int ConstructorId_isFrozen = -11;
   private static final int ConstructorId_seal = -12;
   private static final int ConstructorId_freeze = -13;
   private static final int ConstructorId_getOwnPropertySymbols = -14;
   private static final int ConstructorId_assign = -15;
   private static final int ConstructorId_is = -16;
   private static final int ConstructorId_setPrototypeOf = -17;
   private static final int Id_constructor = 1;
   private static final int Id_toString = 2;
   private static final int Id_toLocaleString = 3;
   private static final int Id_valueOf = 4;
   private static final int Id_hasOwnProperty = 5;
   private static final int Id_propertyIsEnumerable = 6;
   private static final int Id_isPrototypeOf = 7;
   private static final int Id_toSource = 8;
   private static final int Id___defineGetter__ = 9;
   private static final int Id___defineSetter__ = 10;
   private static final int Id___lookupGetter__ = 11;
   private static final int Id___lookupSetter__ = 12;
   private static final int MAX_PROTOTYPE_ID = 12;

   static void init(Scriptable scope, boolean sealed) {
      NativeObject obj = new NativeObject();
      obj.exportAsJSClass(12, scope, sealed);
   }

   @Override
   public String getClassName() {
      return "Object";
   }

   @Override
   public String toString() {
      return ScriptRuntime.defaultObjectToString(this);
   }

   @Override
   protected void fillConstructorProperties(IdFunctionObject ctor) {
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -1, "getPrototypeOf", 1);
      if (Context.getCurrentContext().version >= 200) {
         this.addIdFunctionProperty(ctor, OBJECT_TAG, -17, "setPrototypeOf", 2);
      }

      this.addIdFunctionProperty(ctor, OBJECT_TAG, -2, "keys", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -3, "getOwnPropertyNames", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -14, "getOwnPropertySymbols", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -4, "getOwnPropertyDescriptor", 2);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -5, "defineProperty", 3);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -6, "isExtensible", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -7, "preventExtensions", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -8, "defineProperties", 2);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -9, "create", 2);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -10, "isSealed", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -11, "isFrozen", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -12, "seal", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -13, "freeze", 1);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -15, "assign", 2);
      this.addIdFunctionProperty(ctor, OBJECT_TAG, -16, "is", 2);
      super.fillConstructorProperties(ctor);
   }

   @Override
   protected void initPrototypeId(int id) {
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
            s = "valueOf";
            break;
         case 5:
            arity = 1;
            s = "hasOwnProperty";
            break;
         case 6:
            arity = 1;
            s = "propertyIsEnumerable";
            break;
         case 7:
            arity = 1;
            s = "isPrototypeOf";
            break;
         case 8:
            arity = 0;
            s = "toSource";
            break;
         case 9:
            arity = 2;
            s = "__defineGetter__";
            break;
         case 10:
            arity = 2;
            s = "__defineSetter__";
            break;
         case 11:
            arity = 1;
            s = "__lookupGetter__";
            break;
         case 12:
            arity = 1;
            s = "__lookupSetter__";
            break;
         default:
            throw new IllegalArgumentException(String.valueOf(id));
      }

      this.initPrototypeMethod(OBJECT_TAG, id, s, arity);
   }

   @Override
   public Object execIdCall(IdFunctionObject f, Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
      if (!f.hasTag(OBJECT_TAG)) {
         return super.execIdCall(f, cx, scope, thisObj, args);
      }

      int id = f.methodId();
      switch (id) {
         case -17:
            if (args.length < 2) {
               throw ScriptRuntime.typeError1("msg.incompat.call", "setPrototypeOf");
            } else {
               Scriptable proto = args[1] == null ? null : ensureScriptable(args[1]);
               if (proto instanceof Symbol) {
                  throw ScriptRuntime.typeError1("msg.arg.not.object", ScriptRuntime.typeof(proto));
               } else {
                  Object arg0 = args[0];
                  if (cx.getLanguageVersion() >= 200) {
                     ScriptRuntimeES6.requireObjectCoercible(cx, arg0, f);
                  }

                  if (!(arg0 instanceof ScriptableObject)) {
                     return arg0;
                  } else {
                     ScriptableObject objx = (ScriptableObject)arg0;
                     if (!objx.isExtensible()) {
                        throw ScriptRuntime.typeError0("msg.not.extensible");
                     } else {
                        for (Scriptable prototypeProto = proto; prototypeProto != null; prototypeProto = prototypeProto.getPrototype()) {
                           if (prototypeProto == objx) {
                              throw ScriptRuntime.typeError1("msg.object.cyclic.prototype", objx.getClass().getSimpleName());
                           }
                        }

                        objx.setPrototype(proto);
                        return objx;
                     }
                  }
               }
            }
         case -16:
            Object a1 = args.length < 1 ? Undefined.instance : args[0];
            Object a2 = args.length < 2 ? Undefined.instance : args[1];
            return ScriptRuntime.wrapBoolean(ScriptRuntime.same(a1, a2));
         case -15:
            if (args.length < 1) {
               throw ScriptRuntime.typeError1("msg.incompat.call", "assign");
            }

            Scriptable targetObj = ScriptRuntime.toObject(cx, thisObj, args[0]);
            int i = 1;

            for (; i < args.length; i++) {
               if (args[i] != null && !Undefined.isUndefined(args[i])) {
                  Scriptable sourceObj = ScriptRuntime.toObject(cx, thisObj, args[i]);
                  Object[] ids = sourceObj.getIds();

                  for (Object key : ids) {
                     if (key instanceof String) {
                        Object val = sourceObj.get((String)key, sourceObj);
                        if (val != Scriptable.NOT_FOUND && !Undefined.isUndefined(val)) {
                           targetObj.put((String)key, targetObj, val);
                        }
                     } else if (key instanceof Number) {
                        int ii = ScriptRuntime.toInt32(key);
                        Object val = sourceObj.get(ii, sourceObj);
                        if (val != Scriptable.NOT_FOUND && !Undefined.isUndefined(val)) {
                           targetObj.put(ii, targetObj, val);
                        }
                     }
                  }
               }
            }

            return targetObj;
         case -14: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            Scriptable s = getCompatibleObject(cx, scope, arg);
            ScriptableObject obj = ensureScriptableObject(s);
            Object[] ids = obj.getIds(true, true);
            ArrayList<Object> syms = new ArrayList<>();

            for (int i = 0; i < ids.length; i++) {
               if (ids[i] instanceof Symbol) {
                  syms.add(ids[i]);
               }
            }

            return cx.newArray(scope, syms.toArray());
         }
         case -13: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            if (cx.getLanguageVersion() >= 200 && !(arg instanceof ScriptableObject)) {
               return arg;
            }

            ScriptableObject obj = ensureScriptableObject(arg);

            for (Object name : obj.getIds(true, true)) {
               ScriptableObject descx = obj.getOwnPropertyDescriptor(cx, name);
               if (this.isDataDescriptor(descx) && Boolean.TRUE.equals(descx.get("writable"))) {
                  descx.put("writable", descx, Boolean.FALSE);
               }

               if (Boolean.TRUE.equals(descx.get("configurable"))) {
                  descx.put("configurable", descx, Boolean.FALSE);
               }

               obj.defineOwnProperty(cx, name, descx, false);
            }

            obj.preventExtensions();
            return obj;
         }
         case -12: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            if (cx.getLanguageVersion() >= 200 && !(arg instanceof ScriptableObject)) {
               return arg;
            }

            ScriptableObject obj = ensureScriptableObject(arg);

            for (Object name : obj.getAllIds()) {
               ScriptableObject descx = obj.getOwnPropertyDescriptor(cx, name);
               if (Boolean.TRUE.equals(descx.get("configurable"))) {
                  descx.put("configurable", descx, Boolean.FALSE);
                  obj.defineOwnProperty(cx, name, descx, false);
               }
            }

            obj.preventExtensions();
            return obj;
         }
         case -11: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            if (cx.getLanguageVersion() >= 200 && !(arg instanceof ScriptableObject)) {
               return Boolean.TRUE;
            } else {
               ScriptableObject objx = ensureScriptableObject(arg);
               if (objx.isExtensible()) {
                  return Boolean.FALSE;
               } else {
                  for (Object namex : objx.getAllIds()) {
                     ScriptableObject descx = objx.getOwnPropertyDescriptor(cx, namex);
                     if (Boolean.TRUE.equals(descx.get("configurable"))) {
                        return Boolean.FALSE;
                     }

                     if (this.isDataDescriptor(descx) && Boolean.TRUE.equals(descx.get("writable"))) {
                        return Boolean.FALSE;
                     }
                  }

                  return Boolean.TRUE;
               }
            }
         }
         case -10: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            if (cx.getLanguageVersion() >= 200 && !(arg instanceof ScriptableObject)) {
               return Boolean.TRUE;
            } else {
               ScriptableObject objx = ensureScriptableObject(arg);
               if (objx.isExtensible()) {
                  return Boolean.FALSE;
               } else {
                  for (Object namex : objx.getAllIds()) {
                     Object configurable = objx.getOwnPropertyDescriptor(cx, namex).get("configurable");
                     if (Boolean.TRUE.equals(configurable)) {
                        return Boolean.FALSE;
                     }
                  }

                  return Boolean.TRUE;
               }
            }
         }
         case -9: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            Scriptable obj = arg == null ? null : ensureScriptable(arg);
            ScriptableObject newObject = new NativeObject();
            newObject.setParentScope(scope);
            newObject.setPrototype(obj);
            if (args.length > 1 && !Undefined.isUndefined(args[1])) {
               Scriptable propsx = Context.toObject(args[1], scope);
               newObject.defineOwnProperties(cx, ensureScriptableObject(propsx));
            }

            return newObject;
         }
         case -8: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            ScriptableObject obj = ensureScriptableObject(arg);
            Object propsObj = args.length < 2 ? Undefined.instance : args[1];
            Scriptable props = Context.toObject(propsObj, scope);
            obj.defineOwnProperties(cx, ensureScriptableObject(props));
            return obj;
         }
         case -7: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            if (cx.getLanguageVersion() >= 200 && !(arg instanceof ScriptableObject)) {
               return arg;
            }

            ScriptableObject obj = ensureScriptableObject(arg);
            obj.preventExtensions();
            return obj;
         }
         case -6: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            if (cx.getLanguageVersion() >= 200 && !(arg instanceof ScriptableObject)) {
               return Boolean.FALSE;
            }

            ScriptableObject obj = ensureScriptableObject(arg);
            return obj.isExtensible();
         }
         case -5: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            ScriptableObject obj = ensureScriptableObject(arg);
            Object name = args.length < 2 ? Undefined.instance : args[1];
            Object descArg = args.length < 3 ? Undefined.instance : args[2];
            ScriptableObject desc = ensureScriptableObject(descArg);
            obj.defineOwnProperty(cx, name, desc);
            return obj;
         }
         case -4: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            Scriptable s = getCompatibleObject(cx, scope, arg);
            ScriptableObject obj = ensureScriptableObject(s);
            Object nameArg = args.length < 2 ? Undefined.instance : args[1];
            Scriptable desc = obj.getOwnPropertyDescriptor(cx, nameArg);
            return desc == null ? Undefined.instance : desc;
         }
         case -3: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            Scriptable s = getCompatibleObject(cx, scope, arg);
            ScriptableObject obj = ensureScriptableObject(s);
            Object[] ids = obj.getIds(true, false);

            for (int i = 0; i < ids.length; i++) {
               ids[i] = ScriptRuntime.toString(ids[i]);
            }

            return cx.newArray(scope, ids);
         }
         case -2: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            Scriptable obj = getCompatibleObject(cx, scope, arg);
            Object[] ids = obj.getIds();

            for (int i = 0; i < ids.length; i++) {
               ids[i] = ScriptRuntime.toString(ids[i]);
            }

            return cx.newArray(scope, ids);
         }
         case -1: {
            Object arg = args.length < 1 ? Undefined.instance : args[0];
            Scriptable obj = getCompatibleObject(cx, scope, arg);
            return obj.getPrototype();
         }
         case 0:
         default:
            throw new IllegalArgumentException(String.valueOf(id));
         case 1:
            if (thisObj != null) {
               return f.construct(cx, scope, args);
            } else {
               if (args.length != 0 && args[0] != null && !Undefined.isUndefined(args[0])) {
                  return ScriptRuntime.toObject(cx, scope, args[0]);
               }

               return new NativeObject();
            }
         case 2:
            if (cx.hasFeature(4)) {
               String s = ScriptRuntime.defaultObjectToSource(cx, scope, thisObj, args);
               int L = s.length();
               if (L != 0 && s.charAt(0) == '(' && s.charAt(L - 1) == ')') {
                  s = s.substring(1, L - 1);
               }

               return s;
            }

            return ScriptRuntime.defaultObjectToString(thisObj);
         case 3:
            Object toString = ScriptableObject.getProperty(thisObj, "toString");
            if (!(toString instanceof Callable)) {
               throw ScriptRuntime.notFunctionError(toString);
            }

            Callable fun = (Callable)toString;
            return fun.call(cx, scope, thisObj, ScriptRuntime.emptyArgs);
         case 4:
            if (cx.getLanguageVersion() >= 180 && (thisObj == null || Undefined.isUndefined(thisObj))) {
               throw ScriptRuntime.typeError0("msg." + (thisObj == null ? "null" : "undef") + ".to.object");
            }

            return thisObj;
         case 5:
            if (cx.getLanguageVersion() < 180 || thisObj != null && !Undefined.isUndefined(thisObj)) {
               Object argx = args.length < 1 ? Undefined.instance : args[0];
               boolean result;
               if (argx instanceof Symbol) {
                  result = ensureSymbolScriptable(thisObj).has((Symbol)argx, thisObj);
               } else {
                  ScriptRuntime.StringIdOrIndex sx = ScriptRuntime.toStringIdOrIndex(cx, argx);
                  if (sx.stringId == null) {
                     result = thisObj.has(sx.index, thisObj);
                  } else {
                     result = thisObj.has(sx.stringId, thisObj);
                  }
               }

               return ScriptRuntime.wrapBoolean(result);
            }

            throw ScriptRuntime.typeError0("msg." + (thisObj == null ? "null" : "undef") + ".to.object");
         case 6:
            if (cx.getLanguageVersion() < 180 || thisObj != null && !Undefined.isUndefined(thisObj)) {
               Object argx = args.length < 1 ? Undefined.instance : args[0];
               boolean result;
               if (argx instanceof Symbol) {
                  result = ((SymbolScriptable)thisObj).has((Symbol)argx, thisObj);
                  if (result && thisObj instanceof ScriptableObject) {
                     ScriptableObject so = (ScriptableObject)thisObj;
                     int attrs = so.getAttributes((Symbol)argx);
                     result = (attrs & 2) == 0;
                  }
               } else {
                  ScriptRuntime.StringIdOrIndex sx = ScriptRuntime.toStringIdOrIndex(cx, argx);

                  try {
                     if (sx.stringId == null) {
                        result = thisObj.has(sx.index, thisObj);
                        if (result && thisObj instanceof ScriptableObject) {
                           ScriptableObject so = (ScriptableObject)thisObj;
                           int attrs = so.getAttributes(sx.index);
                           result = (attrs & 2) == 0;
                        }
                     } else {
                        result = thisObj.has(sx.stringId, thisObj);
                        if (result && thisObj instanceof ScriptableObject) {
                           ScriptableObject so = (ScriptableObject)thisObj;
                           int attrs = so.getAttributes(sx.stringId);
                           result = (attrs & 2) == 0;
                        }
                     }
                  } catch (EvaluatorException ee) {
                     if (!ee.getMessage()
                        .startsWith(ScriptRuntime.getMessage1("msg.prop.not.found", sx.stringId == null ? Integer.toString(sx.index) : sx.stringId))) {
                        throw ee;
                     }

                     result = false;
                  }
               }

               return ScriptRuntime.wrapBoolean(result);
            }

            throw ScriptRuntime.typeError0("msg." + (thisObj == null ? "null" : "undef") + ".to.object");
         case 7:
            if (cx.getLanguageVersion() < 180 || thisObj != null && !Undefined.isUndefined(thisObj)) {
               boolean result = false;
               if (args.length != 0 && args[0] instanceof Scriptable) {
                  Scriptable v = (Scriptable)args[0];

                  do {
                     v = v.getPrototype();
                     if (v == thisObj) {
                        result = true;
                        break;
                     }
                  } while (v != null);
               }

               return ScriptRuntime.wrapBoolean(result);
            }

            throw ScriptRuntime.typeError0("msg." + (thisObj == null ? "null" : "undef") + ".to.object");
         case 8:
            return ScriptRuntime.defaultObjectToSource(cx, scope, thisObj, args);
         case 9:
         case 10:
            if (args.length >= 2 && args[1] instanceof Callable) {
               if (!(thisObj instanceof ScriptableObject)) {
                  throw Context.reportRuntimeError2("msg.extend.scriptable", thisObj == null ? "null" : thisObj.getClass().getName(), String.valueOf(args[0]));
               }

               ScriptableObject so = (ScriptableObject)thisObj;
               ScriptRuntime.StringIdOrIndex s = ScriptRuntime.toStringIdOrIndex(cx, args[0]);
               int index = s.stringId != null ? 0 : s.index;
               Callable getterOrSetter = (Callable)args[1];
               boolean isSetter = id == 10;
               so.setGetterOrSetter(s.stringId, index, getterOrSetter, isSetter);
               if (so instanceof NativeArray) {
                  ((NativeArray)so).setDenseOnly(false);
               }

               return Undefined.instance;
            }

            Object badArg = args.length >= 2 ? args[1] : Undefined.instance;
            throw ScriptRuntime.notFunctionError(badArg);
         case 11:
         case 12:
            if (args.length >= 1 && thisObj instanceof ScriptableObject) {
               ScriptableObject so = (ScriptableObject)thisObj;
               ScriptRuntime.StringIdOrIndex sx = ScriptRuntime.toStringIdOrIndex(cx, args[0]);
               int index = sx.stringId != null ? 0 : sx.index;
               boolean isSetter = id == 12;

               Object gs;
               while (true) {
                  gs = so.getGetterOrSetter(sx.stringId, index, isSetter);
                  if (gs != null) {
                     break;
                  }

                  Scriptable v = so.getPrototype();
                  if (v == null || !(v instanceof ScriptableObject)) {
                     break;
                  }

                  so = (ScriptableObject)v;
               }

               return gs != null ? gs : Undefined.instance;
            } else {
               return Undefined.instance;
            }
      }
   }

   private static Scriptable getCompatibleObject(Context cx, Scriptable scope, Object arg) {
      if (cx.getLanguageVersion() >= 200) {
         Scriptable s = ScriptRuntime.toObject(cx, scope, arg);
         return ensureScriptable(s);
      } else {
         return ensureScriptable(arg);
      }
   }

   @Override
   public boolean containsKey(Object key) {
      if (key instanceof String) {
         return this.has((String)key, this);
      } else {
         return key instanceof Number ? this.has(((Number)key).intValue(), this) : false;
      }
   }

   @Override
   public boolean containsValue(Object value) {
      for (Object obj : this.values()) {
         if (value == obj || value != null && value.equals(obj)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public Object remove(Object key) {
      Object value = this.get(key);
      if (key instanceof String) {
         this.delete((String)key);
      } else if (key instanceof Number) {
         this.delete(((Number)key).intValue());
      }

      return value;
   }

   @Override
   public Set<Object> keySet() {
      return new NativeObject.KeySet();
   }

   @Override
   public Collection<Object> values() {
      return new NativeObject.ValueCollection();
   }

   @Override
   public Set<Entry<Object, Object>> entrySet() {
      return new NativeObject.EntrySet();
   }

   @Override
   public Object put(Object key, Object value) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void putAll(Map m) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void clear() {
      throw new UnsupportedOperationException();
   }

   @Override
   protected int findPrototypeId(String s) {
      int id = 0;
      String X = null;
      switch (s.length()) {
         case 7:
            X = "valueOf";
            id = 4;
            break;
         case 8:
            int cxx = s.charAt(3);
            if (cxx == 111) {
               X = "toSource";
               id = 8;
            } else if (cxx == 116) {
               X = "toString";
               id = 2;
            }
         case 9:
         case 10:
         case 12:
         case 15:
         case 17:
         case 18:
         case 19:
         default:
            break;
         case 11:
            X = "constructor";
            id = 1;
            break;
         case 13:
            X = "isPrototypeOf";
            id = 7;
            break;
         case 14:
            int cx = s.charAt(0);
            if (cx == 104) {
               X = "hasOwnProperty";
               id = 5;
            } else if (cx == 116) {
               X = "toLocaleString";
               id = 3;
            }
            break;
         case 16:
            int c = s.charAt(2);
            if (c == 100) {
               int var5 = s.charAt(8);
               if (var5 == 'G') {
                  X = "__defineGetter__";
                  id = 9;
               } else if (var5 == 'S') {
                  X = "__defineSetter__";
                  id = 10;
               }
            } else if (c == 108) {
               int var6 = s.charAt(8);
               if (var6 == 'G') {
                  X = "__lookupGetter__";
                  id = 11;
               } else if (var6 == 'S') {
                  X = "__lookupSetter__";
                  id = 12;
               }
            }
            break;
         case 20:
            X = "propertyIsEnumerable";
            id = 6;
      }

      if (X != null && X != s && !X.equals(s)) {
         id = 0;
      }

      return id;
   }

   class EntrySet extends AbstractSet<Entry<Object, Object>> {
      @Override
      public Iterator<Entry<Object, Object>> iterator() {
         return new Iterator<Entry<Object, Object>>() {
            Object[] ids = NativeObject.this.getIds();
            Object key = null;
            int index = 0;

            @Override
            public boolean hasNext() {
               return this.index < this.ids.length;
            }

            public Entry<Object, Object> next() {
               final Object ekey = this.key = this.ids[this.index++];
               final Object value = NativeObject.this.get(this.key);
               return new Entry<Object, Object>() {
                  @Override
                  public Object getKey() {
                     return ekey;
                  }

                  @Override
                  public Object getValue() {
                     return value;
                  }

                  @Override
                  public Object setValue(Object valuex) {
                     throw new UnsupportedOperationException();
                  }

                  @Override
                  public boolean equals(Object other) {
                     if (!(other instanceof Entry)) {
                        return false;
                     }

                     Entry<?, ?> e = (Entry<?, ?>)other;
                     return (ekey == null ? e.getKey() == null : ekey.equals(e.getKey()))
                        && (value == null ? e.getValue() == null : value.equals(e.getValue()));
                  }

                  @Override
                  public int hashCode() {
                     return (ekey == null ? 0 : ekey.hashCode()) ^ (value == null ? 0 : value.hashCode());
                  }

                  @Override
                  public String toString() {
                     return ekey + "=" + value;
                  }
               };
            }

            @Override
            public void remove() {
               if (this.key == null) {
                  throw new IllegalStateException();
               }

               NativeObject.this.remove(this.key);
               this.key = null;
            }
         };
      }

      @Override
      public int size() {
         return NativeObject.this.size();
      }
   }

   class KeySet extends AbstractSet<Object> {
      @Override
      public boolean contains(Object key) {
         return NativeObject.this.containsKey(key);
      }

      @Override
      public Iterator<Object> iterator() {
         return new Iterator<Object>() {
            Object[] ids = NativeObject.this.getIds();
            Object key;
            int index = 0;

            @Override
            public boolean hasNext() {
               return this.index < this.ids.length;
            }

            @Override
            public Object next() {
               try {
                  return this.key = this.ids[this.index++];
               } catch (ArrayIndexOutOfBoundsException e) {
                  this.key = null;
                  throw new NoSuchElementException();
               }
            }

            @Override
            public void remove() {
               if (this.key == null) {
                  throw new IllegalStateException();
               }

               NativeObject.this.remove(this.key);
               this.key = null;
            }
         };
      }

      @Override
      public int size() {
         return NativeObject.this.size();
      }
   }

   class ValueCollection extends AbstractCollection<Object> {
      @Override
      public Iterator<Object> iterator() {
         return new Iterator<Object>() {
            Object[] ids = NativeObject.this.getIds();
            Object key;
            int index = 0;

            @Override
            public boolean hasNext() {
               return this.index < this.ids.length;
            }

            @Override
            public Object next() {
               return NativeObject.this.get(this.key = this.ids[this.index++]);
            }

            @Override
            public void remove() {
               if (this.key == null) {
                  throw new IllegalStateException();
               }

               NativeObject.this.remove(this.key);
               this.key = null;
            }
         };
      }

      @Override
      public int size() {
         return NativeObject.this.size();
      }
   }
}
