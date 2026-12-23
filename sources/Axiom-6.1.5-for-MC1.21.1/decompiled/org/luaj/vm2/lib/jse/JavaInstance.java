package org.luaj.vm2.lib.jse;

import java.lang.reflect.Field;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaUserdata;
import org.luaj.vm2.LuaValue;

class JavaInstance extends LuaUserdata {
   JavaClass jclass;

   JavaInstance(Object instance) {
      super(instance);
   }

   @Override
   public LuaValue get(LuaValue key) {
      if (this.jclass == null) {
         this.jclass = JavaClass.forClass(this.m_instance.getClass());
      }

      Field f = this.jclass.getField(key);
      if (f != null) {
         try {
            return CoerceJavaToLua.coerce(f.get(this.m_instance));
         } catch (Exception e) {
            throw new LuaError(e);
         }
      } else {
         LuaValue m = this.jclass.getMethod(key);
         if (m != null) {
            return m;
         }

         Class c = this.jclass.getInnerClass(key);
         return c != null ? JavaClass.forClass(c) : super.get(key);
      }
   }

   @Override
   public void set(LuaValue key, LuaValue value) {
      if (this.jclass == null) {
         this.jclass = JavaClass.forClass(this.m_instance.getClass());
      }

      Field f = this.jclass.getField(key);
      if (f != null) {
         try {
            f.set(this.m_instance, CoerceLuaToJava.coerce(value, f.getType()));
         } catch (Exception e) {
            throw new LuaError(e);
         }
      } else {
         super.set(key, value);
      }
   }
}
