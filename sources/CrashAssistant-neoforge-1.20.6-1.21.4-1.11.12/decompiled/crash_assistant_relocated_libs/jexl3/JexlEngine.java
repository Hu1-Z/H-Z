package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.MathContext;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.Objects;

public abstract class JexlEngine {
   public static final Object TRY_FAILED = new JexlEngine.FailObject();
   protected static final ThreadLocal<JexlContext.ThreadLocal> CONTEXT = new ThreadLocal<>();
   protected static final ThreadLocal<JexlEngine> ENGINE = new ThreadLocal<>();
   public static final JexlFeatures DEFAULT_FEATURES = new JexlFeatures();
   public static final JexlContext EMPTY_CONTEXT = new JexlEngine.EmptyContext();
   public static final JexlContext.NamespaceResolver EMPTY_NS = new JexlEngine.EmptyNamespaceResolver();
   private static final int JXLT_CACHE_SIZE = 256;

   public static JexlContext.ThreadLocal getThreadContext() {
      return CONTEXT.get();
   }

   public static JexlEngine getThreadEngine() {
      return ENGINE.get();
   }

   public static void setThreadContext(JexlContext.ThreadLocal tls) {
      CONTEXT.set(tls);
   }

   protected static String toString(BufferedReader reader) throws IOException {
      StringBuilder buffer = new StringBuilder();

      String line;
      while ((line = reader.readLine()) != null) {
         buffer.append(line).append('\n');
      }

      return buffer.toString();
   }

   public abstract void clearCache();

   public abstract JexlExpression createExpression(JexlInfo var1, String var2);

   public final JexlExpression createExpression(String expression) {
      return this.createExpression(null, expression);
   }

   public JexlInfo createInfo() {
      return this.isDebug() ? new JexlInfo() : new JexlInfo("jexl", 1, 1);
   }

   public JexlInfo createInfo(String fn, int l, int c) {
      return new JexlInfo(fn, l, c);
   }

   public JxltEngine createJxltEngine() {
      return this.createJxltEngine(true);
   }

   public JxltEngine createJxltEngine(boolean noScript) {
      return this.createJxltEngine(noScript, 256, '$', '#');
   }

   public abstract JxltEngine createJxltEngine(boolean var1, int var2, char var3, char var4);

   public final JexlScript createScript(File scriptFile) {
      return this.createScript(null, null, this.readSource(scriptFile), (String[])null);
   }

   public final JexlScript createScript(File scriptFile, String... names) {
      return this.createScript(null, null, this.readSource(scriptFile), names);
   }

   public abstract JexlScript createScript(JexlFeatures var1, JexlInfo var2, String var3, String... var4);

   public final JexlScript createScript(JexlInfo info, File scriptFile, String... names) {
      return this.createScript(null, info, this.readSource(scriptFile), names);
   }

   public final JexlScript createScript(JexlInfo info, String source, String... names) {
      return this.createScript(null, info, source, names);
   }

   public final JexlScript createScript(JexlInfo info, URL scriptUrl, String... names) {
      return this.createScript(null, info, this.readSource(scriptUrl), names);
   }

   public final JexlScript createScript(String scriptText) {
      return this.createScript(null, null, scriptText, (String[])null);
   }

   public final JexlScript createScript(String source, String... names) {
      return this.createScript(null, null, source, names);
   }

   public final JexlScript createScript(URL scriptUrl) {
      return this.createScript(null, this.readSource(scriptUrl), (String[])null);
   }

   public final JexlScript createScript(URL scriptUrl, String... names) {
      return this.createScript(null, null, this.readSource(scriptUrl), names);
   }

   public abstract JexlArithmetic getArithmetic();

   public abstract Charset getCharset();

   public abstract Object getProperty(JexlContext var1, Object var2, String var3);

   public abstract Object getProperty(Object var1, String var2);

   public abstract JexlUberspect getUberspect();

   public abstract Object invokeMethod(Object var1, String var2, Object... var3);

   public abstract boolean isCancellable();

   public abstract boolean isDebug();

   public abstract boolean isSilent();

   public abstract boolean isStrict();

   public abstract <T> T newInstance(Class<? extends T> var1, Object... var2);

   public abstract Object newInstance(String var1, Object... var2);

   protected String readSource(File file) {
      Objects.requireNonNull(file, "file");

      try {
         BufferedReader reader = Files.newBufferedReader(file.toPath(), this.getCharset());

         String var3;
         try {
            var3 = toString(reader);
         } catch (Throwable var6) {
            if (reader != null) {
               try {
                  reader.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (reader != null) {
            reader.close();
         }

         return var3;
      } catch (IOException xio) {
         throw new JexlException(this.createInfo(file.toString(), 1, 1), "could not read source File", xio);
      }
   }

   protected String readSource(URL url) {
      Objects.requireNonNull(url, "url");

      try {
         BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream(), this.getCharset()));

         String var3;
         try {
            var3 = toString(reader);
         } catch (Throwable var6) {
            try {
               reader.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         reader.close();
         return var3;
      } catch (IOException xio) {
         throw new JexlException(this.createInfo(url.toString(), 1, 1), "could not read source URL", xio);
      }
   }

   public abstract void setClassLoader(ClassLoader var1);

   public abstract void setProperty(JexlContext var1, Object var2, String var3, Object var4);

   public abstract void setProperty(Object var1, String var2, Object var3);

   public static final class EmptyContext implements JexlContext {
      EmptyContext() {
      }

      @Override
      public Object get(String name) {
         return null;
      }

      @Override
      public boolean has(String name) {
         return false;
      }

      @Override
      public void set(String name, Object value) {
         throw new UnsupportedOperationException("Not supported in void context.");
      }
   }

   public static final class EmptyNamespaceResolver implements JexlContext.NamespaceResolver {
      EmptyNamespaceResolver() {
      }

      @Override
      public Object resolveNamespace(String name) {
         return null;
      }
   }

   private static final class FailObject {
      FailObject() {
      }

      @Override
      public String toString() {
         return "tryExecute failed";
      }
   }

   @Deprecated
   public interface Options {
      MathContext getArithmeticMathContext();

      int getArithmeticMathScale();

      Charset getCharset();

      Boolean isCancellable();

      Boolean isSilent();

      Boolean isStrict();

      Boolean isStrictArithmetic();
   }
}
