package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public final class FieldGetExecutor implements JexlPropertyGet {
   private final Field field;

   public static JexlPropertyGet discover(Introspector is, Class<?> clazz, String identifier) {
      if (identifier != null) {
         Field field = is.getField(clazz, identifier);
         if (field != null) {
            return new FieldGetExecutor(field);
         }
      }

      return null;
   }

   private FieldGetExecutor(Field theField) {
      this.field = theField;
   }

   @Override
   public Object invoke(Object obj) throws Exception {
      return this.field.get(obj);
   }

   @Override
   public boolean isCacheable() {
      return true;
   }

   @Override
   public boolean isConstant() {
      if (this.field.isEnumConstant()) {
         return true;
      }

      int modifiers = this.field.getModifiers();
      return Modifier.isFinal(modifiers) && Modifier.isStatic(modifiers);
   }

   @Override
   public boolean tryFailed(Object rval) {
      return rval == Uberspect.TRY_FAILED;
   }

   @Override
   public Object tryInvoke(Object obj, Object key) {
      if (obj.getClass().equals(this.field.getDeclaringClass()) && key.equals(this.field.getName())) {
         try {
            return this.field.get(obj);
         } catch (IllegalAccessException xill) {
            return Uberspect.TRY_FAILED;
         }
      } else {
         return Uberspect.TRY_FAILED;
      }
   }
}
