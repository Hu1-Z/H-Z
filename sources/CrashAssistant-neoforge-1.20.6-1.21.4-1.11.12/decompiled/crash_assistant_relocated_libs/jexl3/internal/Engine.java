package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import crash_assistant_relocated_libs.jexl3.JexlBuilder;
import crash_assistant_relocated_libs.jexl3.JexlCache;
import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlFeatures;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.JexlOptions;
import crash_assistant_relocated_libs.jexl3.JexlScript;
import crash_assistant_relocated_libs.jexl3.internal.introspection.SandboxUberspect;
import crash_assistant_relocated_libs.jexl3.internal.introspection.Uberspect;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import crash_assistant_relocated_libs.jexl3.introspection.JexlSandbox;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import crash_assistant_relocated_libs.jexl3.parser.ASTArrayAccess;
import crash_assistant_relocated_libs.jexl3.parser.ASTFunctionNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifier;
import crash_assistant_relocated_libs.jexl3.parser.ASTIdentifierAccess;
import crash_assistant_relocated_libs.jexl3.parser.ASTJexlScript;
import crash_assistant_relocated_libs.jexl3.parser.ASTMethodNode;
import crash_assistant_relocated_libs.jexl3.parser.ASTNumberLiteral;
import crash_assistant_relocated_libs.jexl3.parser.ASTStringLiteral;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;
import crash_assistant_relocated_libs.jexl3.parser.JexlScriptParser;
import crash_assistant_relocated_libs.jexl3.parser.Parser;
import crash_assistant_relocated_libs.jexl3.parser.StringProvider;
import crash_assistant_relocated_libs.logging.Log;
import crash_assistant_relocated_libs.logging.LogFactory;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Engine extends JexlEngine implements JexlUberspect.ConstantResolverFactory {
   protected static final JexlFeatures PROPERTY_FEATURES = new JexlFeatures()
      .localVar(false)
      .loops(false)
      .lambda(false)
      .script(false)
      .arrayReferenceExpr(false)
      .methodCall(false)
      .register(true);
   protected final Log logger;
   protected final JexlUberspect uberspect;
   protected final JexlArithmetic arithmetic;
   protected final Map<String, Object> functions;
   protected final FqcnResolver classNameSolver;
   protected final int stackOverflow;
   protected final boolean strict;
   protected final boolean safe;
   protected final boolean silent;
   protected final boolean cancellable;
   protected final boolean debug;
   protected final JexlFeatures scriptFeatures;
   protected final JexlFeatures expressionFeatures;
   protected final Charset charset;
   protected final Supplier<JexlScriptParser> parserFactory;
   protected final AtomicBoolean parsing = new AtomicBoolean();
   protected final JexlScriptParser parser;
   protected final int cacheThreshold;
   protected final JexlCache<Source, Object> cache;
   protected final int collectMode;
   protected final JexlOptions options;
   protected final MetaCache metaCache;

   @Deprecated
   public static Uberspect getUberspect(Log logger, JexlUberspect.ResolverStrategy strategy) {
      return getUberspect(logger, strategy, null);
   }

   public static Uberspect getUberspect(Log logger, JexlUberspect.ResolverStrategy strategy, JexlPermissions permissions) {
      return logger != null && !logger.equals(LogFactory.getLog(JexlEngine.class))
            || strategy != null && strategy != JexlUberspect.JEXL_STRATEGY
            || permissions != null && permissions != JexlPermissions.UNRESTRICTED
         ? new Uberspect(logger, strategy, permissions)
         : Engine.UberspectHolder.UBERSPECT;
   }

   private static <T> T option(T conf, T def) {
      return conf == null ? def : conf;
   }

   public Engine() {
      this(new JexlBuilder());
   }

   public Engine(JexlBuilder conf) {
      JexlUberspect uber = conf.uberspect() == null ? getUberspect(conf.logger(), conf.strategy(), conf.permissions()) : conf.uberspect();
      if (uber == null) {
         throw new IllegalArgumentException("uberspect cannot be null");
      }

      this.options = conf.options().copy();
      this.strict = this.options.isStrict();
      this.safe = this.options.isSafe();
      this.silent = this.options.isSilent();
      this.cancellable = option(conf.cancellable(), !this.silent && this.strict);
      this.options.setCancellable(this.cancellable);
      this.debug = option(conf.debug(), true);
      this.collectMode = conf.collectMode();
      this.stackOverflow = conf.stackOverflow() > 0 ? conf.stackOverflow() : Integer.MAX_VALUE;
      ClassLoader loader = conf.loader();
      if (loader != null) {
         uber.setClassLoader(loader);
      }

      JexlSandbox sandbox = conf.sandbox();
      if (sandbox == null) {
         this.uberspect = uber;
      } else {
         this.uberspect = new SandboxUberspect(uber, sandbox);
      }

      this.logger = conf.logger() == null ? LogFactory.getLog(JexlEngine.class) : conf.logger();
      this.arithmetic = conf.arithmetic() == null ? new JexlArithmetic(this.strict) : conf.arithmetic();
      this.options.setMathContext(this.arithmetic.getMathContext());
      this.options.setMathScale(this.arithmetic.getMathScale());
      this.options.setStrictArithmetic(this.arithmetic.isStrict());
      Map<String, Object> ns = conf.namespaces();
      this.functions = ns != null && !ns.isEmpty() ? ns : Collections.emptyMap();
      this.classNameSolver = new FqcnResolver(this.uberspect, conf.imports());
      JexlFeatures features = conf.features() == null ? DEFAULT_FEATURES : conf.features();
      Predicate<String> nsTest = features.namespaceTest();
      Set<String> nsNames = this.functions.keySet();
      if (!nsNames.isEmpty()) {
         nsTest = nsTest == JexlFeatures.TEST_STR_FALSE ? nsNames::contains : nsTest.or(nsNames::contains);
      }

      this.expressionFeatures = new JexlFeatures(features).script(false).namespaceTest(nsTest);
      this.scriptFeatures = new JexlFeatures(features).script(true).namespaceTest(nsTest);
      this.charset = conf.charset();
      IntFunction<JexlCache<?, ?>> factory = conf.cacheFactory();
      this.metaCache = new MetaCache(factory == null ? SoftCache::new : factory);
      this.cache = this.metaCache.createCache(conf.cache());
      this.cacheThreshold = conf.cacheThreshold();
      this.parserFactory = conf.parserFactory() == null ? () -> new Parser(new StringProvider(";")) : conf.parserFactory();
      this.parser = this.parserFactory.get();
   }

   @Override
   public void clearCache() {
      if (this.cache != null) {
         this.cache.clear();
      }
   }

   JexlCache<Source, Object> getCache() {
      return this.cache;
   }

   public Script createExpression(JexlInfo info, String expression) {
      return this.createScript(this.expressionFeatures, info, expression);
   }

   protected Interpreter createInterpreter(JexlContext context, Frame frame, JexlOptions opts) {
      return new Interpreter(this, opts, context, frame);
   }

   public TemplateEngine createJxltEngine(boolean noScript, int cacheSize, char immediate, char deferred) {
      return new TemplateEngine(this, noScript, cacheSize, immediate, deferred);
   }

   public Script createScript(JexlFeatures features, JexlInfo info, String scriptText, String... names) {
      Objects.requireNonNull(scriptText, "scriptText");
      String source = this.trimSource(scriptText);
      Scope scope = names != null && names.length != 0 ? new Scope(null, names) : null;
      JexlFeatures ftrs = features == null ? this.scriptFeatures : features;
      ASTJexlScript tree = this.parse(info, ftrs, source, scope);
      return new Script(this, source, tree);
   }

   protected Interpreter createTemplateInterpreter(TemplateInterpreter.Arguments args) {
      return new TemplateInterpreter(args);
   }

   protected Object doCreateInstance(Object clazz, Object... args) {
      JexlException xjexl = null;
      Object result = null;
      JexlInfo info = this.createInfo();

      try {
         JexlMethod ctor = this.uberspect.getConstructor(clazz, args);
         if (ctor == null && this.arithmetic.narrowArguments(args)) {
            ctor = this.uberspect.getConstructor(clazz, args);
         }

         if (ctor != null) {
            result = ctor.invoke(clazz, args);
         } else {
            xjexl = new JexlException.Method(info, clazz.toString(), args);
         }
      } catch (JexlException xany) {
         xjexl = xany;
      } catch (Exception xany) {
         xjexl = new JexlException.Method(info, clazz.toString(), args, xany);
      }

      if (xjexl != null) {
         if (this.silent) {
            if (this.logger.isWarnEnabled()) {
               this.logger.warn(xjexl.getMessage(), xjexl.getCause());
            }

            return null;
         } else {
            throw xjexl.clean();
         }
      } else {
         return result;
      }
   }

   protected JexlOptions evalOptions(ASTJexlScript script, JexlContext context) {
      JexlOptions opts = this.evalOptions(context);
      if (opts != this.options) {
         if (this.scriptFeatures.isLexical()) {
            opts.setLexical(true);
         }

         if (this.scriptFeatures.isLexicalShade()) {
            opts.setLexicalShade(true);
         }

         if (this.scriptFeatures.supportsConstCapture()) {
            opts.setConstCapture(true);
         }
      }

      if (script != null) {
         this.processPragmas(script, context, opts);
      }

      return opts;
   }

   protected JexlOptions evalOptions(JexlContext context) {
      if (context instanceof JexlContext.OptionsHandle) {
         JexlOptions jexlo = ((JexlContext.OptionsHandle)context).getEngineOptions();
         if (jexlo != null) {
            return jexlo.isSharedInstance() ? jexlo : jexlo.copy();
         }
      } else if (context instanceof JexlEngine.Options) {
         return this.evalOptions((JexlEngine.Options)context);
      }

      return this.options;
   }

   private JexlOptions evalOptions(JexlEngine.Options opts) {
      JexlOptions jexlo = this.options.copy();
      JexlEngine jexl = this;
      jexlo.setCancellable(option(opts.isCancellable(), jexl.isCancellable()));
      jexlo.setSilent(option(opts.isSilent(), jexl.isSilent()));
      jexlo.setStrict(option(opts.isStrict(), jexl.isStrict()));
      JexlArithmetic jexla = jexl.getArithmetic();
      jexlo.setStrictArithmetic(option(opts.isStrictArithmetic(), jexla.isStrict()));
      jexlo.setMathContext(opts.getArithmeticMathContext());
      jexlo.setMathScale(opts.getArithmeticMathScale());
      return jexlo;
   }

   @Override
   public JexlArithmetic getArithmetic() {
      return this.arithmetic;
   }

   @Override
   public Charset getCharset() {
      return this.charset;
   }

   @Deprecated
   protected String[] getLocalVariables(JexlScript script) {
      return script.getLocalVariables();
   }

   final Object getNamespace(String name) {
      return this.functions.get(name);
   }

   @Deprecated
   protected String[] getParameters(JexlScript script) {
      return script.getParameters();
   }

   @Override
   public Object getProperty(JexlContext context, Object bean, String expr) {
      String src = this.trimSource(expr);
      src = "#0" + (src.charAt(0) == '[' ? "" : ".") + src;

      try {
         Scope scope = new Scope(null, "#0");
         ASTJexlScript script = this.parse(this.createInfo(), PROPERTY_FEATURES, src, scope);
         JexlNode node = script.jjtGetChild(0);
         Frame frame = script.createFrame(bean);
         Interpreter interpreter = this.createInterpreter(context == null ? EMPTY_CONTEXT : context, frame, this.options);
         return interpreter.visitLexicalNode(node, null);
      } catch (JexlException xjexl) {
         if (this.silent) {
            if (this.logger.isWarnEnabled()) {
               this.logger.warn(xjexl.getMessage(), xjexl.getCause());
            }

            return null;
         } else {
            throw xjexl.clean();
         }
      }
   }

   @Override
   public Object getProperty(Object bean, String expr) {
      return this.getProperty(null, bean, expr);
   }

   @Override
   public JexlUberspect getUberspect() {
      return this.uberspect;
   }

   protected Set<List<String>> getVariables(ASTJexlScript script) {
      Engine.VarCollector collector = this.varCollector();
      this.getVariables(script, script, collector);
      return collector.collected();
   }

   protected void getVariables(ASTJexlScript script, JexlNode node, Engine.VarCollector collector) {
      if (node instanceof ASTIdentifier) {
         JexlNode parent = node.jjtGetParent();
         if (parent instanceof ASTMethodNode || parent instanceof ASTFunctionNode) {
            collector.collect(null);
            return;
         }

         ASTIdentifier identifier = (ASTIdentifier)node;
         int symbol = identifier.getSymbol();
         if (symbol >= 0 && script != null && !script.isCapturedSymbol(symbol)) {
            collector.collect(null);
         } else {
            collector.collect(identifier);
            collector.add(identifier.getName());
         }
      } else if (node instanceof ASTIdentifierAccess) {
         JexlNode parent = node.jjtGetParent();
         if (parent instanceof ASTMethodNode || parent instanceof ASTFunctionNode) {
            collector.collect(null);
            return;
         }

         if (collector.isCollecting()) {
            collector.add(((ASTIdentifierAccess)node).getName());
         }
      } else if (node instanceof ASTArrayAccess && collector.mode > 0) {
         int num = node.jjtGetNumChildren();
         boolean collecting = collector.isCollecting();

         for (int i = 0; i < num; i++) {
            JexlNode child = node.jjtGetChild(i);
            if (collecting && child.isConstant()) {
               boolean collect = collector.mode > 1 || child instanceof ASTStringLiteral || child instanceof ASTNumberLiteral;
               if (collect) {
                  String image = child.toString();
                  collector.add(image);
               }
            } else {
               collecting = false;
               collector.collect(null);
               this.getVariables(script, child, collector);
               collector.collect(null);
            }
         }
      } else {
         int num = node.jjtGetNumChildren();

         for (int i = 0; i < num; i++) {
            this.getVariables(script, node.jjtGetChild(i), collector);
         }

         collector.collect(null);
      }
   }

   @Override
   public Object invokeMethod(Object obj, String meth, Object... args) {
      JexlException xjexl = null;
      Object result = null;
      JexlInfo info = this.createInfo();

      try {
         JexlMethod method = this.uberspect.getMethod(obj, meth, args);
         if (method == null && this.arithmetic.narrowArguments(args)) {
            method = this.uberspect.getMethod(obj, meth, args);
         }

         if (method != null) {
            result = method.invoke(obj, args);
         } else {
            xjexl = new JexlException.Method(info, meth, args);
         }
      } catch (JexlException xany) {
         xjexl = xany;
      } catch (Exception xany) {
         xjexl = new JexlException.Method(info, meth, args, xany);
      }

      if (xjexl != null) {
         if (!this.silent) {
            throw xjexl.clean();
         }

         if (this.logger.isWarnEnabled()) {
            this.logger.warn(xjexl.getMessage(), xjexl.getCause());
         }
      }

      return result;
   }

   @Override
   public boolean isCancellable() {
      return this.cancellable;
   }

   @Override
   public boolean isDebug() {
      return this.debug;
   }

   @Override
   public boolean isSilent() {
      return this.silent;
   }

   @Override
   public boolean isStrict() {
      return this.strict;
   }

   @Override
   public <T> T newInstance(Class<? extends T> clazz, Object... args) {
      return (T)clazz.cast(this.doCreateInstance(clazz, args));
   }

   @Override
   public Object newInstance(String clazz, Object... args) {
      return this.doCreateInstance(clazz, args);
   }

   @Override
   public JexlUberspect.ClassConstantResolver createConstantResolver(Collection<String> imports) {
      return imports != null && !imports.isEmpty() ? new FqcnResolver(this.classNameSolver).importPackages(imports) : this.classNameSolver;
   }

   public JexlOptions optionsSet(JexlOptions opts) {
      if (opts != null) {
         opts.set(this.options);
      }

      return opts;
   }

   protected ASTJexlScript parse(JexlInfo info, JexlFeatures parsingf, String src, Scope scope) {
      boolean cached = src.length() < this.cacheThreshold && this.cache != null;
      JexlFeatures features = parsingf != null ? parsingf : DEFAULT_FEATURES;
      Source source = cached ? new Source(features, Scope.getSymbolsMap(scope), src) : null;
      if (source != null) {
         Object c = this.cache.get(source);
         if (c instanceof ASTJexlScript) {
            return (ASTJexlScript)c;
         }
      }

      JexlInfo ninfo = info != null ? info : this.createInfo();
      JexlEngine se = this.putThreadEngine(this);

      ASTJexlScript script;
      try {
         if (this.parsing.compareAndSet(false, true)) {
            synchronized (this.parsing) {
               try {
                  script = this.parser.parse(ninfo, features, src, scope);
               } finally {
                  this.parsing.set(false);
               }
            }
         } else {
            script = this.parserFactory.get().parse(ninfo, features, src, scope);
         }

         if (source != null) {
            this.cache.put(source, script);
         }
      } finally {
         this.putThreadEngine(se);
      }

      return script;
   }

   protected ASTJexlScript jxltParse(JexlInfo info, boolean expr, String src, Scope scope) {
      synchronized (this.parsing) {
         return this.parser.jxltParse(info, expr ? this.expressionFeatures : this.scriptFeatures, src, scope);
      }
   }

   private void processPragmaModule(Map<String, Object> ns, String key, Object value, JexlInfo info, JexlContext context) {
      String module = key.substring("jexl.module.".length());
      if (module.isEmpty()) {
         if (this.logger.isWarnEnabled()) {
            this.logger.warn(module + ": invalid module declaration");
         }
      } else {
         this.withValueSet(value, o -> {
            if (!(o instanceof CharSequence)) {
               if (this.logger.isWarnEnabled()) {
                  this.logger.warn(module + ": unable to define module from " + value);
               }
            } else {
               String moduleSrc = o.toString();
               Object functor;
               if (context instanceof JexlContext.ModuleProcessor) {
                  JexlContext.ModuleProcessor processor = (JexlContext.ModuleProcessor)context;
                  functor = processor.processModule(this, info, module, moduleSrc);
               } else {
                  Object moduleObject = this.createExpression(info, moduleSrc).evaluate(context);
                  functor = moduleObject instanceof Script ? ((Script)moduleObject).execute(context) : moduleObject;
               }

               if (functor != null) {
                  ns.put(module, functor);
               } else {
                  ns.remove(module);
               }
            }
         });
      }
   }

   private void processPragmaNamespace(Map<String, Object> ns, String key, Object value) {
      if (value instanceof String) {
         String namespaceName = key.substring("jexl.namespace.".length());
         if (!namespaceName.isEmpty()) {
            String nsclass = value.toString();
            Class<?> clazz = this.uberspect.getClassByName(nsclass);
            if (clazz == null) {
               if (this.logger.isWarnEnabled()) {
                  this.logger.warn(key + ": unable to find class " + nsclass);
               }
            } else {
               ns.put(namespaceName, clazz);
            }
         }
      } else if (this.logger.isWarnEnabled()) {
         this.logger.warn(key + ": ambiguous declaration " + value);
      }
   }

   protected void processPragmas(ASTJexlScript script, JexlContext context, JexlOptions opts) {
      Map<String, Object> pragmas = script.getPragmas();
      if (pragmas != null && !pragmas.isEmpty()) {
         JexlContext.PragmaProcessor processor = context instanceof JexlContext.PragmaProcessor ? (JexlContext.PragmaProcessor)context : null;
         Map<String, Object> ns = null;

         for (Entry<String, Object> pragma : pragmas.entrySet()) {
            String key = pragma.getKey();
            Object value = pragma.getValue();
            if ("jexl.options".equals(key)) {
               if (value instanceof String) {
                  String[] vs = value.toString().split(" ");
                  opts.setFlags(vs);
               }
            } else if ("jexl.import".equals(key)) {
               Set<String> is = new LinkedHashSet<>();
               this.withValueSet(value, o -> {
                  if (o instanceof String) {
                     is.add(o.toString());
                  }
               });
               if (!is.isEmpty()) {
                  opts.setImports(is);
               }
            } else if (key.startsWith("jexl.namespace.")) {
               if (ns == null) {
                  ns = new LinkedHashMap<>();
               }

               this.processPragmaNamespace(ns, key, value);
               if (!ns.isEmpty()) {
                  opts.setNamespaces(ns);
               }
            } else if (key.startsWith("jexl.module.")) {
               if (ns == null) {
                  ns = new LinkedHashMap<>();
               }

               this.processPragmaModule(ns, key, value, script.jexlInfo(), context);
               if (!ns.isEmpty()) {
                  opts.setNamespaces(ns);
               }
            }

            if (processor != null) {
               processor.processPragma(opts, key, value);
            }
         }
      }
   }

   protected JexlEngine putThreadEngine(JexlEngine jexl) {
      JexlEngine pjexl = ENGINE.get();
      ENGINE.set(jexl);
      return pjexl;
   }

   protected JexlContext.ThreadLocal putThreadLocal(JexlContext.ThreadLocal tls) {
      JexlContext.ThreadLocal local = CONTEXT.get();
      CONTEXT.set(tls);
      return local;
   }

   @Override
   public void setClassLoader(ClassLoader classLoader) {
      ClassLoader loader = classLoader == null ? JexlUberspect.class.getClassLoader() : classLoader;
      this.uberspect.setClassLoader(loader);
      if (this.functions != null) {
         for (String name : new ArrayList<>(this.functions.keySet())) {
            Object functor = this.functions.get(name);
            if (functor instanceof Class) {
               Class<?> fclass = (Class<?>)functor;

               try {
                  Class<?> nclass = loader.loadClass(fclass.getName());
                  if (nclass != fclass) {
                     this.functions.put(name, nclass);
                  }
               } catch (ClassNotFoundException xany) {
                  this.functions.put(name, fclass.getName());
               }
            }
         }
      }

      this.metaCache.clearCaches();
   }

   @Override
   public void setProperty(JexlContext context, Object bean, String expr, Object value) {
      String src = this.trimSource(expr);
      src = "#0" + (src.charAt(0) == '[' ? "" : ".") + src + "=#1";

      try {
         Scope scope = new Scope(null, "#0", "#1");
         ASTJexlScript script = this.parse(this.createInfo(), PROPERTY_FEATURES, src, scope);
         JexlNode node = script.jjtGetChild(0);
         Frame frame = script.createFrame(bean, value);
         Interpreter interpreter = this.createInterpreter(context != null ? context : EMPTY_CONTEXT, frame, this.options);
         interpreter.visitLexicalNode(node, null);
      } catch (JexlException xjexl) {
         if (this.silent) {
            if (this.logger.isWarnEnabled()) {
               this.logger.warn(xjexl.getMessage(), xjexl.getCause());
            }
         } else {
            throw xjexl.clean();
         }
      }
   }

   @Override
   public void setProperty(Object bean, String expr, Object value) {
      this.setProperty(null, bean, expr, value);
   }

   protected String trimSource(CharSequence str) {
      if (str == null) {
         return null;
      }

      int start = 0;
      int end = str.length();
      if (end <= 0) {
         return "";
      }

      while (start < end && Character.isSpaceChar(str.charAt(start))) {
         start++;
      }

      while (end > start && Character.isSpaceChar(str.charAt(end - 1))) {
         end--;
      }

      return str.subSequence(start, end).toString();
   }

   protected Engine.VarCollector varCollector() {
      return new Engine.VarCollector(this.collectMode);
   }

   private void withValueSet(Object value, Consumer<Object> consumer) {
      for (Object o : value instanceof Set ? (Set)value : Collections.singleton(value)) {
         consumer.accept(o);
      }
   }

   protected JexlCache<Source, Object> createCache(int capacity) {
      return capacity < 0 ? this.cache : (capacity > 0 ? this.metaCache.createCache(capacity) : null);
   }

   private static final class UberspectHolder {
      static final Uberspect UBERSPECT = new Uberspect(LogFactory.getLog(JexlEngine.class), JexlUberspect.JEXL_STRATEGY, JexlPermissions.parse());
   }

   protected static class VarCollector {
      private final Set<List<String>> refs = new LinkedHashSet<>();
      private List<String> ref = new ArrayList<>();
      private JexlNode root;
      final int mode;

      protected VarCollector(int constaa) {
         this.mode = constaa;
      }

      public void add(String name) {
         this.ref.add(name);
      }

      public void collect(JexlNode node) {
         if (!this.ref.isEmpty()) {
            this.refs.add(this.ref);
            this.ref = new ArrayList<>();
         }

         this.root = node;
      }

      public Set<List<String>> collected() {
         return this.refs;
      }

      public boolean isCollecting() {
         return this.root instanceof ASTIdentifier;
      }
   }
}
