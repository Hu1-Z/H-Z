package crash_assistant_relocated_libs.logging.jakarta;

import crash_assistant_relocated_libs.logging.LogFactory;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ServletContextCleaner implements ServletContextListener {
   private static final Class<?>[] RELEASE_SIGNATURE = new Class[]{ClassLoader.class};

   public void contextDestroyed(ServletContextEvent sce) {
      ClassLoader tccl = Thread.currentThread().getContextClassLoader();
      Object[] params = new Object[]{tccl};
      ClassLoader loader = tccl;

      while (loader != null) {
         try {
            Class<LogFactory> logFactoryClass = (Class<LogFactory>)loader.loadClass("crash_assistant_relocated_libs.logging.LogFactory");
            Method releaseMethod = logFactoryClass.getMethod("release", RELEASE_SIGNATURE);
            releaseMethod.invoke(null, params);
            loader = logFactoryClass.getClassLoader().getParent();
         } catch (ClassNotFoundException ex) {
            loader = null;
         } catch (NoSuchMethodException ex) {
            System.err.println("LogFactory instance found which does not support release method!");
            loader = null;
         } catch (IllegalAccessException ex) {
            System.err.println("LogFactory instance found which is not accessible!");
            loader = null;
         } catch (InvocationTargetException ex) {
            System.err.println("LogFactory instance release method failed!");
            loader = null;
         }
      }

      LogFactory.release(tccl);
   }

   public void contextInitialized(ServletContextEvent sce) {
   }
}
