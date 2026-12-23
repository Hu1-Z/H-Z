package crash_assistant_relocated_libs.jexl3.scripting;

import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlScript;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import crash_assistant_relocated_libs.logging.Log;
import crash_assistant_relocated_libs.logging.LogFactory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;
import java.util.Objects;
import javax.script.AbstractScriptEngine;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.script.ScriptException;
import javax.script.SimpleBindings;

public class JexlScriptEngine extends AbstractScriptEngine implements Compilable {
   static final Log LOG = LogFactory.getLog(JexlScriptEngine.class);
   static final int CACHE_SIZE = 512;
   public static final String CONTEXT_KEY = "context";
   public static final String JEXL_OBJECT_KEY = "JEXL";
   private static final String SCRIPT = "script";
   final JexlScriptEngine.JexlScriptObject jexlObject;
   final JexlScriptEngineFactory parentFactory;
   final JexlEngine jexlEngine;

   private static String readerToString(Reader scriptReader) throws ScriptException {
      StringBuilder buffer = new StringBuilder();
      BufferedReader reader;
      if (scriptReader instanceof BufferedReader) {
         reader = (BufferedReader)scriptReader;
      } else {
         reader = new BufferedReader(scriptReader);
      }

      try {
         String line;
         while ((line = reader.readLine()) != null) {
            buffer.append(line).append('\n');
         }

         return buffer.toString();
      } catch (IOException e) {
         throw new ScriptException(e);
      }
   }

   static ScriptException scriptException(Exception e) {
      Exception xany = e;
      if (xany instanceof JexlException) {
         Throwable cause = xany.getCause();
         if (cause instanceof Exception) {
            xany = (Exception)cause;
         }
      }

      return new ScriptException(xany);
   }

   public static void setInstance(JexlEngine engine) {
      JexlScriptEngine.FactorySingletonHolder.DEFAULT_FACTORY.setEngine(engine);
   }

   @Deprecated
   public static void setPermissions(JexlPermissions permissions) {
      throw new UnsupportedOperationException("JexlScriptEngine.setPermissions is unsafe and no longer supported");
   }

   public JexlScriptEngine() {
      this(JexlScriptEngine.FactorySingletonHolder.DEFAULT_FACTORY);
   }

   public JexlScriptEngine(ScriptEngineFactory scriptEngineFactory) {
      this((JexlScriptEngineFactory)scriptEngineFactory);
   }

   public JexlScriptEngine(JexlScriptEngineFactory scriptEngineFactory) {
      Objects.requireNonNull(scriptEngineFactory, "scriptEngineFactory");
      this.parentFactory = scriptEngineFactory;
      this.jexlEngine = scriptEngineFactory.getEngine();
      this.jexlObject = new JexlScriptEngine.JexlScriptObject();
   }

   @Override
   public CompiledScript compile(Reader script) throws ScriptException {
      Objects.requireNonNull(script, "script");
      return this.compile(readerToString(script));
   }

   @Override
   public CompiledScript compile(String script) throws ScriptException {
      Objects.requireNonNull(script, "script");

      try {
         JexlScript jexlScript = this.jexlEngine.createScript(script);
         return new JexlScriptEngine.JexlCompiledScript(jexlScript);
      } catch (Exception e) {
         throw scriptException(e);
      }
   }

   @Override
   public Bindings createBindings() {
      return new SimpleBindings();
   }

   @Override
   public Object eval(Reader reader, ScriptContext context) throws ScriptException {
      Objects.requireNonNull(reader, "reader");
      Objects.requireNonNull(context, "context");
      return this.eval(readerToString(reader), context);
   }

   @Override
   public Object eval(String script, ScriptContext context) throws ScriptException {
      Objects.requireNonNull(script, "script");
      Objects.requireNonNull(context, "context");
      context.setAttribute("context", context, 100);

      try {
         JexlScript jexlScript = this.jexlEngine.createScript(script);
         JexlContext ctxt = new JexlScriptEngine.JexlContextWrapper(context);
         return jexlScript.execute(ctxt);
      } catch (Exception e) {
         throw scriptException(e);
      }
   }

   @Override
   public ScriptEngineFactory getFactory() {
      return this.parentFactory;
   }

   public static class Factory extends JexlScriptEngineFactory {
      private volatile JexlEngine jexl;

      public Factory() {
         this(null);
      }

      public Factory(JexlPermissions permissions) {
         super(permissions);
      }

      @Override
      protected JexlEngine getEngine() {
         JexlEngine engine = this.jexl;
         if (engine == null) {
            synchronized (this) {
               engine = this.jexl;
               if (engine == null) {
                  engine = this.jexl = this.createJexlEngine();
               }
            }
         }

         return engine;
      }

      void setEngine(JexlEngine engine) {
         this.jexl = engine;
      }
   }

   private static final class FactorySingletonHolder {
      static final JexlScriptEngine.Factory DEFAULT_FACTORY = new JexlScriptEngine.Factory();
   }

   private final class JexlCompiledScript extends CompiledScript {
      private final JexlScript script;

      JexlCompiledScript(final JexlScript theScript) {
         this.script = theScript;
      }

      @Override
      public Object eval(ScriptContext context) throws ScriptException {
         context.setAttribute("context", context, 100);

         try {
            JexlContext ctxt = JexlScriptEngine.this.new JexlContextWrapper(context);
            return this.script.execute(ctxt);
         } catch (Exception e) {
            throw JexlScriptEngine.scriptException(e);
         }
      }

      @Override
      public ScriptEngine getEngine() {
         return JexlScriptEngine.this;
      }

      @Override
      public String toString() {
         return this.script.getSourceText();
      }
   }

   private final class JexlContextWrapper implements JexlContext {
      final ScriptContext scriptContext;

      JexlContextWrapper(final ScriptContext theContext) {
         this.scriptContext = theContext;
      }

      @Override
      public Object get(String name) {
         Object o = this.scriptContext.getAttribute(name);
         if ("JEXL".equals(name)) {
            if (o != null) {
               JexlScriptEngine.LOG.warn("JEXL is a reserved variable name, user-defined value is ignored");
            }

            return JexlScriptEngine.this.jexlObject;
         } else {
            return o;
         }
      }

      @Override
      public boolean has(String name) {
         Bindings bnd = this.scriptContext.getBindings(100);
         return bnd.containsKey(name);
      }

      @Override
      public void set(String name, Object value) {
         int scope = this.scriptContext.getAttributesScope(name);
         if (scope == -1) {
            scope = 100;
         }

         this.scriptContext.getBindings(scope).put(name, value);
      }
   }

   public class JexlScriptObject {
      public JexlEngine getEngine() {
         return JexlScriptEngine.this.jexlEngine;
      }

      public PrintWriter getErr() {
         Writer error = JexlScriptEngine.this.context.getErrorWriter();
         if (error instanceof PrintWriter) {
            return (PrintWriter)error;
         } else {
            return error != null ? new PrintWriter(error, true) : null;
         }
      }

      public Reader getIn() {
         return JexlScriptEngine.this.context.getReader();
      }

      public Log getLogger() {
         return JexlScriptEngine.LOG;
      }

      public PrintWriter getOut() {
         Writer out = JexlScriptEngine.this.context.getWriter();
         if (out instanceof PrintWriter) {
            return (PrintWriter)out;
         } else {
            return out != null ? new PrintWriter(out, true) : null;
         }
      }

      public Class<System> getSystem() {
         return System.class;
      }
   }
}
