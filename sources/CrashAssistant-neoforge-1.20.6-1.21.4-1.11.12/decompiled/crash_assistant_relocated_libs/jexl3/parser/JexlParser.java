package crash_assistant_relocated_libs.jexl3.parser;

import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlFeatures;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.JxltEngine;
import crash_assistant_relocated_libs.jexl3.internal.LexicalScope;
import crash_assistant_relocated_libs.jexl3.internal.Scope;
import crash_assistant_relocated_libs.jexl3.internal.TemplateEngine;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public abstract class JexlParser extends StringParser implements JexlScriptParser {
   public static final String PRAGMA_OPTIONS = "jexl.options";
   public static final String PRAGMA_JEXLNS = "jexl.namespace.";
   public static final String PRAGMA_MODULE = "jexl.module.";
   public static final String PRAGMA_IMPORT = "jexl.import";
   private static final Set<Class<? extends JexlNode>> ASSIGN_NODES = new HashSet<>(
      Arrays.asList(
         ASTAssignment.class,
         ASTSetAddNode.class,
         ASTSetSubNode.class,
         ASTSetMultNode.class,
         ASTSetDivNode.class,
         ASTSetModNode.class,
         ASTSetAndNode.class,
         ASTSetOrNode.class,
         ASTSetXorNode.class,
         ASTSetShiftLeftNode.class,
         ASTSetShiftRightNode.class,
         ASTSetShiftRightUnsignedNode.class,
         ASTIncrementGetNode.class,
         ASTDecrementGetNode.class,
         ASTGetDecrementNode.class,
         ASTGetIncrementNode.class
      )
   );
   protected final FeatureController featureController;
   protected JexlInfo info;
   protected String source;
   protected final AtomicReference<Scope> scopeReference;
   protected final Deque<Scope> scopes;
   protected Map<String, Object> pragmas;
   protected final AtomicReference<JexlUberspect.ClassConstantResolver> fqcnResolver;
   protected final List<String> imports;
   protected boolean autoSemicolon = true;
   protected Set<String> namespaces;
   protected AtomicInteger loopCount;
   protected final Deque<Integer> loopCounts;
   protected final AtomicReference<JexlParser.LexicalUnit> blockReference;
   protected final Deque<JexlParser.LexicalUnit> blocks;
   protected final Map<JexlParser.LexicalUnit, Scope> blockScopes;
   protected final JexlParser parent;
   public static final Object NIL = new Object() {
      @Override
      public String toString() {
         return "null";
      }
   };
   public static final Object DFLT = new Object() {
      @Override
      public String toString() {
         return "default";
      }
   };
   public static final Object NAN = new Object() {
      @Override
      public String toString() {
         return "NaN";
      }
   };

   protected static Token errorToken(Token... tokens) {
      for (Token token : tokens) {
         if (token != null && token.image != null && !token.image.isEmpty()) {
            return token;
         }
      }

      return null;
   }

   static Token assignToken(Token src, Token dest) {
      if (dest == null) {
         return src;
      }

      if (src != null) {
         dest.beginLine = src.beginLine;
         dest.beginColumn = src.beginColumn;
         dest.endLine = src.endLine;
         dest.endColumn = src.endColumn;
         dest.image = src.image;
         dest.kind = src.kind;
         dest.next = src.next;
         dest.specialToken = src.specialToken;
      }

      return dest;
   }

   protected static String readSourceLine(String src, int lineno) {
      String msg = "";
      if (src != null && lineno >= 0) {
         try {
            BufferedReader reader = new BufferedReader(new StringReader(src));

            for (int l = 0; l < lineno; l++) {
               msg = reader.readLine();
            }
         } catch (IOException var5) {
         }
      }

      return msg;
   }

   protected static String stringify(Iterable<String> lstr) {
      return String.join(".", lstr);
   }

   void addImport(String importName) {
      if (importName != null && !importName.isEmpty() && !this.imports.contains(importName)) {
         this.imports.add(importName);
      }
   }

   Object resolveConstant(String name) {
      JexlUberspect.ClassConstantResolver resolver = this.fqcnResolver.get();
      if (resolver == null) {
         JexlEngine engine = JexlEngine.getThreadEngine();
         if (engine instanceof JexlUberspect.ConstantResolverFactory) {
            resolver = ((JexlUberspect.ConstantResolverFactory)engine).createConstantResolver(this.imports);
            this.fqcnResolver.set(resolver);
         }
      }

      return resolver != null ? resolver.resolveConstant(name) : JexlEngine.TRY_FAILED;
   }

   protected JexlParser() {
      this(null);
   }

   protected JexlParser(JexlParser parser) {
      this.info = null;
      this.source = null;
      if (parser != null) {
         this.parent = parser;
         this.featureController = parser.featureController;
         this.scopeReference = parser.scopeReference;
         this.scopes = parser.scopes;
         this.pragmas = parser.pragmas;
         this.namespaces = parser.namespaces;
         this.loopCount = parser.loopCount;
         this.loopCounts = parser.loopCounts;
         this.blockReference = parser.blockReference;
         this.blocks = parser.blocks;
         this.blockScopes = parser.blockScopes;
         this.fqcnResolver = parser.fqcnResolver;
         this.imports = parser.imports;
         this.autoSemicolon = parser.autoSemicolon;
      } else {
         this.parent = null;
         this.featureController = new FeatureController(JexlEngine.DEFAULT_FEATURES);
         this.scopeReference = new AtomicReference<>();
         this.blockReference = new AtomicReference<>();
         this.fqcnResolver = new AtomicReference<>();
         this.loopCount = new AtomicInteger();
         this.scopes = new ArrayDeque<>();
         this.loopCounts = new ArrayDeque<>();
         this.blocks = new ArrayDeque<>();
         this.blockScopes = new IdentityHashMap<>();
         this.imports = new ArrayList<>();
      }
   }

   static Object switchCode(Object value) {
      if (value == null) {
         return NIL;
      } else {
         return value instanceof Double && ((Double)value).isNaN() ? NAN : value;
      }
   }

   protected JexlParser.SwitchSet switchSet() {
      return new JexlParser.SwitchSet();
   }

   public void allowRegisters(boolean registers) {
      this.featureController.setFeatures(new JexlFeatures(this.featureController.getFeatures()).register(registers));
   }

   protected boolean allowVariable(String image) {
      JexlFeatures features = this.getFeatures();
      return !features.supportsLocalVar() ? false : !features.isReservedName(image);
   }

   protected void checkLambda(Token token) {
      String arrow = token.image;
      if ("->".equals(arrow)) {
         if (!this.getFeatures().supportsThinArrow()) {
            this.throwFeatureException(16, token);
         }
      } else {
         if ("=>".equals(arrow) && !this.getFeatures().supportsFatArrow()) {
            this.throwFeatureException(17, token);
         }
      }
   }

   protected String checkVariable(ASTIdentifier identifier, String name) {
      Scope scope = this.scopeReference.get();
      if (scope != null) {
         Integer symbol = scope.getSymbol(name);
         if (symbol != null) {
            identifier.setLexical(scope.isLexical(symbol));
            boolean declared = true;
            if (scope.isCapturedSymbol(symbol)) {
               identifier.setCaptured(true);
            } else {
               JexlParser.LexicalUnit unit = this.getUnit();
               declared = unit.hasSymbol(symbol);
               if (!declared) {
                  for (JexlParser.LexicalUnit u : this.blocks) {
                     if (u.hasSymbol(symbol)) {
                        unit = u;
                        declared = true;
                        break;
                     }
                  }
               }

               if (declared) {
                  if (unit.isConstant(symbol)) {
                     identifier.setConstant(true);
                  }
               } else if (this.info instanceof JexlNode.Info) {
                  declared = this.isSymbolDeclared((JexlNode.Info)this.info, symbol);
               }
            }

            identifier.setSymbol(symbol, name);
            if (!declared) {
               if (this.getFeatures().isLexicalShade()) {
                  throw new JexlException.Parsing(this.info, name + ": variable is not declared").clean();
               }

               identifier.setShaded(true);
            }
         }
      }

      return name;
   }

   protected void cleanup(JexlFeatures features) {
      this.info = null;
      this.source = null;
      if (this.parent == null) {
         this.scopeReference.set(null);
         this.scopes.clear();
         this.pragmas = null;
         this.namespaces = null;
         this.fqcnResolver.set(null);
         this.imports.clear();
         this.loopCounts.clear();
         this.loopCount.set(0);
         this.blocks.clear();
         this.blockReference.set(null);
         this.blockScopes.clear();
         this.setFeatures(features);
      }
   }

   protected void controlPragmaAnywhere() {
      JexlFeatures features = this.getFeatures();
      if (features.supportsPragma() && !features.supportsPragmaAnywhere()) {
         this.featureController.setFeatures(new JexlFeatures(this.featureController.getFeatures()).pragma(false));
      }
   }

   protected void declareFunction(ASTVar variable, Token token) {
      String name = token.image;
      Scope scope = this.scopeReference.get();
      if (scope == null) {
         scope = new Scope(null);
         this.scopeReference.set(scope);
      }

      int symbol = scope.declareVariable(name);
      variable.setSymbol(symbol, name);
      variable.setLexical(true);
      if (scope.isCapturedSymbol(symbol)) {
         variable.setCaptured(true);
      }

      if (this.declareSymbol(symbol)) {
         scope.addLexical(symbol);
         JexlParser.LexicalUnit block = this.getUnit();
         block.setConstant(symbol);
      } else {
         if (this.getFeatures().isLexical()) {
            throw new JexlException(variable, name + ": variable is already declared");
         }

         variable.setRedefined(true);
      }
   }

   protected void declareParameter(Token token, boolean lexical, boolean constant) {
      String identifier = token.image;
      if (!this.allowVariable(identifier)) {
         this.throwFeatureException(2, token);
      }

      Scope scope = this.scopeReference.get();
      if (scope == null) {
         scope = new Scope(null, (String[])null);
         this.scopeReference.set(scope);
      }

      int symbol = scope.declareParameter(identifier);
      JexlParser.LexicalUnit block = this.getUnit();
      if (!block.declareSymbol(symbol)) {
         if (lexical || this.getFeatures().isLexical()) {
            JexlInfo xinfo = this.info.at(token.beginLine, token.beginColumn);
            throw new JexlException.Parsing(xinfo, identifier + ": parameter is already declared").clean();
         }
      } else if (lexical) {
         scope.addLexical(symbol);
         if (constant) {
            block.setConstant(symbol);
         }
      }
   }

   protected void declarePragma(String key, Object value) {
      JexlFeatures features = this.getFeatures();
      if (!features.supportsPragma()) {
         this.throwFeatureException(11, this.getToken(0));
      }

      if ("jexl.import".equals(key) && !features.supportsImportPragma()) {
         this.throwFeatureException(20, this.getToken(0));
      }

      if (this.pragmas == null) {
         this.pragmas = new TreeMap<>();
      }

      String[] nsprefixes = new String[]{"jexl.namespace.", "jexl.module."};

      for (String nsprefix : nsprefixes) {
         if (key.startsWith(nsprefix)) {
            if (!features.supportsNamespacePragma()) {
               this.throwFeatureException(18, this.getToken(0));
            }

            String nsname = key.substring(nsprefix.length());
            if (!nsname.isEmpty()) {
               if (this.namespaces == null) {
                  this.namespaces = new HashSet<>();
               }

               this.namespaces.add(nsname);
            }
            break;
         }
      }

      if (value == null) {
         this.pragmas.putIfAbsent(key, null);
      } else {
         this.pragmas.merge(key, value, (previous, newValue) -> {
            if (previous instanceof Set) {
               ((Set)previous).add(newValue);
               return (Object)previous;
            } else {
               Set<Object> values = new LinkedHashSet<>();
               values.add(previous);
               values.add(newValue);
               return values;
            }
         });
      }
   }

   private boolean declareSymbol(int symbol) {
      for (JexlParser.LexicalUnit lu : this.blocks) {
         if (lu.hasSymbol(symbol)) {
            return false;
         }

         if (lu instanceof ASTJexlLambda) {
            break;
         }
      }

      JexlParser.LexicalUnit block = this.getUnit();
      return block == null || block.declareSymbol(symbol);
   }

   protected void declareVariable(ASTVar variable, Token token, boolean lexical, boolean constant) {
      String name = token.image;
      if (!this.allowVariable(name)) {
         this.throwFeatureException(2, token);
      }

      Scope scope = this.scopeReference.get();
      if (scope == null) {
         scope = new Scope(null);
         this.scopeReference.set(scope);
      }

      int symbol = scope.declareVariable(name);
      variable.setSymbol(symbol, name);
      variable.setLexical(lexical);
      variable.setConstant(constant);
      if (scope.isCapturedSymbol(symbol)) {
         variable.setCaptured(true);
      }

      if (!this.declareSymbol(symbol)) {
         if (lexical || scope.isLexical(symbol) || this.getFeatures().isLexical()) {
            JexlInfo location = this.info.at(token.beginLine, token.beginColumn);
            throw new JexlException.Parsing(location, name + ": variable is already declared").clean();
         }

         variable.setRedefined(true);
      } else if (lexical) {
         scope.addLexical(symbol);
         if (constant) {
            this.getUnit().setConstant(symbol);
         }
      }
   }

   protected JexlFeatures getFeatures() {
      return this.featureController.getFeatures();
   }

   protected Scope getScope() {
      return this.scopeReference.get();
   }

   protected abstract Token getToken(int var1);

   protected JexlParser.LexicalUnit getUnit() {
      return this.blockReference.get();
   }

   protected void Identifier(boolean top) throws ParseException {
   }

   private boolean isConstant(int symbol) {
      if (symbol >= 0) {
         JexlParser.LexicalUnit block = this.getUnit();
         if (block != null && block.hasSymbol(symbol)) {
            return block.isConstant(symbol);
         }

         Scope blockScope = this.blockScopes.get(block);
         int lexical = symbol;

         for (JexlParser.LexicalUnit unit : this.blocks) {
            Scope unitScope = this.blockScopes.get(unit);
            if (blockScope != unitScope) {
               int declared = blockScope != null ? blockScope.getCaptureDeclaration(lexical) : -1;
               if (declared >= 0) {
                  lexical = declared;
               }

               if (unitScope != null) {
                  blockScope = unitScope;
               }
            }

            if (unit.hasSymbol(lexical)) {
               return unit.isConstant(lexical);
            }
         }
      }

      return false;
   }

   private boolean isNamespace(String name) {
      if (!"jexl".equals(name) && !"$jexl".equals(name)) {
         Set<String> ns = this.namespaces;
         return ns != null && ns.contains(name) ? true : this.getFeatures().namespaceTest().test(name);
      } else {
         return true;
      }
   }

   protected boolean isNamespaceFuncall(Token ns, Token colon, Token fun, Token paren) {
      if (!":".equals(colon.image)) {
         return false;
      } else if (!"(".equals(paren.image)) {
         return false;
      } else if (this.featureController.getFeatures().supportsNamespaceIdentifier()) {
         return colon.beginColumn - 1 == ns.endColumn && colon.endColumn == fun.beginColumn - 1;
      } else {
         return !this.isVariable(ns.image) && !this.isVariable(fun.image)
            ? true
            : colon.beginColumn - 1 == ns.endColumn && (colon.endColumn == fun.beginColumn - 1 || this.isNamespace(ns.image));
      }
   }

   private boolean isSymbolDeclared(JexlNode.Info info, int symbol) {
      for (JexlNode walk = info.getNode(); walk != null; walk = walk.jjtGetParent()) {
         if (walk instanceof JexlParser.LexicalUnit) {
            LexicalScope scope = ((JexlParser.LexicalUnit)walk).getLexicalScope();
            if (scope != null && scope.hasSymbol(symbol)) {
               return true;
            }

            if (walk instanceof ASTJexlLambda) {
               break;
            }
         }
      }

      return false;
   }

   protected boolean isVariable(String name) {
      Scope scope = this.scopeReference.get();
      return scope != null && scope.getSymbol(name) != null;
   }

   protected boolean isAmbiguousStatement(int semicolon) {
      if (this.autoSemicolon) {
         Token current = this.getToken(0);
         Token next = this.getToken(1);
         if (current != null && next != null && current.endLine != next.beginLine) {
            return false;
         }
      }

      return !this.getFeatures().supportsAmbiguousStatement();
   }

   protected void jjtreeCloseNodeScope(JexlNode node) {
      if (node instanceof ASTAmbiguous) {
         this.throwAmbiguousException(node);
      }

      if (node instanceof ASTJexlScript) {
         if (node instanceof ASTJexlLambda && !this.getFeatures().supportsLambda()) {
            this.throwFeatureException(8, node.jexlInfo());
         }

         ASTJexlScript script = (ASTJexlScript)node;
         Scope scope = this.scopeReference.get();
         if (script.getScope() != scope) {
            script.setScope(scope);
         }
      } else if (ASSIGN_NODES.contains(node.getClass())) {
         JexlNode lv = node.jjtGetChild(0);
         if (!lv.isLeftValue()) {
            JexlInfo xinfo = lv.jexlInfo();
            xinfo = this.info.at(xinfo.getLine(), xinfo.getColumn());
            String msg = readSourceLine(this.source, xinfo.getLine());
            throw new JexlException.Assignment(xinfo, msg).clean();
         }

         if (lv instanceof ASTIdentifier && !(lv instanceof ASTVar)) {
            ASTIdentifier varName = (ASTIdentifier)lv;
            if (this.isConstant(varName.getSymbol())) {
               JexlInfo xinfo = lv.jexlInfo();
               xinfo = this.info.at(xinfo.getLine(), xinfo.getColumn());
               throw new JexlException.Assignment(xinfo, varName.getName()).clean();
            }
         }
      }

      this.featureController.controlNode(node);
   }

   @Override
   public ASTJexlScript jxltParse(JexlInfo info, JexlFeatures features, String src, Scope scope) {
      JexlFeatures previous = this.getFeatures();

      try {
         return new Parser(this).parse(info, features, src, scope);
      } catch (JexlException ex) {
         this.cleanup(previous);
         throw ex;
      }
   }

   static JxltEngine.Expression parseInterpolation(JexlInfo info, String src, Scope scope) {
      JexlEngine jexl = JexlEngine.getThreadEngine();
      if (jexl != null) {
         JxltEngine jxlt = jexl.createJxltEngine(true, -1, '$', '#');
         if (jxlt instanceof TemplateEngine) {
            return ((TemplateEngine)jxlt).createExpression(info, src, scope);
         }
      }

      throw new IllegalStateException("engine is not a accessible");
   }

   protected void jjtreeOpenNodeScope(JexlNode node) {
   }

   protected void beginLambda(ASTJexlScript jjtThis) {
      jjtThis.setFeatures(this.getFeatures());
      this.pushScope();
      this.pushUnit(jjtThis);
   }

   protected void endLambda(ASTJexlScript jjtThis) {
      this.popUnit(jjtThis);
      this.popScope();
   }

   protected void popScope() {
      Scope scope = this.scopes.isEmpty() ? null : this.scopes.pop();
      this.scopeReference.set(scope);
      if (!this.loopCounts.isEmpty()) {
         this.loopCount.set(this.loopCounts.pop());
      }
   }

   protected void popUnit(JexlParser.LexicalUnit unit) {
      JexlParser.LexicalUnit block = this.blockReference.get();
      if (block == unit) {
         this.blockScopes.remove(unit);
         this.blockReference.set(this.blocks.isEmpty() ? null : this.blocks.pop());
      }
   }

   protected void pushScope() {
      Scope scope = this.scopeReference.get();
      if (scope != null) {
         this.scopes.push(scope);
      }

      scope = new Scope(scope, (String[])null);
      this.scopeReference.set(scope);
      this.loopCounts.push(this.loopCount.getAndSet(0));
   }

   protected void pushUnit(JexlParser.LexicalUnit unit) {
      Scope scope = this.scopeReference.get();
      this.blockScopes.put(unit, scope);
      JexlParser.LexicalUnit block = this.blockReference.get();
      if (block != null) {
         this.blocks.push(block);
      }

      this.blockReference.set(unit);
   }

   protected void pushLoop() {
      this.loopCounts.push(this.loopCount.getAndSet(0));
   }

   protected void popLoop() {
      if (!this.loopCounts.isEmpty()) {
         this.loopCount.set(this.loopCounts.pop());
      }
   }

   protected void setFeatures(JexlFeatures features) {
      this.featureController.setFeatures(features);
   }

   protected void throwAmbiguousException(JexlNode node) {
      JexlInfo begin = node.jexlInfo(this.info.getName());
      Token t = this.getToken(0);
      JexlInfo end = this.info.at(t.beginLine, t.endColumn);
      String msg = readSourceLine(this.source, end.getLine());
      throw new JexlException.Ambiguous(begin, end, msg).clean();
   }

   protected void throwFeatureException(int feature, JexlInfo info) {
      String msg = info != null ? readSourceLine(this.source, info.getLine()) : null;
      throw new JexlException.Feature(info, feature, msg).clean();
   }

   protected void throwFeatureException(int feature, Token trigger) {
      Token token = trigger;
      if (token == null) {
         token = this.getToken(0);
         if (token == null) {
            throw new JexlException.Parsing(null, JexlFeatures.stringify(feature)).clean();
         }
      }

      JexlInfo xinfo = this.info.at(token.beginLine, token.beginColumn);
      this.throwFeatureException(feature, xinfo);
   }

   protected void throwParsingException(Token parsed) {
      JexlInfo xinfo = null;
      String msg = "unrecoverable state";
      Token token = parsed;
      if (token == null) {
         token = this.getToken(0);
      }

      if (token != null) {
         xinfo = this.info.at(token.beginLine, token.beginColumn);
         msg = token.image;
      }

      throw new JexlException.Parsing(xinfo, msg).clean();
   }

   public interface LexicalUnit {
      boolean declareSymbol(int var1);

      LexicalScope getLexicalScope();

      int getSymbolCount();

      boolean hasSymbol(int var1);

      boolean isConstant(int var1);

      void setConstant(int var1);
   }

   protected class SwitchSet extends LinkedHashSet<Object> {
      @Override
      public boolean add(Object value) {
         Object code = JexlParser.switchCode(value);
         if (!super.add(code)) {
            throw new JexlException.Parsing(JexlParser.this.info, "duplicate constant value: " + value);
         } else {
            return true;
         }
      }
   }
}
