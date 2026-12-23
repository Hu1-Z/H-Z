package org.luaj.vm2.lib.jse;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.luaj.vm2.LuaValue;

class JavaClass extends JavaInstance implements CoerceJavaToLua.Coercion {
   static final Map classes = Collections.synchronizedMap(new HashMap());
   static final LuaValue NEW = valueOf("new");
   Map fields;
   Map methods;
   Map innerclasses;

   static JavaClass forClass(Class c) {
      JavaClass j = (JavaClass)classes.get(c);
      if (j == null) {
         classes.put(c, j = new JavaClass(c));
      }

      return j;
   }

   JavaClass(Class c) {
      super(c);
      this.jclass = this;
   }

   @Override
   public LuaValue coerce(Object javaValue) {
      return this;
   }

   Field getField(LuaValue key) {
      if (this.fields == null) {
         Map m = new HashMap();
         Field[] f = ((Class)this.m_instance).getFields();

         for (Field fi : f) {
            if (Modifier.isPublic(fi.getModifiers())) {
               m.put(LuaValue.valueOf(fi.getName()), fi);

               try {
                  if (!fi.isAccessible()) {
                     fi.setAccessible(true);
                  }
               } catch (SecurityException var9) {
               }
            }
         }

         this.fields = m;
      }

      return (Field)this.fields.get(key);
   }

   LuaValue getMethod(LuaValue key) {
      if (this.methods == null) {
         Map namedlists = new HashMap();
         Method[] m = ((Class)this.m_instance).getMethods();

         for (Method mi : m) {
            if (Modifier.isPublic(mi.getModifiers())) {
               String name = mi.getName();
               List list = (List)namedlists.get(name);
               if (list == null) {
                  namedlists.put(name, list = new ArrayList());
               }

               list.add(JavaMethod.forMethod(mi));
            }
         }

         Map map = new HashMap();
         Constructor[] c = ((Class)this.m_instance).getConstructors();
         List list = new ArrayList();

         for (Constructor element : c) {
            if (Modifier.isPublic(element.getModifiers())) {
               list.add(JavaConstructor.forConstructor(element));
            }
         }

         switch (list.size()) {
            case 0:
               break;
            case 1:
               map.put(NEW, list.get(0));
               break;
            default:
               map.put(NEW, JavaConstructor.forConstructors(list.toArray(new JavaConstructor[list.size()])));
         }

         for (Entry e : namedlists.entrySet()) {
            String name = (String)e.getKey();
            List methods = (List)e.getValue();
            map.put(LuaValue.valueOf(name), methods.size() == 1 ? methods.get(0) : JavaMethod.forMethods(methods.toArray(new JavaMethod[methods.size()])));
         }

         this.methods = map;
      }

      return (LuaValue)this.methods.get(key);
   }

   Class getInnerClass(LuaValue key) {
      if (this.innerclasses == null) {
         Map m = new HashMap();
         Class[] c = ((Class)this.m_instance).getClasses();

         for (Class ci : c) {
            String name = ci.getName();
            String stub = name.substring(Math.max(name.lastIndexOf(36), name.lastIndexOf(46)) + 1);
            m.put(LuaValue.valueOf(stub), ci);
         }

         this.innerclasses = m;
      }

      return (Class)this.innerclasses.get(key);
   }

   public LuaValue getConstructor() {
      return this.getMethod(NEW);
   }
}
