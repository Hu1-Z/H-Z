package org.mozilla.javascript;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.annotation.Annotation;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.mozilla.javascript.annotations.JSConstructor;
import org.mozilla.javascript.annotations.JSFunction;
import org.mozilla.javascript.annotations.JSGetter;
import org.mozilla.javascript.annotations.JSSetter;
import org.mozilla.javascript.annotations.JSStaticFunction;
import org.mozilla.javascript.debug.DebuggableObject;

public abstract class ScriptableObject implements Scriptable, SymbolScriptable, Serializable, DebuggableObject, ConstProperties {
   private static final long serialVersionUID = 2829861078851942586L;
   public static final int EMPTY = 0;
   public static final int READONLY = 1;
   public static final int DONTENUM = 2;
   public static final int PERMANENT = 4;
   public static final int UNINITIALIZED_CONST = 8;
   public static final int CONST = 13;
   private Scriptable prototypeObject;
   private Scriptable parentScopeObject;
   private transient SlotMapContainer slotMap;
   private transient ExternalArrayData externalData;
   private volatile Map<Object, Object> associatedValues;
   private boolean isExtensible = true;
   private boolean isSealed = false;
   private static final Method GET_ARRAY_LENGTH;
   private static final Comparator<Object> KEY_COMPARATOR;

   protected static ScriptableObject buildDataDescriptor(Scriptable scope, Object value, int attributes) {
      ScriptableObject desc = new NativeObject();
      ScriptRuntime.setBuiltinProtoAndParent(desc, scope, TopLevel.Builtins.Object);
      desc.defineProperty("value", value, 0);
      desc.defineProperty("writable", (attributes & 1) == 0, 0);
      desc.defineProperty("enumerable", (attributes & 2) == 0, 0);
      desc.defineProperty("configurable", (attributes & 4) == 0, 0);
      return desc;
   }

   static void checkValidAttributes(int attributes) {
      int mask = 15;
      if ((attributes & -16) != 0) {
         throw new IllegalArgumentException(String.valueOf(attributes));
      }
   }

   private static SlotMapContainer createSlotMap(int initialSize) {
      Context cx = Context.getCurrentContext();
      return cx != null && cx.hasFeature(17) ? new ThreadSafeSlotMapContainer(initialSize) : new SlotMapContainer(initialSize);
   }

   public ScriptableObject() {
      this.slotMap = createSlotMap(0);
   }

   public ScriptableObject(Scriptable scope, Scriptable prototype) {
      if (scope == null) {
         throw new IllegalArgumentException();
      }

      this.parentScopeObject = scope;
      this.prototypeObject = prototype;
      this.slotMap = createSlotMap(0);
   }

   public String getTypeOf() {
      return this.avoidObjectDetection() ? "undefined" : "object";
   }

   @Override
   public abstract String getClassName();

   @Override
   public boolean has(String name, Scriptable start) {
      return null != this.slotMap.query(name, 0);
   }

   @Override
   public boolean has(int index, Scriptable start) {
      return this.externalData != null ? index < this.externalData.getArrayLength() : null != this.slotMap.query(null, index);
   }

   @Override
   public boolean has(Symbol key, Scriptable start) {
      return null != this.slotMap.query(key, 0);
   }

   @Override
   public Object get(String name, Scriptable start) {
      ScriptableObject.Slot slot = this.slotMap.query(name, 0);
      return slot == null ? Scriptable.NOT_FOUND : slot.getValue(start);
   }

   @Override
   public Object get(int index, Scriptable start) {
      if (this.externalData != null) {
         return index < this.externalData.getArrayLength() ? this.externalData.getArrayElement(index) : Scriptable.NOT_FOUND;
      }

      ScriptableObject.Slot slot = this.slotMap.query(null, index);
      return slot == null ? Scriptable.NOT_FOUND : slot.getValue(start);
   }

   @Override
   public Object get(Symbol key, Scriptable start) {
      ScriptableObject.Slot slot = this.slotMap.query(key, 0);
      return slot == null ? Scriptable.NOT_FOUND : slot.getValue(start);
   }

   @Override
   public void put(String name, Scriptable start, Object value) {
      if (!this.putImpl(name, 0, start, value)) {
         if (start == this) {
            throw Kit.codeBug();
         }

         start.put(name, start, value);
      }
   }

   @Override
   public void put(int index, Scriptable start, Object value) {
      if (this.externalData != null) {
         if (index < this.externalData.getArrayLength()) {
            this.externalData.setArrayElement(index, value);
         } else {
            throw new JavaScriptException(
               ScriptRuntime.newNativeError(
                  Context.getCurrentContext(), this, TopLevel.NativeErrors.RangeError, new Object[]{"External array index out of bounds "}
               ),
               null,
               0
            );
         }
      } else if (!this.putImpl(null, index, start, value)) {
         if (start == this) {
            throw Kit.codeBug();
         }

         start.put(index, start, value);
      }
   }

   @Override
   public void put(Symbol key, Scriptable start, Object value) {
      if (!this.putImpl(key, 0, start, value)) {
         if (start == this) {
            throw Kit.codeBug();
         }

         ensureSymbolScriptable(start).put(key, start, value);
      }
   }

   @Override
   public void delete(String name) {
      this.checkNotSealed(name, 0);
      this.slotMap.remove(name, 0);
   }

   @Override
   public void delete(int index) {
      this.checkNotSealed(null, index);
      this.slotMap.remove(null, index);
   }

   @Override
   public void delete(Symbol key) {
      this.checkNotSealed(key, 0);
      this.slotMap.remove(key, 0);
   }

   @Override
   public void putConst(String name, Scriptable start, Object value) {
      if (!this.putConstImpl(name, 0, start, value, 1)) {
         if (start == this) {
            throw Kit.codeBug();
         }

         if (start instanceof ConstProperties) {
            ((ConstProperties)start).putConst(name, start, value);
         } else {
            start.put(name, start, value);
         }
      }
   }

   @Override
   public void defineConst(String name, Scriptable start) {
      if (!this.putConstImpl(name, 0, start, Undefined.instance, 8)) {
         if (start == this) {
            throw Kit.codeBug();
         }

         if (start instanceof ConstProperties) {
            ((ConstProperties)start).defineConst(name, start);
         }
      }
   }

   @Override
   public boolean isConst(String name) {
      ScriptableObject.Slot slot = this.slotMap.query(name, 0);
      return slot == null ? false : (slot.getAttributes() & 5) == 5;
   }

   @Deprecated
   public final int getAttributes(String name, Scriptable start) {
      return this.getAttributes(name);
   }

   @Deprecated
   public final int getAttributes(int index, Scriptable start) {
      return this.getAttributes(index);
   }

   @Deprecated
   public final void setAttributes(String name, Scriptable start, int attributes) {
      this.setAttributes(name, attributes);
   }

   @Deprecated
   public void setAttributes(int index, Scriptable start, int attributes) {
      this.setAttributes(index, attributes);
   }

   public int getAttributes(String name) {
      return this.findAttributeSlot(name, 0, ScriptableObject.SlotAccess.QUERY).getAttributes();
   }

   public int getAttributes(int index) {
      return this.findAttributeSlot(null, index, ScriptableObject.SlotAccess.QUERY).getAttributes();
   }

   public int getAttributes(Symbol sym) {
      return this.findAttributeSlot(sym, ScriptableObject.SlotAccess.QUERY).getAttributes();
   }

   public void setAttributes(String name, int attributes) {
      this.checkNotSealed(name, 0);
      this.findAttributeSlot(name, 0, ScriptableObject.SlotAccess.MODIFY).setAttributes(attributes);
   }

