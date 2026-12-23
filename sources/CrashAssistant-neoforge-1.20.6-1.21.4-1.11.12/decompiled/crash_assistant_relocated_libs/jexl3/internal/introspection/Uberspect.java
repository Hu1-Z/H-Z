package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlOperator;
import crash_assistant_relocated_libs.jexl3.internal.IntegerRange;
import crash_assistant_relocated_libs.jexl3.internal.LongRange;
import crash_assistant_relocated_libs.jexl3.internal.Operator;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertySet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import crash_assistant_relocated_libs.logging.Log;
import crash_assistant_relocated_libs.logging.LogFactory;
import java.lang.ref.Reference;
import java.lang.ref.SoftReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Uberspect implements JexlUberspect {
   public static final Object TRY_FAILED = JexlEngine.TRY_FAILED;
   protected final Log logger;
   private final JexlUberspect.ResolverStrategy strategy;
   private final JexlPermissions permissions;
   private final AtomicInteger version;
   private volatile Reference<Introspector> ref;
   private volatile Reference<ClassLoader> loader;
   private final Map<Class<? extends JexlArithmetic>, Set<JexlOperator>> operatorMap;

   public Uberspect(Log runtimeLogger, JexlUberspect.ResolverStrategy sty) {
      this(runtimeLogger, sty, null);
   }

   public Uberspect(Log runtimeLogger, JexlUberspect.ResolverStrategy sty, JexlPermissions perms) {
      ClassLoader cl = this.getClass().getClassLoader();
      this.logger = runtimeLogger == null ? LogFactory.getLog(JexlEngine.class) : runtimeLogger;
      this.strategy = sty == null ? JexlUberspect.JEXL_STRATEGY : sty;
      this.permissions = perms == null ? JexlPermissions.RESTRICTED : perms;
      this.ref = new SoftReference<>(null);
      this.loader = new SoftReference<>(cl);
      this.operatorMap = new ConcurrentHashMap<>();
      this.version = new AtomicInteger();
   }

   protected final Introspector base() {
      Introspector intro = this.ref.get();
      if (intro == null) {
         synchronized (this) {
            intro = this.ref.get();
            if (intro == null) {
               intro = new Introspector(this.logger, this.loader.get(), this.permissions);
               this.ref = new SoftReference<>(intro);
               this.loader = new SoftReference<>(intro.getLoader());
               this.version.incrementAndGet();
            }
         }
      }

      return intro;
   }

   Set<JexlOperator> getOverloads(JexlArithmetic arithmetic) {
      Class<? extends JexlArithmetic> aclass = (Class<? extends JexlArithmetic>)arithmetic.getClass();
      return this.operatorMap.computeIfAbsent(aclass, k -> {
         Set<JexlOperator> newOps = EnumSet.noneOf(JexlOperator.class);
         if (!JexlArithmetic.class.equals(aclass)) {
            for (JexlOperator op : JexlOperator.values()) {
               Method[] methods = this.getMethods(arithmetic.getClass(), op.getMethodName());
               if (methods != null) {
                  for (Method method : methods) {
                     Class<?>[] parms = method.getParameterTypes();
                     if (parms.length == op.getArity() && !JexlArithmetic.class.equals(method.getDeclaringClass())) {
                        try {
                           JexlArithmetic.class.getMethod(method.getName(), method.getParameterTypes());
                        } catch (NoSuchMethodException xmethod) {
                           newOps.add(op);
                        }
                     }
                  }
               }
            }
         }

         return newOps;
      });
   }

   @Override
   public JexlArithmetic.Uberspect getArithmetic(JexlArithmetic arithmetic) {
      Set<JexlOperator> operators = arithmetic == null ? Collections.emptySet() : this.getOverloads(arithmetic);
      return operators.isEmpty() ? null : new Operator(this, arithmetic, operators);
   }

   public Operator getOperator(JexlArithmetic arithmetic) {
      Set<JexlOperator> operators = arithmetic == null ? Collections.emptySet() : this.getOverloads(arithmetic);
      return new Operator(this, arithmetic, operators);
   }

   @Override
   public final Class<?> getClassByName(String className) {
      return this.base().getClassByName(className);
   }

   @Override
   public ClassLoader getClassLoader() {
      synchronized (this) {
         return this.loader.get();
      }
   }

   @Override
   public JexlMethod getConstructor(Object ctorHandle, Object... args) {
      return ConstructorMethod.discover(this.base(), ctorHandle, args);
   }

   public final Field getField(Class<?> c, String key) {
      return this.base().getField(c, key);
   }

   public final String[] getFieldNames(Class<?> c) {
      return this.base().getFieldNames(c);
   }

   @Override
   public Iterator<?> getIterator(Object obj) {
      if (!(obj instanceof IntegerRange) && !(obj instanceof LongRange) && !obj.getClass().isArray() && !this.permissions.allow(obj.getClass())) {
         return null;
      }

      if (obj instanceof Iterator) {
         return (Iterator<?>)obj;
      }

      if (obj.getClass().isArray()) {
         return new ArrayIterator(obj);
      }

      if (obj instanceof Map) {
         return ((Map)obj).values().iterator();
      }

      if (obj instanceof Enumeration) {
         return new EnumerationIterator((Enumeration)obj);
      }

      if (obj instanceof Iterable) {
         return ((Iterable)obj).iterator();
      }

      try {
         JexlMethod it = this.getMethod(obj, "iterator", (Object[])null);
         if (it != null && Iterator.class.isAssignableFrom(it.getReturnType())) {
            return (Iterator<?>)it.invoke(obj, (Object[])null);
         }
      } catch (Exception xany) {
         if (this.logger != null && this.logger.isDebugEnabled()) {
            this.logger.info("unable to solve iterator()", xany);
         }
      }

      return null;
   }

   public final Method getMethod(Class<?> c, MethodKey key) {
      return this.base().getMethod(c, key);
   }

   public final Method getMethod(Class<?> c, String name, Object[] params) {
      return this.base().getMethod(c, new MethodKey(name, params));
   }

   @Override
   public JexlMethod getMethod(Object obj, String method, Object... args) {
      return MethodExecutor.discover(this.base(), obj, method, args);
   }

   public final String[] getMethodNames(Class<?> c) {
      return this.base().getMethodNames(c);
   }

   public final Method[] getMethods(Class<?> c, String methodName) {
      return this.base().getMethods(c, methodName);
   }

   @Override
   public JexlPropertyGet getPropertyGet(List<JexlUberspect.PropertyResolver> resolvers, Object obj, Object identifier) {
      Class<?> clazz = obj.getClass();
      String property = AbstractExecutor.castString(identifier);
      Introspector is = this.base();
      List<JexlUberspect.PropertyResolver> r = resolvers == null ? this.strategy.apply(null, obj) : resolvers;
      JexlPropertyGet executor = null;

      for (JexlUberspect.PropertyResolver resolver : r) {
         if (resolver instanceof JexlUberspect.JexlResolver) {
            switch ((JexlUberspect.JexlResolver)resolver) {
               case PROPERTY:
                  executor = PropertyGetExecutor.discover(is, clazz, property);
                  if (executor == null) {
                     executor = BooleanGetExecutor.discover(is, clazz, property);
                  }
                  break;
               case MAP:
                  executor = MapGetExecutor.discover(is, clazz, identifier);
                  break;
               case LIST:
                  Integer index = AbstractExecutor.castInteger(identifier);
                  if (index != null) {
                     executor = ListGetExecutor.discover(is, clazz, index);
                  }
                  break;
               case DUCK:
                  executor = DuckGetExecutor.discover(is, clazz, identifier);
                  if (executor == null && property != null && property != identifier) {
                     executor = DuckGetExecutor.discover(is, clazz, property);
                  }
                  break;
               case FIELD:
                  executor = FieldGetExecutor.discover(is, clazz, property);
                  if (obj instanceof Class) {
                     executor = FieldGetExecutor.discover(is, (Class<?>)obj, property);
                  }
                  break;
               case CONTAINER:
                  executor = IndexedType.discover(is, obj, property);
                  break;
               default:
                  continue;
            }
         } else {
            executor = resolver.getPropertyGet(this, obj, identifier);
         }

         if (executor != null) {
            return executor;
         }
      }

      return null;
   }

   @Override
   public JexlPropertyGet getPropertyGet(Object obj, Object identifier) {
      return this.getPropertyGet(null, obj, identifier);
   }

   @Override
   public JexlPropertySet getPropertySet(List<JexlUberspect.PropertyResolver> resolvers, Object obj, Object identifier, Object arg) {
      Class<?> clazz = obj.getClass();
      String property = AbstractExecutor.castString(identifier);
      Introspector is = this.base();
      List<JexlUberspect.PropertyResolver> actual = resolvers == null ? this.strategy.apply(null, obj) : resolvers;
      JexlPropertySet executor = null;

      for (JexlUberspect.PropertyResolver resolver : actual) {
         if (resolver instanceof JexlUberspect.JexlResolver) {
            switch ((JexlUberspect.JexlResolver)resolver) {
               case PROPERTY:
                  executor = PropertySetExecutor.discover(is, clazz, property, arg);
                  break;
               case MAP:
                  executor = MapSetExecutor.discover(is, clazz, identifier, arg);
                  break;
               case LIST:
                  Integer index = AbstractExecutor.castInteger(identifier);
                  if (index != null) {
                     executor = ListSetExecutor.discover(is, clazz, identifier, arg);
                  }
                  break;
               case DUCK:
                  executor = DuckSetExecutor.discover(is, clazz, identifier, arg);
                  if (executor == null && property != null && property != identifier) {
                     executor = DuckSetExecutor.discover(is, clazz, property, arg);
                  }
                  break;
               case FIELD:
                  executor = FieldSetExecutor.discover(is, clazz, property, arg);
                  break;
               case CONTAINER:
               default:
                  continue;
            }
         } else {
            executor = resolver.getPropertySet(this, obj, identifier, arg);
         }

         if (executor != null) {
            return executor;
         }
      }

      return null;
   }

   @Override
   public JexlPropertySet getPropertySet(Object obj, Object identifier, Object arg) {
      return this.getPropertySet(null, obj, identifier, arg);
   }

   @Override
   public List<JexlUberspect.PropertyResolver> getResolvers(JexlOperator op, Object obj) {
      return this.strategy.apply(op, obj);
   }

   @Override
   public int getVersion() {
      return this.version.intValue();
   }

   @Override
   public void setClassLoader(ClassLoader loader) {
      ClassLoader classLoader = loader == null ? JexlUberspect.class.getClassLoader() : loader;
      synchronized (this) {
         Introspector intro = this.ref.get();
         if (intro != null) {
            intro.setLoader(classLoader);
         } else {
            intro = new Introspector(this.logger, classLoader, this.permissions);
            this.ref = new SoftReference<>(intro);
         }

         this.loader = new SoftReference<>(intro.getLoader());
         this.operatorMap.clear();
         this.version.incrementAndGet();
      }
   }
}
