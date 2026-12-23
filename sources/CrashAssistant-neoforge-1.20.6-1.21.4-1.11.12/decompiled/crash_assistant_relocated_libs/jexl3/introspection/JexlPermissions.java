package crash_assistant_relocated_libs.jexl3.introspection;

import crash_assistant_relocated_libs.jexl3.internal.introspection.PermissionsParser;
import crash_assistant_relocated_libs.logging.Log;
import crash_assistant_relocated_libs.logging.LogFactory;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public interface JexlPermissions {
   JexlPermissions UNRESTRICTED = parse();
   JexlPermissions NONE = new JexlPermissions() {
      @Override
      public boolean allow(Package pack) {
         return false;
      }

      @Override
      public boolean allow(Class<?> clazz) {
         return false;
      }

      @Override
      public boolean allow(Constructor<?> ctor) {
         return false;
      }

      @Override
      public boolean allow(Field field) {
         return false;
      }

      @Override
      public boolean allow(Method method) {
         return false;
      }

      @Override
      public JexlPermissions compose(String... src) {
         return src != null && src.length != 0 ? JexlPermissions.parse(src) : this;
      }
   };
   JexlPermissions RESTRICTED = parse(
      "# Default Uberspect Permissions",
      "java.math +{}",
      "java.text +{}",
      "java.time +{}",
      "java.time.chrono +{}",
      "java.time.format +{}",
      "java.time.temporal +{}",
      "java.time.zone +{ -ZoneRulesProvider{} }",
      "java.util +{ -Formatter { Formatter(); } -Scanner { Scanner(); } -Properties { load(); store(); loadFromXML(); storeToXML(); save(); } -ResourceBundle { getBundle(); clearCache(); } -PropertyResourceBundle { PropertyResourceBundle(); } -ServiceLoader { load(); loadInstalled(); } }",
      "java.util.concurrent +{-Executors{} -ExecutorService{} -AbstractExecutorService{}-ThreadPoolExecutor{} -ScheduledThreadPoolExecutor{} -ScheduledExecutorService{}-ForkJoinPool{} -ForkJoinTask{} -ForkJoinWorkerThread{}}",
      "java.util.concurrent.atomic +{}",
      "java.util.function +{}",
      "java.util.stream +{}",
      "java.util.regex +{}",
      "org.w3c.dom +{}",
      "java.lang +{-Runtime{} -System{} -ProcessBuilder{} -Process{}-RuntimePermission{} -SecurityManager{}-Thread{} -ThreadGroup{} -Class{} -ClassLoader{}-Integer { getInteger(); } -Long { getLong(); } -Boolean { getBoolean(); }}",
      "java.io -{ +PrintWriter{ -PrintWriter(); } +Writer{} +StringWriter{} +Reader{} +InputStream{} +OutputStream{} }",
      "java.nio +{}",
      "java.nio.charset +{}",
      "crash_assistant_relocated_libs.jexl3 +{ -JexlBuilder{} -JexlConfigLoader{} }"
   );
   JexlPermissions SECURE = parse(
      "# Absolute-minimum permissions: safe java.lang value types + java.math + java.util collections",
      "java.lang -{ +Object{ -getClass(); -wait(); -notify(); -notifyAll(); } +Number{} +Boolean{ -getBoolean(); }  +Character{} +Byte{} +Short{} +Integer{ -getInteger(); } +Long{ -getLong(); } +Float{} +Double{} +String{} +CharSequence{} +StringBuilder{} +Math{} +Comparable{} +Iterable{} }",
      "java.math +{}",
      "java.util +{ -Formatter{} -Scanner{} -ServiceLoader{} -ResourceBundle{} -PropertyResourceBundle{} -ListResourceBundle{} -Properties{} -Timer{} -TimerTask{} }"
   );

   static JexlPermissions parse(String... src) {
      return new PermissionsParser().parse(src);
   }

   static JexlPermissions create(String... rules) {
      return NONE.compose(rules);
   }

   default JexlPermissions logging() {
      return new JexlPermissions.LoggingPermissions(this);
   }

   default JexlPermissions logging(String loggerName) {
      return new JexlPermissions.LoggingPermissions(loggerName, this);
   }

   default JexlPermissions logging(Log log) {
      return new JexlPermissions.LoggingPermissions(log, this);
   }

   boolean allow(Class<?> var1);

   boolean allow(Constructor<?> var1);

   boolean allow(Field var1);

   default boolean allow(Class<?> clazz, Field field) {
      return this.allow(field);
   }

   boolean allow(Method var1);

   default boolean allow(Class<?> clazz, Method method) {
      return this.allow(method);
   }

   boolean allow(Package var1);

   JexlPermissions compose(String... var1);

   default boolean validate(Class<?> clazz) {
      return clazz != null;
   }

   default boolean validate(Constructor<?> constructor) {
      return constructor != null && Modifier.isPublic(constructor.getModifiers());
   }

   default boolean validate(Field field) {
      return field != null && Modifier.isPublic(field.getModifiers());
   }

   default boolean validate(Method method) {
      return method != null && Modifier.isPublic(method.getModifiers());
   }

   default boolean validate(Package pack) {
      return pack != null;
   }

   final class ClassPermissions extends JexlPermissions.Delegate {
      private final Set<String> allowedClasses;

      public ClassPermissions(Class<?>... allow) {
         this(JexlPermissions.RESTRICTED, allow);
      }

      public ClassPermissions(JexlPermissions permissions, Class<?>... allow) {
         this(permissions, Arrays.stream(Objects.requireNonNull(allow)).map(Class::getCanonicalName).collect(Collectors.toList()));
      }

      public ClassPermissions(JexlPermissions delegate, Collection<String> allow) {
         super(Objects.requireNonNull(delegate));
         this.allowedClasses = new HashSet<>(Objects.requireNonNull(allow));
      }

      @Override
      public boolean allow(Constructor<?> constructor) {
         return this.validate(constructor) && (this.allowedClasses.contains(constructor.getDeclaringClass().getCanonicalName()) || super.allow(constructor));
      }

      @Override
      public boolean allow(Class<?> clazz) {
         return this.validate(clazz) && (this.allowedClasses.contains(clazz.getCanonicalName()) || super.allow(clazz));
      }

      @Override
      public boolean allow(Class<?> clazz, Field field) {
         if (!this.validate(field)) {
            return false;
         } else if (!this.validate(clazz)) {
            return false;
         } else if (!field.getDeclaringClass().isAssignableFrom(clazz)) {
            return false;
         } else {
            return super.allow(clazz, field) ? true : this.isClassAllowed(clazz);
         }
      }

      @Override
      public boolean allow(Class<?> clazz, Method method) {
         if (!this.validate(method)) {
            return false;
         } else if (!method.getDeclaringClass().isAssignableFrom(clazz)) {
            return false;
         } else {
            return super.allow(clazz, method) ? true : this.isClassAllowed(clazz);
         }
      }

      @Override
      public JexlPermissions compose(String... src) {
         return new JexlPermissions.ClassPermissions(this.base.compose(src), this.allowedClasses);
      }

      private boolean isClassAllowed(Class<?> aClass) {
         Class<?> clazz = aClass;

         for (Class<?> inter : clazz.getInterfaces()) {
            if (this.allowedClasses.contains(inter.getCanonicalName())) {
               return true;
            }
         }

         while (clazz != null) {
            if (this.allowedClasses.contains(clazz.getCanonicalName())) {
               return true;
            }

            clazz = clazz.getSuperclass();
         }

         return false;
      }
   }

   class Delegate implements JexlPermissions {
      protected final JexlPermissions base;

      protected Delegate(JexlPermissions delegate) {
         this.base = delegate;
      }

      @Override
      public boolean allow(Class<?> clazz) {
         return this.base.allow(clazz);
      }

      @Override
      public boolean allow(Constructor<?> ctor) {
         return this.base.allow(ctor);
      }

      @Override
      public boolean allow(Field field) {
         return this.validate(field) && this.allow(field.getDeclaringClass(), field);
      }

      @Override
      public boolean allow(Class<?> clazz, Field field) {
         return this.base.allow(clazz, field);
      }

      @Override
      public boolean allow(Method method) {
         return this.validate(method) && this.allow(method.getDeclaringClass(), method);
      }

      @Override
      public boolean allow(Class<?> clazz, Method method) {
         return this.base.allow(clazz, method);
      }

      @Override
      public boolean allow(Package pack) {
         return this.base.allow(pack);
      }

      @Override
      public JexlPermissions compose(String... src) {
         return new JexlPermissions.Delegate(this.base.compose(src));
      }
   }

   class LoggingPermissions extends JexlPermissions.Delegate {
      private final Log logger;
      private final Set<String> logged = ConcurrentHashMap.newKeySet();

      public LoggingPermissions(JexlPermissions delegate) {
         this(LogFactory.getLog(JexlPermissions.LoggingPermissions.class), delegate);
      }

      public LoggingPermissions(String loggerName, JexlPermissions delegate) {
         this(LogFactory.getLog(loggerName), delegate);
      }

      protected LoggingPermissions(Log log, JexlPermissions delegate) {
         super(delegate);
         this.logger = log;
      }

      private boolean log(boolean allowed, String message) {
         if (this.logged.add(message)) {
            this.logger.info(message);
         }

         return allowed;
      }

      @Override
      public boolean allow(Class<?> clazz) {
         boolean allowed = super.allow(clazz);
         return this.log(allowed, String.format("Class %s is %s", clazz.getCanonicalName(), allowed ? "allowed" : "denied"));
      }

      @Override
      public boolean allow(Constructor<?> ctor) {
         boolean allowed = super.allow(ctor);
         return this.log(
            allowed, String.format("Constructor %s.%s() is %s", ctor.getDeclaringClass().getCanonicalName(), ctor.getName(), allowed ? "allowed" : "denied")
         );
      }

      @Override
      public boolean allow(Field field) {
         boolean allowed = super.allow(field);
         return this.log(
            allowed, String.format("Field %s.%s is %s", field.getDeclaringClass().getCanonicalName(), field.getName(), allowed ? "allowed" : "denied")
         );
      }

      @Override
      public boolean allow(Class<?> clazz, Field field) {
         boolean allowed = super.allow(clazz, field);
         return this.log(
            allowed,
            String.format(
               "Field %s.%s is %s for class %s",
               field.getDeclaringClass().getCanonicalName(),
               field.getName(),
               allowed ? "allowed" : "denied",
               clazz.getCanonicalName()
            )
         );
      }

      @Override
      public boolean allow(Method method) {
         boolean allowed = super.allow(method);
         return this.log(
            allowed, String.format("Method %s.%s() is %s", method.getDeclaringClass().getCanonicalName(), method.getName(), allowed ? "allowed" : "denied")
         );
      }

      @Override
      public boolean allow(Class<?> clazz, Method method) {
         boolean allowed = super.allow(clazz, method);
         return this.log(
            allowed,
            String.format(
               "Method %s.%s() is %s for class %s",
               method.getDeclaringClass().getCanonicalName(),
               method.getName(),
               allowed ? "allowed" : "denied",
               clazz.getCanonicalName()
            )
         );
      }

      @Override
      public JexlPermissions compose(String... src) {
         return new JexlPermissions.LoggingPermissions(this.logger, this.base.compose(src));
      }
   }
}