   public void setAttributes(int index, int attributes) {
      this.checkNotSealed(null, index);
      this.findAttributeSlot(null, index, ScriptableObject.SlotAccess.MODIFY).setAttributes(attributes);
   }

   public void setAttributes(Symbol key, int attributes) {
      this.checkNotSealed(key, 0);
      this.findAttributeSlot(key, ScriptableObject.SlotAccess.MODIFY).setAttributes(attributes);
   }

   public void setGetterOrSetter(String name, int index, Callable getterOrSetter, boolean isSetter) {
      this.setGetterOrSetter(name, index, getterOrSetter, isSetter, false);
   }

   private void setGetterOrSetter(String name, int index, Callable getterOrSetter, boolean isSetter, boolean force) {
      if (name != null && index != 0) {
         throw new IllegalArgumentException(name);
      }

      if (!force) {
         this.checkNotSealed(name, index);
      }

      ScriptableObject.GetterSlot gslot;
      if (this.isExtensible()) {
         gslot = (ScriptableObject.GetterSlot)this.slotMap.get(name, index, ScriptableObject.SlotAccess.MODIFY_GETTER_SETTER);
      } else {
         ScriptableObject.Slot slot = this.slotMap.query(name, index);
         if (!(slot instanceof ScriptableObject.GetterSlot)) {
            return;
         }

         gslot = (ScriptableObject.GetterSlot)slot;
      }

      if (!force) {
         int attributes = gslot.getAttributes();
         if ((attributes & 1) != 0) {
            throw Context.reportRuntimeError1("msg.modify.readonly", name);
         }
      }

      if (isSetter) {
         gslot.setter = getterOrSetter;
      } else {
         gslot.getter = getterOrSetter;
      }

      gslot.value = Undefined.instance;
   }

   public Object getGetterOrSetter(String name, int index, boolean isSetter) {
      if (name != null && index != 0) {
         throw new IllegalArgumentException(name);
      } else {
         ScriptableObject.Slot slot = this.slotMap.query(name, index);
         if (slot == null) {
            return null;
         } else if (slot instanceof ScriptableObject.GetterSlot) {
            ScriptableObject.GetterSlot gslot = (ScriptableObject.GetterSlot)slot;
            Object result = isSetter ? gslot.setter : gslot.getter;
            return result != null ? result : Undefined.instance;
         } else {
            return Undefined.instance;
         }
      }
   }

   protected boolean isGetterOrSetter(String name, int index, boolean setter) {
      ScriptableObject.Slot slot = this.slotMap.query(name, index);
      if (slot instanceof ScriptableObject.GetterSlot) {
         if (setter && ((ScriptableObject.GetterSlot)slot).setter != null) {
            return true;
         }

         if (!setter && ((ScriptableObject.GetterSlot)slot).getter != null) {
            return true;
         }
      }

      return false;
   }

   void addLazilyInitializedValue(String name, int index, LazilyLoadedCtor init, int attributes) {
      if (name != null && index != 0) {
         throw new IllegalArgumentException(name);
      }

      this.checkNotSealed(name, index);
      ScriptableObject.GetterSlot gslot = (ScriptableObject.GetterSlot)this.slotMap.get(name, index, ScriptableObject.SlotAccess.MODIFY_GETTER_SETTER);
      gslot.setAttributes(attributes);
      gslot.getter = null;
      gslot.setter = null;
      gslot.value = init;
   }

   public void setExternalArrayData(ExternalArrayData array) {
      this.externalData = array;
      if (array == null) {
         this.delete("length");
      } else {
         this.defineProperty("length", null, GET_ARRAY_LENGTH, null, 3);
      }
   }

   public ExternalArrayData getExternalArrayData() {
      return this.externalData;
   }

   public Object getExternalArrayLength() {
      return this.externalData == null ? 0 : this.externalData.getArrayLength();
   }

   @Override
   public Scriptable getPrototype() {
      return this.prototypeObject;
   }

   @Override
   public void setPrototype(Scriptable m) {
      if (!this.isExtensible() && Context.getContext().getLanguageVersion() >= 180) {
         throw ScriptRuntime.typeError0("msg.not.extensible");
      }

      this.prototypeObject = m;
   }

   @Override
   public Scriptable getParentScope() {
      return this.parentScopeObject;
   }

   @Override
   public void setParentScope(Scriptable m) {
      this.parentScopeObject = m;
   }

   @Override
   public Object[] getIds() {
      return this.getIds(false, false);
   }

   @Override
   public Object[] getAllIds() {
      return this.getIds(true, false);
   }

   @Override
   public Object getDefaultValue(Class<?> typeHint) {
      return getDefaultValue(this, typeHint);
   }

   public static Object getDefaultValue(Scriptable object, Class<?> typeHint) {
      Context cx = null;

      for (int i = 0; i < 2; i++) {
         boolean tryToString;
         if (typeHint == ScriptRuntime.StringClass) {
            tryToString = i == 0;
         } else {
            tryToString = i == 1;
         }

         String methodName;
         if (tryToString) {
            methodName = "toString";
         } else {
            methodName = "valueOf";
         }

         Object v = getProperty(object, methodName);
         if (v instanceof Function) {
            Function fun = (Function)v;
            if (cx == null) {
               cx = Context.getContext();
            }

            v = fun.call(cx, fun.getParentScope(), object, ScriptRuntime.emptyArgs);
            if (v != null) {
               if (!(v instanceof Scriptable)) {
                  return v;
               }

               if (typeHint == ScriptRuntime.ScriptableClass || typeHint == ScriptRuntime.FunctionClass) {
                  return v;
               }

               if (tryToString && v instanceof Wrapper) {
                  Object u = ((Wrapper)v).unwrap();
                  if (u instanceof String) {
                     return u;
                  }
               }
            }
         }
      }

      String arg = typeHint == null ? "undefined" : typeHint.getName();
      throw ScriptRuntime.typeError1("msg.default.value", arg);
   }

   @Override
   public boolean hasInstance(Scriptable instance) {
      return ScriptRuntime.jsDelegatesTo(instance, this);
   }

   public boolean avoidObjectDetection() {
      return false;
   }

   protected Object equivalentValues(Object value) {
      return this == value ? Boolean.TRUE : Scriptable.NOT_FOUND;
   }

   public static <T extends Scriptable> void defineClass(Scriptable scope, Class<T> clazz) throws IllegalAccessException, InstantiationException, InvocationTargetException {
      defineClass(scope, clazz, false, false);
   }

   public static <T extends Scriptable> void defineClass(Scriptable scope, Class<T> clazz, boolean sealed) throws IllegalAccessException, InstantiationException, InvocationTargetException {
      defineClass(scope, clazz, sealed, false);
   }

   public static <T extends Scriptable> String defineClass(Scriptable scope, Class<T> clazz, boolean sealed, boolean mapInheritance) throws IllegalAccessException, InstantiationException, InvocationTargetException {
      BaseFunction ctor = buildClassCtor(scope, clazz, sealed, mapInheritance);
      if (ctor == null) {
         return null;
      }

      String name = ctor.getClassPrototype().getClassName();
      defineProperty(scope, name, ctor, 2);
      return name;
   }

