package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertySet;

public class ObjectContext<T> implements JexlContext, JexlContext.NamespaceResolver {
   private final JexlEngine jexl;
   private final T object;

   public ObjectContext(JexlEngine engine, T wrapped) {
      this.jexl = engine;
      this.object = wrapped;
   }

   @Override
   public Object get(String name) {
      JexlPropertyGet jget = this.jexl.getUberspect().getPropertyGet(this.object, name);
      if (jget != null) {
         try {
            return jget.invoke(this.object);
         } catch (Exception xany) {
            if (this.jexl.isStrict()) {
               throw new JexlException.Property(null, name, true, xany);
            }
         }
      }

      return null;
   }

   protected JexlEngine getJexl() {
      return this.jexl;
   }

   protected T getObject() {
      return this.object;
   }

   @Override
   public boolean has(String name) {
      return this.jexl.getUberspect().getPropertyGet(this.object, name) != null;
   }

   @Override
   public Object resolveNamespace(String name) {
      return name != null && !name.isEmpty() ? null : this.object;
   }

   @Override
   public void set(String name, Object value) {
      JexlPropertySet jset = this.jexl.getUberspect().getPropertySet(this.object, name, value);
      if (jset != null) {
         try {
            jset.invoke(this.object, value);
         } catch (Exception xany) {
            if (this.jexl.isStrict()) {
               throw new JexlException.Property(null, name, true, xany);
            }
         }
      }
   }
}
