package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.internal.Engine;
import crash_assistant_relocated_libs.jexl3.internal.SoftCache;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import crash_assistant_relocated_libs.jexl3.introspection.JexlSandbox;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import crash_assistant_relocated_libs.jexl3.parser.JexlScriptParser;
import crash_assistant_relocated_libs.logging.Log;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.function.Supplier;

public class JexlBuilder {
   private static JexlPermissions PERMISSIONS = JexlPermissions.SECURE;
   public static final JexlFeatures FULL = JexlFeatures.createDefault();
   private static JexlFeatures FEATURES = secureFeatures();
   protected static final int CACHE_THRESHOLD = 64;
   private JexlUberspect uberspect;
   private JexlUberspect.ResolverStrategy strategy;
   private JexlPermissions permissions;
   private JexlSandbox sandbox;
   private Log logger;
   private Boolean debug;
   private Boolean cancellable;
   private final JexlOptions options = new JexlOptions();
   private int collectMode = 1;
   private JexlArithmetic arithmetic;
   private int cache = -1;
   private IntFunction<JexlCache<?, ?>> cacheFactory = SoftCache::new;
   private Supplier<JexlScriptParser> parserFactory;
   private int stackOverflow = Integer.MAX_VALUE;
   private int cacheThreshold = 64;
   private Charset charset = Charset.defaultCharset();
   private ClassLoader loader;
   private JexlFeatures features;

   public static void setDefaultPermissions(JexlPermissions permissions) {
      PERMISSIONS = permissions == null ? JexlPermissions.SECURE : permissions;
   }

   public static void setDefaultFeatures(JexlFeatures features) {
      FEATURES = features == null ? secureFeatures() : features;
   }

   public static void setDefaultOptions(String... flags) {
      JexlOptions.setDefaultFlags(flags);
   }

   private static JexlFeatures secureFeatures() {
      return new JexlFeatures(FULL).newInstance(false).sideEffectGlobal(false).pragma(false).annotation(false).loops(true).lexical(true).lexicalShade(true);
   }

   public JexlBuilder() {
      this.permissions = PERMISSIONS;
      this.features = FEATURES == null ? null : new JexlFeatures(FEATURES);
   }

   public boolean antish() {
      return this.options.isAntish();
   }

   public JexlBuilder antish(boolean flag) {
      this.options.setAntish(flag);
      return this;
   }

   public JexlArithmetic arithmetic() {
      return this.arithmetic;
   }

   public JexlBuilder arithmetic(JexlArithmetic a) {
      this.arithmetic = a;
      this.options.setStrictArithmetic(a.isStrict());
      this.options.setMathContext(a.getMathContext());
      this.options.setMathScale(a.getMathScale());
      return this;
   }

   public JexlBuilder booleanLogical(boolean flag) {
      this.options.setBooleanLogical(flag);
      return this;
   }

   public int cache() {
      return this.cache;
   }

   public JexlBuilder cache(int size) {
      this.cache = size;
      return this;
   }

   public IntFunction<JexlCache<?, ?>> cacheFactory() {
      return this.cacheFactory;
   }

   public JexlBuilder cacheFactory(IntFunction<JexlCache<?, ?>> factory) {
      this.cacheFactory = factory;
      return this;
   }

   public Supplier<JexlScriptParser> parserFactory() {
      return this.parserFactory;
   }

   public JexlBuilder parserFactory(Supplier<JexlScriptParser> factory) {
      this.parserFactory = factory;
      return this;
   }

   public int cacheThreshold() {
      return this.cacheThreshold;
   }

   public JexlBuilder cacheThreshold(int length) {
      this.cacheThreshold = length > 0 ? length : 64;
      return this;
   }

   public Boolean cancellable() {
      return this.cancellable;
   }

   public JexlBuilder cancellable(boolean flag) {
      this.cancellable = flag;
      this.options.setCancellable(flag);
      return this;
   }

   public Charset charset() {
      return this.charset;
   }