   static <T extends Scriptable> BaseFunction buildClassCtor(Scriptable scope, Class<T> clazz, boolean sealed, boolean mapInheritance) throws IllegalAccessException, InstantiationException, InvocationTargetException {
      Method[] methods = FunctionObject.getMethodList(clazz);

      for (int i = 0; i < methods.length; i++) {
         Method method = methods[i];
         if (method.getName().equals("init")) {
            Class<?>[] parmTypes = method.getParameterTypes();
            if (parmTypes.length == 3
               && parmTypes[0] == ScriptRuntime.ContextClass
               && parmTypes[1] == ScriptRuntime.ScriptableClass
               && parmTypes[2] == boolean.class
               && Modifier.isStatic(method.getModifiers())) {
               Object[] args = new Object[]{Context.getContext(), scope, sealed ? Boolean.TRUE : Boolean.FALSE};
               method.invoke(null, args);
               return null;
            }

            if (parmTypes.length == 1 && parmTypes[0] == ScriptRuntime.ScriptableClass && Modifier.isStatic(method.getModifiers())) {
               Object[] args = new Object[]{scope};
               method.invoke(null, args);
               return null;
            }
         }
      }

      Constructor<?>[] ctors = clazz.getConstructors();
      Constructor<?> protoCtor = null;

      for (int i = 0; i < ctors.length; i++) {
         if (ctors[i].getParameterTypes().length == 0) {
            protoCtor = ctors[i];
            break;
         }
      }

      if (protoCtor == null) {
         throw Context.reportRuntimeError1("msg.zero.arg.ctor", clazz.getName());
      }

      Scriptable proto = (Scriptable)protoCtor.newInstance(ScriptRuntime.emptyArgs);
      String className = proto.getClassName();
      Object existing = getProperty(getTopLevelScope(scope), className);
      if (existing instanceof BaseFunction) {
         Object existingProto = ((BaseFunction)existing).getPrototypeProperty();
         if (existingProto != null && clazz.equals(existingProto.getClass())) {
            return (BaseFunction)existing;
         }
      }

      Scriptable superProto = null;
      if (mapInheritance) {
         Class<? super T> superClass = clazz.getSuperclass();
         if (ScriptRuntime.ScriptableClass.isAssignableFrom(superClass) && !Modifier.isAbstract(superClass.getModifiers())) {
            Class<? extends Scriptable> superScriptable = extendsScriptable(superClass);
            String name = defineClass(scope, superScriptable, sealed, mapInheritance);
            if (name != null) {
               superProto = getClassPrototype(scope, name);
            }
         }
      }

      if (superProto == null) {
         superProto = getObjectPrototype(scope);
      }

      proto.setPrototype(superProto);
      String functionPrefix = "jsFunction_";
      String staticFunctionPrefix = "jsStaticFunction_";
      String getterPrefix = "jsGet_";
      String setterPrefix = "jsSet_";
      String ctorName = "jsConstructor";
      Member ctorMember = findAnnotatedMember(methods, JSConstructor.class);
      if (ctorMember == null) {
         ctorMember = findAnnotatedMember(ctors, JSConstructor.class);
      }

      if (ctorMember == null) {
         ctorMember = FunctionObject.findSingleMethod(methods, "jsConstructor");
      }

      if (ctorMember == null) {
         if (ctors.length == 1) {
            ctorMember = ctors[0];
         } else if (ctors.length == 2) {
            if (ctors[0].getParameterTypes().length == 0) {
               ctorMember = ctors[1];
            } else if (ctors[1].getParameterTypes().length == 0) {
               ctorMember = ctors[0];
            }
         }

         if (ctorMember == null) {
            throw Context.reportRuntimeError1("msg.ctor.multiple.parms", clazz.getName());
         }
      }

      FunctionObject ctor = new FunctionObject(className, ctorMember, scope);
      if (ctor.isVarArgsMethod()) {
         throw Context.reportRuntimeError1("msg.varargs.ctor", ctorMember.getName());
      }

      ctor.initAsConstructor(scope, proto);
      Method finishInit = null;
      HashSet<String> staticNames = new HashSet<>();
      HashSet<String> instanceNames = new HashSet<>();

      for (Method method : methods) {
         if (method != ctorMember) {
            String name = method.getName();
            if (name.equals("finishInit")) {
               Class<?>[] parmTypes = method.getParameterTypes();
               if (parmTypes.length == 3
                  && parmTypes[0] == ScriptRuntime.ScriptableClass
                  && parmTypes[1] == FunctionObject.class
                  && parmTypes[2] == ScriptRuntime.ScriptableClass
                  && Modifier.isStatic(method.getModifiers())) {
                  finishInit = method;
                  continue;
               }
            }

            if (name.indexOf(36) == -1 && !name.equals("jsConstructor")) {
               Annotation annotation = null;
               String prefix = null;
               if (method.isAnnotationPresent(JSFunction.class)) {
                  annotation = method.getAnnotation(JSFunction.class);
               } else if (method.isAnnotationPresent(JSStaticFunction.class)) {
                  annotation = method.getAnnotation(JSStaticFunction.class);
               } else if (method.isAnnotationPresent(JSGetter.class)) {
                  annotation = method.getAnnotation(JSGetter.class);
               } else if (method.isAnnotationPresent(JSSetter.class)) {
                  continue;
               }

               if (annotation == null) {
                  if (name.startsWith("jsFunction_")) {
                     prefix = "jsFunction_";
                  } else if (name.startsWith("jsStaticFunction_")) {
                     prefix = "jsStaticFunction_";
                  } else {
                     if (!name.startsWith("jsGet_")) {
                        continue;
                     }

                     prefix = "jsGet_";
                  }
               }

               boolean isStatic = annotation instanceof JSStaticFunction || prefix == "jsStaticFunction_";
               HashSet<String> names = isStatic ? staticNames : instanceNames;
               String propName = getPropertyName(name, prefix, annotation);
               if (names.contains(propName)) {
                  throw Context.reportRuntimeError2("duplicate.defineClass.name", name, propName);
               }

               names.add(propName);
               name = propName;
               if (!(annotation instanceof JSGetter) && prefix != "jsGet_") {
                  if (isStatic && !Modifier.isStatic(method.getModifiers())) {
                     throw Context.reportRuntimeError("jsStaticFunction must be used with static method.");
                  }

                  FunctionObject f = new FunctionObject(name, method, proto);
                  if (f.isVarArgsConstructor()) {
                     throw Context.reportRuntimeError1("msg.varargs.fun", ctorMember.getName());
                  }

                  defineProperty(isStatic ? ctor : proto, name, f, 2);
                  if (sealed) {
                     f.sealObject();
                  }
               } else {
                  if (!(proto instanceof ScriptableObject)) {
                     throw Context.reportRuntimeError2("msg.extend.scriptable", proto.getClass().toString(), name);
                  }

                  Method setter = findSetterMethod(methods, name, "jsSet_");
                  int attr = 6 | (setter != null ? 0 : 1);
                  ((ScriptableObject)proto).defineProperty(name, null, method, setter, attr);
               }
            }
         }
      }

      if (finishInit != null) {
         Object[] finishArgs = new Object[]{scope, ctor, proto};
         finishInit.invoke(null, finishArgs);
      }

      if (sealed) {
         ctor.sealObject();
         if (proto instanceof ScriptableObject) {
            ((ScriptableObject)proto).sealObject();
         }
      }

      return ctor;
   }

   private static Member findAnnotatedMember(AccessibleObject[] members, Class<? extends Annotation> annotation) {
      for (AccessibleObject member : members) {
         if (member.isAnnotationPresent(annotation)) {
            return (Member)member;
         }
      }

      return null;
   }

   private static Method findSetterMethod(Method[] methods, String name, String prefix) {
      String newStyleName = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);

      for (Method method : methods) {
         JSSetter annotation = method.getAnnotation(JSSetter.class);
         if (annotation != null && (name.equals(annotation.value()) || "".equals(annotation.value()) && newStyleName.equals(method.getName()))) {
            return method;
         }
      }

