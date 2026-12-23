package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlExpression;
import crash_assistant_relocated_libs.jexl3.JexlFeatures;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.JexlOptions;
import crash_assistant_relocated_libs.jexl3.JexlScript;
import crash_assistant_relocated_libs.jexl3.parser.ASTJexlScript;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Script implements JexlScript, JexlExpression {
   protected final Engine jexl;
   protected final String source;
   protected final ASTJexlScript script;
   protected int version;

   protected Script(Engine engine, String expr, ASTJexlScript ref) {
      this.jexl = engine;
      this.source = expr;
      this.script = ref;
      this.version = this.jexl.getUberspect().getVersion();
   }

   public Script.Callable callable(JexlContext context) {
      return this.callable(context, (Object[])null);
   }

   public Script.Callable callable(JexlContext context, Object... args) {
      return new Script.Callable(this.createInterpreter(context, this.script.createFrame(args)));
   }

   protected void checkCacheVersion() {
      int uberVersion = this.jexl.getUberspect().getVersion();
      if (this.version != uberVersion) {
         if (this.version > 0) {
            this.script.clearCache();
         }

         this.version = uberVersion;
      }
   }

   protected Frame createFrame(Object[] args) {
      return this.script.createFrame(args);
   }

   protected Interpreter createInterpreter(JexlContext context, Frame frame) {
      return this.createInterpreter(context, frame, null);
   }

   protected Interpreter createInterpreter(JexlContext context, Frame frame, JexlOptions options) {
      return this.jexl.createInterpreter(context, frame, options != null ? options : this.jexl.evalOptions(this.script, context));
   }

   @Override
   public JexlScript curry(Object... args) {
      String[] parms = this.script.getParameters();
      return parms != null && parms.length != 0 ? new Closure(this, args) : this;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      }

      if (this.getClass() != obj.getClass()) {
         return false;
      }

      Script other = (Script)obj;
      return this.jexl != other.jexl ? false : Objects.equals(this.source, other.source);
   }

   @Override
   public Object evaluate(JexlContext context) {
      return this.execute(context);
   }

   @Override
   public Object execute(JexlContext context) {
      this.checkCacheVersion();
      Frame frame = this.createFrame(null);
      Interpreter interpreter = this.createInterpreter(context, frame);
      return interpreter.interpret(this.script);
   }

   @Override
   public Object execute(JexlContext context, Object... args) {
      this.checkCacheVersion();
      Frame frame = this.createFrame(args != null && args.length > 0 ? args : null);
      Interpreter interpreter = this.createInterpreter(context, frame);
      return interpreter.interpret(this.script);
   }

   public String[] getCapturedVariables() {
      return this.script.getCapturedVariables();
   }

   public JexlEngine getEngine() {
      return this.jexl;
   }

   public JexlFeatures getFeatures() {
      return this.script.getFeatures();
   }

   public JexlInfo getInfo() {
      return this.script.jexlInfo();
   }

   @Override
   public String[] getLocalVariables() {
      return this.script.getLocalVariables();
   }

   @Override
   public String[] getParameters() {
      return this.script.getParameters();
   }

   @Override
   public String getParsedText() {
      return this.getParsedText(2);
   }

   @Override
   public String getParsedText(int indent) {
      Debugger debug = new Debugger();
      debug.outputPragmas(true).indentation(indent).debug(this.script, false);
      return debug.toString();
   }

   @Override
   public Map<String, Object> getPragmas() {
      return this.script.getPragmas();
   }

   protected ASTJexlScript getScript() {
      return this.script;
   }

   @Override
   public String getSourceText() {
      return this.source;
   }

   @Override
   public String[] getUnboundParameters() {
      return this.getParameters();
   }

   @Override
   public Set<List<String>> getVariables() {
      return this.jexl.getVariables(this.script);
   }

   @Override
   public int hashCode() {
      int hash = 17;
      hash = 31 * hash + (this.jexl != null ? this.jexl.hashCode() : 0);
      return 31 * hash + (this.source != null ? this.source.hashCode() : 0);
   }

   @Override
   public String toString() {
      CharSequence src = this.source;
      if (src == null) {
         Debugger debug = new Debugger();
         debug.debug(this.script, false);
         src = debug.toString();
      }

      return src.toString();
   }

   public class Callable implements java.util.concurrent.Callable<Object> {
      protected final Interpreter interpreter;
      protected volatile Object result;

      protected Callable(final Interpreter intrprtr) {
         this.interpreter = intrprtr;
         this.result = intrprtr;
      }

      @Override
      public Object call() throws Exception {
         synchronized (this) {
            if (this.result == this.interpreter) {
               Script.this.checkCacheVersion();
               this.result = this.interpret();
            }

            return this.result;
         }
      }

      public boolean cancel() {
         return this.interpreter.cancel();
      }

      protected Object interpret() {
         return this.interpreter.interpret(Script.this.script);
      }

      public boolean isCancellable() {
         return this.interpreter.isCancellable();
      }

      public boolean isCancelled() {
         return this.interpreter.isCancelled();
      }
   }
}