   public JexlBuilder charset(Charset arg) {
      this.charset = arg;
      return this;
   }

   public boolean collectAll() {
      return this.collectMode != 0;
   }

   public JexlBuilder collectAll(boolean flag) {
      return this.collectMode(flag ? 1 : 0);
   }

   public int collectMode() {
      return this.collectMode;
   }

   public JexlBuilder collectMode(int mode) {
      this.collectMode = mode;
      return this;
   }

   public JexlEngine create() {
      return new Engine(this);
   }

   public Boolean debug() {
      return this.debug;
   }

   public JexlBuilder debug(boolean flag) {
      this.debug = flag;
      return this;
   }

   public JexlFeatures features() {
      return this.features;
   }

   public JexlBuilder features(JexlFeatures f) {
      this.features = f;
      if (this.features != null) {
         if (this.features.isLexical()) {
            this.options.setLexical(true);
         }

         if (this.features.isLexicalShade()) {
            this.options.setLexicalShade(true);
         }
      }

      return this;
   }

   public Collection<String> imports() {
      return this.options.getImports();
   }

   public JexlBuilder imports(Collection<String> imports) {
      this.options.setImports(imports);
      return this;
   }

   public JexlBuilder imports(String... imports) {
      return this.imports(Arrays.asList(imports));
   }

   @Deprecated
   public boolean lexical() {
      return this.options.isLexical();
   }

   public JexlBuilder lexical(boolean flag) {
      this.options.setLexical(flag);
      return this;
   }

   @Deprecated
   public boolean lexicalShade() {
      return this.options.isLexicalShade();
   }

   public JexlBuilder lexicalShade(boolean flag) {
      this.options.setLexicalShade(flag);
      return this;
   }

   public ClassLoader loader() {
      return this.loader;
   }

   @Deprecated
   public JexlBuilder loader(Charset arg) {
      return this.charset(arg);
   }

   public JexlBuilder loader(ClassLoader l) {
      this.loader = l;
      return this;
   }

   public Log logger() {
      return this.logger;
   }

   public JexlBuilder logger(Log log) {
      this.logger = log;
      return this;
   }

   public Map<String, Object> namespaces() {
      return this.options.getNamespaces();
   }

   public JexlBuilder namespaces(Map<String, Object> ns) {
      this.options.setNamespaces(ns);
      return this;
   }

   public JexlOptions options() {
      return this.options;
   }

   public JexlPermissions permissions() {
      return this.permissions;
   }

   public JexlBuilder permissions(JexlPermissions p) {
      this.permissions = p;
      return this;
   }

   public Boolean safe() {
      return this.options.isSafe();
   }

   public JexlBuilder safe(boolean flag) {
      this.options.setSafe(flag);
      return this;
   }

   public JexlSandbox sandbox() {
      return this.sandbox;
   }

   public JexlBuilder sandbox(JexlSandbox box) {
      this.sandbox = box;
      return this;
   }

   public Boolean silent() {
      return this.options.isSilent();
   }

   public JexlBuilder silent(boolean flag) {
      this.options.setSilent(flag);
      return this;
   }

   public int stackOverflow() {
      return this.stackOverflow;
   }

   public JexlBuilder stackOverflow(int size) {
      this.stackOverflow = size;
      return this;
   }

   public JexlUberspect.ResolverStrategy strategy() {
      return this.strategy;
   }

   public JexlBuilder strategy(JexlUberspect.ResolverStrategy rs) {
      this.strategy = rs;
      return this;
   }

   public Boolean strict() {
      return this.options.isStrict();
   }

   public JexlBuilder strict(boolean flag) {
      this.options.setStrict(flag);
      return this;
   }

   public JexlBuilder strictInterpolation(boolean flag) {
      this.options.setStrictInterpolation(flag);
      return this;
   }

   public JexlUberspect uberspect() {
      return this.uberspect;
   }

   public JexlBuilder uberspect(JexlUberspect u) {
      this.uberspect = u;
      return this;
   }
}