      String oldStyleName = prefix + name;

      for (Method method : methods) {
         if (oldStyleName.equals(method.getName())) {
            return method;
         }
      }

      return null;
   }

   private static String getPropertyName(String methodName, String prefix, Annotation annotation) {
      if (prefix != null) {
         return methodName.substring(prefix.length());
      }

      String propName = null;
      if (annotation instanceof JSGetter) {
         propName = ((JSGetter)annotation).value();
         if ((propName == null || propName.length() == 0) && methodName.length() > 3 && methodName.startsWith("get")) {
            propName = methodName.substring(3);
            if (Character.isUpperCase(propName.charAt(0))) {
               if (propName.length() == 1) {
                  propName = propName.toLowerCase();
               } else if (!Character.isUpperCase(propName.charAt(1))) {
                  propName = Character.toLowerCase(propName.charAt(0)) + propName.substring(1);
               }
            }
         }
      } else if (annotation instanceof JSFunction) {
         propName = ((JSFunction)annotation).value();
      } else if (annotation instanceof JSStaticFunction) {
         propName = ((JSStaticFunction)annotation).value();
      }

      if (propName == null || propName.length() == 0) {
         propName = methodName;
      }

      return propName;
   }

   private static <T extends Scriptable> Class<T> extendsScriptable(Class<?> c) {
      return (Class<T>)(ScriptRuntime.ScriptableClass.isAssignableFrom(c) ? c : null);
   }

   public void defineProperty(String propertyName, Object value, int attributes) {
      this.checkNotSealed(propertyName, 0);
      this.put(propertyName, this, value);
      this.setAttributes(propertyName, attributes);
   }

   public void defineProperty(Symbol key, Object value, int attributes) {
      this.checkNotSealed(key, 0);
      this.put(key, this, value);
      this.setAttributes(key, attributes);
   }

   public static void defineProperty(Scriptable destination, String propertyName, Object value, int attributes) {
      if (!(destination instanceof ScriptableObject)) {
         destination.put(propertyName, destination, value);
      } else {
         ScriptableObject so = (ScriptableObject)destination;
         so.defineProperty(propertyName, value, attributes);
      }
   }

   public static void defineConstProperty(Scriptable destination, String propertyName) {
      if (destination instanceof ConstProperties) {
         ConstProperties cp = (ConstProperties)destination;
         cp.defineConst(propertyName, destination);
      } else {
         defineProperty(destination, propertyName, Undefined.instance, 13);
      }
   }

   public void defineProperty(String propertyName, Class<?> clazz, int attributes) {
      int length = propertyName.length();
      if (length == 0) {
         throw new IllegalArgumentException();
      }

      char[] buf = new char[3 + length];
      propertyName.getChars(0, length, buf, 3);
      buf[3] = Character.toUpperCase(buf[3]);
      buf[0] = 'g';
      buf[1] = 'e';
      buf[2] = 't';
      String getterName = new String(buf);
      buf[0] = 's';
      String setterName = new String(buf);
      Method[] methods = FunctionObject.getMethodList(clazz);
      Method getter = FunctionObject.findSingleMethod(methods, getterName);
      Method setter = FunctionObject.findSingleMethod(methods, setterName);
      if (setter == null) {
         attributes |= 1;
      }

      this.defineProperty(propertyName, null, getter, setter == null ? null : setter, attributes);
   }

   public void defineProperty(String propertyName, Object delegateTo, Method getter, Method setter, int attributes) {
      MemberBox getterBox = null;
      if (getter != null) {
         getterBox = new MemberBox(getter);
         boolean delegatedForm;
         if (!Modifier.isStatic(getter.getModifiers())) {
            delegatedForm = delegateTo != null;
            getterBox.delegateTo = delegateTo;
         } else {
            delegatedForm = true;
            getterBox.delegateTo = void.class;
         }

         String errorId = null;
         Class<?>[] parmTypes = getter.getParameterTypes();
         if (parmTypes.length == 0) {
            if (delegatedForm) {
               errorId = "msg.obj.getter.parms";
            }
         } else if (parmTypes.length == 1) {
            Object argType = parmTypes[0];
            if (argType != ScriptRuntime.ScriptableClass && argType != ScriptRuntime.ScriptableObjectClass) {
               errorId = "msg.bad.getter.parms";
            } else if (!delegatedForm) {
               errorId = "msg.bad.getter.parms";
            }
         } else {
            errorId = "msg.bad.getter.parms";
         }

         if (errorId != null) {
            throw Context.reportRuntimeError1(errorId, getter.toString());
         }
      }

      MemberBox setterBox = null;
      if (setter != null) {
         if (setter.getReturnType() != void.class) {
            throw Context.reportRuntimeError1("msg.setter.return", setter.toString());
         }

         setterBox = new MemberBox(setter);
         boolean delegatedForm;
         if (!Modifier.isStatic(setter.getModifiers())) {
            delegatedForm = delegateTo != null;
            setterBox.delegateTo = delegateTo;
         } else {
            delegatedForm = true;
            setterBox.delegateTo = void.class;
         }

         String errorId = null;
         Class<?>[] parmTypes = setter.getParameterTypes();
         if (parmTypes.length == 1) {
            if (delegatedForm) {
               errorId = "msg.setter2.expected";
            }
         } else if (parmTypes.length == 2) {
            Object argType = parmTypes[0];
            if (argType != ScriptRuntime.ScriptableClass && argType != ScriptRuntime.ScriptableObjectClass) {
               errorId = "msg.setter2.parms";
            } else if (!delegatedForm) {
               errorId = "msg.setter1.parms";
            }
         } else {
            errorId = "msg.setter.parms";
         }

         if (errorId != null) {
            throw Context.reportRuntimeError1(errorId, setter.toString());
         }
      }

      ScriptableObject.GetterSlot gslot = (ScriptableObject.GetterSlot)this.slotMap.get(propertyName, 0, ScriptableObject.SlotAccess.MODIFY_GETTER_SETTER);
      gslot.setAttributes(attributes);
      gslot.getter = getterBox;
      gslot.setter = setterBox;
   }

   public void defineOwnProperties(Context cx, ScriptableObject props) {
      Object[] ids = props.getIds(false, true);
      ScriptableObject[] descs = new ScriptableObject[ids.length];
      int i = 0;

      for (int len = ids.length; i < len; i++) {
         Object descObj = ScriptRuntime.getObjectElem(props, ids[i], cx);
         ScriptableObject desc = ensureScriptableObject(descObj);
         this.checkPropertyDefinition(desc);
         descs[i] = desc;
      }

      i = 0;

      for (int len = ids.length; i < len; i++) {
         this.defineOwnProperty(cx, ids[i], descs[i]);
      }
   }

   public void defineOwnProperty(Context cx, Object id, ScriptableObject desc) {
      this.checkPropertyDefinition(desc);
      this.defineOwnProperty(cx, id, desc, true);
   }

   protected void defineOwnProperty(Context cx, Object id, ScriptableObject desc, boolean checkValid) {
      ScriptableObject.Slot slot = this.getSlot(cx, id, ScriptableObject.SlotAccess.QUERY);
      boolean isNew = slot == null;
      if (checkValid) {
         ScriptableObject current = slot == null ? null : slot.getPropertyDescriptor(cx, this);
         this.checkPropertyChange(id, current, desc);
      }

      boolean isAccessor = this.isAccessorDescriptor(desc);
      int attributes;
      if (slot == null) {
         slot = this.getSlot(cx, id, isAccessor ? ScriptableObject.SlotAccess.MODIFY_GETTER_SETTER : ScriptableObject.SlotAccess.MODIFY);
         attributes = this.applyDescriptorToAttributeBitset(7, desc);
      } else {
         attributes = this.applyDescriptorToAttributeBitset(slot.getAttributes(), desc);
      }

      if (isAccessor) {
         if (!(slot instanceof ScriptableObject.GetterSlot)) {
            slot = this.getSlot(cx, id, ScriptableObject.SlotAccess.MODIFY_GETTER_SETTER);
         }

         ScriptableObject.GetterSlot gslot = (ScriptableObject.GetterSlot)slot;
         Object getter = getProperty(desc, "get");
         if (getter != NOT_FOUND) {
            gslot.getter = getter;
         }

         Object setter = getProperty(desc, "set");
         if (setter != NOT_FOUND) {
            gslot.setter = setter;
         }

         gslot.value = Undefined.instance;
         gslot.setAttributes(attributes);
      } else {
         if (slot instanceof ScriptableObject.GetterSlot && this.isDataDescriptor(desc)) {
            slot = this.getSlot(cx, id, ScriptableObject.SlotAccess.CONVERT_ACCESSOR_TO_DATA);
         }

         Object value = getProperty(desc, "value");
         if (value != NOT_FOUND) {
            slot.value = value;
         } else if (isNew) {
            slot.value = Undefined.instance;
         }

         slot.setAttributes(attributes);
      }
   }

   protected void checkPropertyDefinition(ScriptableObject desc) {
      Object getter = getProperty(desc, "get");
      if (getter != NOT_FOUND && getter != Undefined.instance && !(getter instanceof Callable)) {
         throw ScriptRuntime.notFunctionError(getter);
      }

      Object setter = getProperty(desc, "set");
      if (setter != NOT_FOUND && setter != Undefined.instance && !(setter instanceof Callable)) {
         throw ScriptRuntime.notFunctionError(setter);
      }

      if (this.isDataDescriptor(desc) && this.isAccessorDescriptor(desc)) {
         throw ScriptRuntime.typeError0("msg.both.data.and.accessor.desc");
      }
   }

   protected void checkPropertyChange(Object id, ScriptableObject current, ScriptableObject desc) {
      if (current == null) {
         if (!this.isExtensible()) {
            throw ScriptRuntime.typeError0("msg.not.extensible");
         }
      } else if (isFalse(current.get("configurable", current))) {
         if (isTrue(getProperty(desc, "configurable"))) {
            throw ScriptRuntime.typeError1("msg.change.configurable.false.to.true", id);
         }

         if (isTrue(current.get("enumerable", current)) != isTrue(getProperty(desc, "enumerable"))) {
            throw ScriptRuntime.typeError1("msg.change.enumerable.with.configurable.false", id);
         }

         boolean isData = this.isDataDescriptor(desc);
         boolean isAccessor = this.isAccessorDescriptor(desc);
         if (isData || isAccessor) {
            if (isData && this.isDataDescriptor(current)) {
               if (isFalse(current.get("writable", current))) {
                  if (isTrue(getProperty(desc, "writable"))) {
                     throw ScriptRuntime.typeError1("msg.change.writable.false.to.true.with.configurable.false", id);
                  }

                  if (!this.sameValue(getProperty(desc, "value"), current.get("value", current))) {
                     throw ScriptRuntime.typeError1("msg.change.value.with.writable.false", id);
                  }
               }
            } else {
               if (!isAccessor || !this.isAccessorDescriptor(current)) {
                  if (this.isDataDescriptor(current)) {
                     throw ScriptRuntime.typeError1("msg.change.property.data.to.accessor.with.configurable.false", id);
                  }

                  throw ScriptRuntime.typeError1("msg.change.property.accessor.to.data.with.configurable.false", id);
               }

               if (!this.sameValue(getProperty(desc, "set"), current.get("set", current))) {
                  throw ScriptRuntime.typeError1("msg.change.setter.with.configurable.false", id);
               }

               if (!this.sameValue(getProperty(desc, "get"), current.get("get", current))) {
                  throw ScriptRuntime.typeError1("msg.change.getter.with.configurable.false", id);
               }
            }
         }
      }
   }

   protected static boolean isTrue(Object value) {
      return value != NOT_FOUND && ScriptRuntime.toBoolean(value);
   }

   protected static boolean isFalse(Object value) {
      return !isTrue(value);
   }

   protected boolean sameValue(Object newValue, Object currentValue) {
      if (newValue == NOT_FOUND) {
         return true;
      }

      if (currentValue == NOT_FOUND) {
         currentValue = Undefined.instance;
      }

      if (currentValue instanceof Number && newValue instanceof Number) {
         double d1 = ((Number)currentValue).doubleValue();
         double d2 = ((Number)newValue).doubleValue();
         if (Double.isNaN(d1) && Double.isNaN(d2)) {
            return true;
         }

         if (d1 == 0.0 && Double.doubleToLongBits(d1) != Double.doubleToLongBits(d2)) {
            return false;
         }
      }

      return ScriptRuntime.shallowEq(currentValue, newValue);
   }

   protected int applyDescriptorToAttributeBitset(int attributes, ScriptableObject desc) {
      Object enumerable = getProperty(desc, "enumerable");
      if (enumerable != NOT_FOUND) {
         attributes = ScriptRuntime.toBoolean(enumerable) ? attributes & -3 : attributes | 2;
      }

      Object writable = getProperty(desc, "writable");
      if (writable != NOT_FOUND) {
         attributes = ScriptRuntime.toBoolean(writable) ? attributes & -2 : attributes | 1;
      }

      Object configurable = getProperty(desc, "configurable");
      if (configurable != NOT_FOUND) {
         attributes = ScriptRuntime.toBoolean(configurable) ? attributes & -5 : attributes | 4;
      }

      return attributes;
   }

   protected boolean isDataDescriptor(ScriptableObject desc) {
      return hasProperty(desc, "value") || hasProperty(desc, "writable");
   }

   protected boolean isAccessorDescriptor(ScriptableObject desc) {
      return hasProperty(desc, "get") || hasProperty(desc, "set");
   }

   protected boolean isGenericDescriptor(ScriptableObject desc) {
      return !this.isDataDescriptor(desc) && !this.isAccessorDescriptor(desc);
   }

   protected static Scriptable ensureScriptable(Object arg) {
      if (!(arg instanceof Scriptable)) {
         throw ScriptRuntime.typeError1("msg.arg.not.object", ScriptRuntime.typeof(arg));
      } else {
         return (Scriptable)arg;
      }
   }

   protected static SymbolScriptable ensureSymbolScriptable(Object arg) {
      if (!(arg instanceof SymbolScriptable)) {
         throw ScriptRuntime.typeError1("msg.object.not.symbolscriptable", ScriptRuntime.typeof(arg));
      } else {
         return (SymbolScriptable)arg;
      }
   }

   protected static ScriptableObject ensureScriptableObject(Object arg) {
      if (!(arg instanceof ScriptableObject)) {
         throw ScriptRuntime.typeError1("msg.arg.not.object", ScriptRuntime.typeof(arg));
      } else {
         return (ScriptableObject)arg;
      }
   }

   public void defineFunctionProperties(String[] names, Class<?> clazz, int attributes) {
      Method[] methods = FunctionObject.getMethodList(clazz);

      for (int i = 0; i < names.length; i++) {
         String name = names[i];
         Method m = FunctionObject.findSingleMethod(methods, name);
         if (m == null) {
            throw Context.reportRuntimeError2("msg.method.not.found", name, clazz.getName());
         }

         FunctionObject f = new FunctionObject(name, m, this);
         this.defineProperty(name, f, attributes);
      }
   }

   public static Scriptable getObjectPrototype(Scriptable scope) {
      return TopLevel.getBuiltinPrototype(getTopLevelScope(scope), TopLevel.Builtins.Object);
   }

   public static Scriptable getFunctionPrototype(Scriptable scope) {
      return TopLevel.getBuiltinPrototype(getTopLevelScope(scope), TopLevel.Builtins.Function);
   }

   public static Scriptable getGeneratorFunctionPrototype(Scriptable scope) {
      return TopLevel.getBuiltinPrototype(getTopLevelScope(scope), TopLevel.Builtins.GeneratorFunction);
   }

   public static Scriptable getArrayPrototype(Scriptable scope) {
      return TopLevel.getBuiltinPrototype(getTopLevelScope(scope), TopLevel.Builtins.Array);
   }

   public static Scriptable getClassPrototype(Scriptable scope, String className) {
      scope = getTopLevelScope(scope);
      Object ctor = getProperty(scope, className);
      Object proto;
      if (ctor instanceof BaseFunction) {
         proto = ((BaseFunction)ctor).getPrototypeProperty();
      } else {
         if (!(ctor instanceof Scriptable)) {
            return null;
         }

         Scriptable ctorObj = (Scriptable)ctor;
         proto = ctorObj.get("prototype", ctorObj);
      }

      return proto instanceof Scriptable ? (Scriptable)proto : null;
   }

   public static Scriptable getTopLevelScope(Scriptable obj) {
      while (true) {
         Scriptable parent = obj.getParentScope();
         if (parent == null) {
            return obj;
         }

         obj = parent;
      }
   }

   public boolean isExtensible() {
      return this.isExtensible;
   }

   public void preventExtensions() {
      this.isExtensible = false;
   }

   public void sealObject() {
      if (!this.isSealed) {
         long stamp = this.slotMap.readLock();

         try {
            for (ScriptableObject.Slot slot : this.slotMap) {
               Object value = slot.value;
               if (value instanceof LazilyLoadedCtor) {
                  LazilyLoadedCtor initializer = (LazilyLoadedCtor)value;

                  try {
                     initializer.init();
                  } finally {
                     slot.value = initializer.getValue();
                  }
               }
            }

            this.isSealed = true;
         } finally {
            this.slotMap.unlockRead(stamp);
         }
      }
   }

   public final boolean isSealed() {
      return this.isSealed;
   }

   private void checkNotSealed(Object key, int index) {
      if (this.isSealed()) {
         String str = key != null ? key.toString() : Integer.toString(index);
         throw Context.reportRuntimeError1("msg.modify.sealed", str);
      }
   }

   public static Object getProperty(Scriptable obj, String name) {
      Scriptable start = obj;

      Object result;
      do {
         result = obj.get(name, start);
         if (result != Scriptable.NOT_FOUND) {
            break;
         }

         obj = obj.getPrototype();
      } while (obj != null);

      return result;
   }

   public static Object getProperty(Scriptable obj, Symbol key) {
      Scriptable start = obj;

      Object result;
      do {
         result = ensureSymbolScriptable(obj).get(key, start);
         if (result != Scriptable.NOT_FOUND) {
            break;
         }

         obj = obj.getPrototype();
      } while (obj != null);

      return result;
   }

   public static <T> T getTypedProperty(Scriptable s, int index, Class<T> type) {
      Object val = getProperty(s, index);
      if (val == Scriptable.NOT_FOUND) {
         val = null;
      }

      return type.cast(Context.jsToJava(val, type));
   }

   public static Object getProperty(Scriptable obj, int index) {
      Scriptable start = obj;

      Object result;
      do {
         result = obj.get(index, start);
         if (result != Scriptable.NOT_FOUND) {
            break;
         }

         obj = obj.getPrototype();
      } while (obj != null);

      return result;
   }

   public static <T> T getTypedProperty(Scriptable s, String name, Class<T> type) {
      Object val = getProperty(s, name);
      if (val == Scriptable.NOT_FOUND) {
         val = null;
      }

      return type.cast(Context.jsToJava(val, type));
   }

   public static boolean hasProperty(Scriptable obj, String name) {
      return null != getBase(obj, name);
   }

   public static void redefineProperty(Scriptable obj, String name, boolean isConst) {
      Scriptable base = getBase(obj, name);
      if (base != null) {
         if (base instanceof ConstProperties) {
            ConstProperties cp = (ConstProperties)base;
            if (cp.isConst(name)) {
               throw ScriptRuntime.typeError1("msg.const.redecl", name);
            }
         }

         if (isConst) {
            throw ScriptRuntime.typeError1("msg.var.redecl", name);
         }
      }
   }

   public static boolean hasProperty(Scriptable obj, int index) {
      return null != getBase(obj, index);
   }

   public static boolean hasProperty(Scriptable obj, Symbol key) {
      return null != getBase(obj, key);
   }

   public static void putProperty(Scriptable obj, String name, Object value) {
      Scriptable base = getBase(obj, name);
      if (base == null) {
         base = obj;
      }

      base.put(name, obj, value);
   }

   public static void putProperty(Scriptable obj, Symbol key, Object value) {
      Scriptable base = getBase(obj, key);
      if (base == null) {
         base = obj;
      }

      ensureSymbolScriptable(base).put(key, obj, value);
   }

   public static void putConstProperty(Scriptable obj, String name, Object value) {
      Scriptable base = getBase(obj, name);
      if (base == null) {
         base = obj;
      }

      if (base instanceof ConstProperties) {
         ((ConstProperties)base).putConst(name, obj, value);
      }
   }

   public static void putProperty(Scriptable obj, int index, Object value) {
      Scriptable base = getBase(obj, index);
      if (base == null) {
         base = obj;
      }

      base.put(index, obj, value);
   }

   public static boolean deleteProperty(Scriptable obj, String name) {
      Scriptable base = getBase(obj, name);
      if (base == null) {
         return true;
      }

      base.delete(name);
      return !base.has(name, obj);
   }

   public static boolean deleteProperty(Scriptable obj, int index) {
      Scriptable base = getBase(obj, index);
      if (base == null) {
         return true;
      }

      base.delete(index);
      return !base.has(index, obj);
   }

   public static Object[] getPropertyIds(Scriptable obj) {
      if (obj == null) {
         return ScriptRuntime.emptyArgs;
      }

      Object[] result = obj.getIds();
      ObjToIntMap map = null;

      while (true) {
         obj = obj.getPrototype();
         if (obj == null) {
            if (map != null) {
               result = map.getKeys();
            }

            return result;
         }

         Object[] ids = obj.getIds();
         if (ids.length != 0) {
            if (map == null) {
               if (result.length == 0) {
                  result = ids;
                  continue;
               }

               map = new ObjToIntMap(result.length + ids.length);

               for (int i = 0; i != result.length; i++) {
                  map.intern(result[i]);
               }

               result = null;
            }

            for (int i = 0; i != ids.length; i++) {
               map.intern(ids[i]);
            }
         }
      }
   }

   public static Object callMethod(Scriptable obj, String methodName, Object[] args) {
      return callMethod(null, obj, methodName, args);
   }

   public static Object callMethod(Context cx, Scriptable obj, String methodName, Object[] args) {
      Object funObj = getProperty(obj, methodName);
      if (!(funObj instanceof Function)) {
         throw ScriptRuntime.notFunctionError(obj, methodName);
      }

      Function fun = (Function)funObj;
      Scriptable scope = getTopLevelScope(obj);
      return cx != null ? fun.call(cx, scope, obj, args) : Context.call(null, fun, scope, obj, args);
   }

   private static Scriptable getBase(Scriptable obj, String name) {
      while (!obj.has(name, obj)) {
         obj = obj.getPrototype();
         if (obj != null) {
            continue;
         }
         break;
      }

      return obj;
   }

   private static Scriptable getBase(Scriptable obj, int index) {
      while (!obj.has(index, obj)) {
         obj = obj.getPrototype();
         if (obj != null) {
            continue;
         }
         break;
      }

      return obj;
   }

   private static Scriptable getBase(Scriptable obj, Symbol key) {
      while (!ensureSymbolScriptable(obj).has(key, obj)) {
         obj = obj.getPrototype();
         if (obj != null) {
            continue;
         }
         break;
      }

      return obj;
   }

   public final Object getAssociatedValue(Object key) {
      Map<Object, Object> h = this.associatedValues;
      return h == null ? null : h.get(key);
   }

   public static Object getTopScopeValue(Scriptable scope, Object key) {
      scope = getTopLevelScope(scope);

      do {
         if (scope instanceof ScriptableObject) {
            ScriptableObject so = (ScriptableObject)scope;
            Object value = so.getAssociatedValue(key);
            if (value != null) {
               return value;
            }
         }

         scope = scope.getPrototype();
      } while (scope != null);

      return null;
   }

   public final synchronized Object associateValue(Object key, Object value) {
      if (value == null) {
         throw new IllegalArgumentException();
      }

      Map<Object, Object> h = this.associatedValues;
      if (h == null) {
         h = new HashMap<>();
         this.associatedValues = h;
      }

      return Kit.initHash(h, key, value);
   }

   private boolean putImpl(Object key, int index, Scriptable start, Object value) {
      ScriptableObject.Slot slot;
      if (this != start) {
         slot = this.slotMap.query(key, index);
         if (!this.isExtensible
            && (slot == null || !(slot instanceof ScriptableObject.GetterSlot) && (slot.getAttributes() & 1) != 0)
            && Context.getContext().isStrictMode()) {
            throw ScriptRuntime.typeError0("msg.not.extensible");
         }

         if (slot == null) {
            return false;
         }
      } else if (!this.isExtensible) {
         slot = this.slotMap.query(key, index);
         if ((slot == null || !(slot instanceof ScriptableObject.GetterSlot) && (slot.getAttributes() & 1) != 0) && Context.getContext().isStrictMode()) {
            throw ScriptRuntime.typeError0("msg.not.extensible");
         }

         if (slot == null) {
            return true;
         }
      } else {
         if (this.isSealed) {
            this.checkNotSealed(key, index);
         }

         slot = this.slotMap.get(key, index, ScriptableObject.SlotAccess.MODIFY);
      }

      return slot.setValue(value, this, start);
   }

   private boolean putConstImpl(String name, int index, Scriptable start, Object value, int constFlag) {
      assert constFlag != 0;
      if (!this.isExtensible) {
         Context cx = Context.getContext();
         if (cx.isStrictMode()) {
            throw ScriptRuntime.typeError0("msg.not.extensible");
         }
      }

      ScriptableObject.Slot slot;
      if (this != start) {
         slot = this.slotMap.query(name, index);
         if (slot == null) {
            return false;
         }
      } else {
         if (this.isExtensible()) {
            this.checkNotSealed(name, index);
            slot = this.slotMap.get(name, index, ScriptableObject.SlotAccess.MODIFY_CONST);
            int attr = slot.getAttributes();
            if ((attr & 1) == 0) {
               throw Context.reportRuntimeError1("msg.var.redecl", name);
            }

            if ((attr & 8) != 0) {
               slot.value = value;
               if (constFlag != 8) {
                  slot.setAttributes(attr & -9);
               }
            }

            return true;
         }

         slot = this.slotMap.query(name, index);
         if (slot == null) {
            return true;
         }
      }

      return slot.setValue(value, this, start);
   }

   private ScriptableObject.Slot findAttributeSlot(String name, int index, ScriptableObject.SlotAccess accessType) {
      ScriptableObject.Slot slot = this.slotMap.get(name, index, accessType);
      if (slot == null) {
         String str = name != null ? name : Integer.toString(index);
         throw Context.reportRuntimeError1("msg.prop.not.found", str);
      } else {
         return slot;
      }
   }

   private ScriptableObject.Slot findAttributeSlot(Symbol key, ScriptableObject.SlotAccess accessType) {
      ScriptableObject.Slot slot = this.slotMap.get(key, 0, accessType);
      if (slot == null) {
         throw Context.reportRuntimeError1("msg.prop.not.found", key);
      } else {
         return slot;
      }
   }

   Object[] getIds(boolean getNonEnumerable, boolean getSymbols) {
      int externalLen = this.externalData == null ? 0 : this.externalData.getArrayLength();
      Object[] a;
      if (externalLen == 0) {
         a = ScriptRuntime.emptyArgs;
      } else {
         a = new Object[externalLen];

         for (int i = 0; i < externalLen; i++) {
            a[i] = i;
         }
      }

      if (this.slotMap.isEmpty()) {
         return a;
      }

      int c = externalLen;
      long stamp = this.slotMap.readLock();

      try {
         for (ScriptableObject.Slot slot : this.slotMap) {
            if ((getNonEnumerable || (slot.getAttributes() & 2) == 0) && (getSymbols || !(slot.name instanceof Symbol))) {
               if (c == externalLen) {
                  Object[] oldA = a;
                  a = new Object[this.slotMap.dirtySize() + externalLen];
                  if (oldA != null) {
                     System.arraycopy(oldA, 0, a, 0, externalLen);
                  }
               }

               a[c++] = slot.name != null ? slot.name : slot.indexOrHash;
            }
         }
      } finally {
         this.slotMap.unlockRead(stamp);
      }

      Object[] result;
      if (c == a.length + externalLen) {
         result = a;
      } else {
         result = new Object[c];
         System.arraycopy(a, 0, result, 0, c);
      }

      Context cx = Context.getCurrentContext();
      if (cx != null && cx.hasFeature(16)) {
         Arrays.sort(result, KEY_COMPARATOR);
      }

      return result;
   }

   private void writeObject(ObjectOutputStream out) throws IOException {
      out.defaultWriteObject();
      long stamp = this.slotMap.readLock();

      try {
         int objectsCount = this.slotMap.dirtySize();
         if (objectsCount == 0) {
            out.writeInt(0);
         } else {
            out.writeInt(objectsCount);

            for (ScriptableObject.Slot slot : this.slotMap) {
               out.writeObject(slot);
            }
         }
      } finally {
         this.slotMap.unlockRead(stamp);
      }
   }

   private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
      in.defaultReadObject();
      int tableSize = in.readInt();
      this.slotMap = createSlotMap(tableSize);

      for (int i = 0; i < tableSize; i++) {
         ScriptableObject.Slot slot = (ScriptableObject.Slot)in.readObject();
         this.slotMap.addSlot(slot);
      }
   }

   protected ScriptableObject getOwnPropertyDescriptor(Context cx, Object id) {
      ScriptableObject.Slot slot = this.getSlot(cx, id, ScriptableObject.SlotAccess.QUERY);
      if (slot == null) {
         return null;
      }

      Scriptable scope = this.getParentScope();
      return slot.getPropertyDescriptor(cx, scope == null ? this : scope);
   }

   protected ScriptableObject.Slot getSlot(Context cx, Object id, ScriptableObject.SlotAccess accessType) {
      if (id instanceof Symbol) {
         return this.slotMap.get(id, 0, accessType);
      }

      ScriptRuntime.StringIdOrIndex s = ScriptRuntime.toStringIdOrIndex(cx, id);
      return s.stringId == null ? this.slotMap.get(null, s.index, accessType) : this.slotMap.get(s.stringId, 0, accessType);
   }

   public int size() {
      return this.slotMap.size();
   }

   public boolean isEmpty() {
      return this.slotMap.isEmpty();
   }

   public Object get(Object key) {
      Object value = null;
      if (key instanceof String) {
         value = this.get((String)key, this);
      } else if (key instanceof Symbol) {
         value = this.get((Symbol)key, this);
      } else if (key instanceof Number) {
         value = this.get(((Number)key).intValue(), this);
      }

      if (value == Scriptable.NOT_FOUND || value == Undefined.instance) {
         return null;
      } else {
         return value instanceof Wrapper ? ((Wrapper)value).unwrap() : value;
      }
   }

   static {
      try {
         GET_ARRAY_LENGTH = ScriptableObject.class.getMethod("getExternalArrayLength");
      } catch (NoSuchMethodException nsm) {
         throw new RuntimeException(nsm);
      }

      KEY_COMPARATOR = new ScriptableObject.KeyComparator();
   }

   static final class GetterSlot extends ScriptableObject.Slot {
      private static final long serialVersionUID = -4900574849788797588L;
      Object getter;
      Object setter;

      GetterSlot(Object name, int indexOrHash, int attributes) {
         super(name, indexOrHash, attributes);
      }

      @Override
      ScriptableObject getPropertyDescriptor(Context cx, Scriptable scope) {
         int attr = this.getAttributes();
         ScriptableObject desc = new NativeObject();
         ScriptRuntime.setBuiltinProtoAndParent(desc, scope, TopLevel.Builtins.Object);
         desc.defineProperty("enumerable", (attr & 2) == 0, 0);
         desc.defineProperty("configurable", (attr & 4) == 0, 0);
         if (this.getter == null && this.setter == null) {
            desc.defineProperty("writable", (attr & 1) == 0, 0);
         }

         String fName = this.name == null ? "f" : this.name.toString();
         if (this.getter != null) {
            if (this.getter instanceof MemberBox) {
               desc.defineProperty("get", new FunctionObject(fName, ((MemberBox)this.getter).member(), scope), 0);
            } else if (this.getter instanceof Member) {
               desc.defineProperty("get", new FunctionObject(fName, (Member)this.getter, scope), 0);
            } else {
               desc.defineProperty("get", this.getter, 0);
            }
         }

         if (this.setter != null) {
            if (this.setter instanceof MemberBox) {
               desc.defineProperty("set", new FunctionObject(fName, ((MemberBox)this.setter).member(), scope), 0);
            } else if (this.setter instanceof Member) {
               desc.defineProperty("set", new FunctionObject(fName, (Member)this.setter, scope), 0);
            } else {
               desc.defineProperty("set", this.setter, 0);
            }
         }

         return desc;
      }

      @Override
      boolean setValue(Object value, Scriptable owner, Scriptable start) {
         if (this.setter == null) {
            if (this.getter != null) {
               Context cx = Context.getContext();
               if (!cx.isStrictMode() && !cx.hasFeature(11)) {
                  return true;
               }

               String prop = "";
               if (this.name != null) {
                  prop = "[" + start.getClassName() + "]." + this.name;
               }

               throw ScriptRuntime.typeError2("msg.set.prop.no.setter", prop, Context.toString(value));
            } else {
               return super.setValue(value, owner, start);
            }
         } else {
            Context cx = Context.getContext();
            if (this.setter instanceof MemberBox) {
               MemberBox nativeSetter = (MemberBox)this.setter;
               Class<?>[] pTypes = nativeSetter.argTypes;
               Class<?> valueType = pTypes[pTypes.length - 1];
               int tag = FunctionObject.getTypeTag(valueType);
               Object actualArg = FunctionObject.convertArg(cx, start, value, tag);
               Object setterThis;
               Object[] args;
               if (nativeSetter.delegateTo == null) {
                  setterThis = start;
                  args = new Object[]{actualArg};
               } else {
                  setterThis = nativeSetter.delegateTo;
                  args = new Object[]{start, actualArg};
               }

               nativeSetter.invoke(setterThis, args);
            } else if (this.setter instanceof Function) {
               Function f = (Function)this.setter;
               f.call(cx, f.getParentScope(), start, new Object[]{value});
            }

            return true;
         }
      }

      @Override
      Object getValue(Scriptable start) {
         if (this.getter != null) {
            if (this.getter instanceof MemberBox) {
               MemberBox nativeGetter = (MemberBox)this.getter;
               Object[] args;
               Object getterThis;
               if (nativeGetter.delegateTo == null) {
                  getterThis = start;
                  args = ScriptRuntime.emptyArgs;
               } else {
                  getterThis = nativeGetter.delegateTo;
                  args = new Object[]{start};
               }

               return nativeGetter.invoke(getterThis, args);
            }

            if (this.getter instanceof Function) {
               Function f = (Function)this.getter;
               Context cx = Context.getContext();
               return f.call(cx, f.getParentScope(), start, ScriptRuntime.emptyArgs);
            }
         }

         Object val = this.value;
         if (val instanceof LazilyLoadedCtor) {
            LazilyLoadedCtor initializer = (LazilyLoadedCtor)val;

            try {
               initializer.init();
            } finally {
               this.value = initializer.getValue();
            }
         }

         return val;
      }
   }

   public static final class KeyComparator implements Comparator<Object>, Serializable {
      private static final long serialVersionUID = 6411335891523988149L;

      @Override
      public int compare(Object o1, Object o2) {
         if (o1 instanceof Integer) {
            if (o2 instanceof Integer) {
               int i1 = (Integer)o1;
               int i2 = (Integer)o2;
               if (i1 < i2) {
                  return -1;
               } else {
                  return i1 > i2 ? 1 : 0;
               }
            } else {
               return -1;
            }
         } else {
            return o2 instanceof Integer ? 1 : 0;
         }
      }
   }

   static class Slot implements Serializable {
      private static final long serialVersionUID = -6090581677123995491L;
      Object name;
      int indexOrHash;
      private short attributes;
      Object value;
      transient ScriptableObject.Slot next;
      transient ScriptableObject.Slot orderedNext;

      Slot(Object name, int indexOrHash, int attributes) {
         this.name = name;
         this.indexOrHash = indexOrHash;
         this.attributes = (short)attributes;
      }

      private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
         in.defaultReadObject();
         if (this.name != null) {
            this.indexOrHash = this.name.hashCode();
         }
      }

      boolean setValue(Object value, Scriptable owner, Scriptable start) {
         if ((this.attributes & 1) != 0) {
            if (Context.getContext().isStrictMode()) {
               throw ScriptRuntime.typeError1("msg.modify.readonly", this.name);
            } else {
               return true;
            }
         } else if (owner == start) {
            this.value = value;
            return true;
         } else {
            return false;
         }
      }

      Object getValue(Scriptable start) {
         return this.value;
      }

      int getAttributes() {
         return this.attributes;
      }

      synchronized void setAttributes(int value) {
         ScriptableObject.checkValidAttributes(value);
         this.attributes = (short)value;
      }

      ScriptableObject getPropertyDescriptor(Context cx, Scriptable scope) {
         return ScriptableObject.buildDataDescriptor(scope, this.value, this.attributes);
      }
   }

   enum SlotAccess {
      QUERY,
      MODIFY,
      MODIFY_CONST,
      MODIFY_GETTER_SETTER,
      CONVERT_ACCESSOR_TO_DATA;
   }
}
