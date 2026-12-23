package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlCache;
import crash_assistant_relocated_libs.jexl3.JexlContext;
import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.JexlFeatures;
import crash_assistant_relocated_libs.jexl3.JexlInfo;
import crash_assistant_relocated_libs.jexl3.JexlOptions;
import crash_assistant_relocated_libs.jexl3.JxltEngine;
import crash_assistant_relocated_libs.jexl3.parser.ASTJexlScript;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;
import crash_assistant_relocated_libs.jexl3.parser.StringParser;
import crash_assistant_relocated_libs.logging.Log;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class TemplateEngine extends JxltEngine {
   final JexlCache<Source, Object> cache;
   final Engine jexl;
   final Log logger;
   final char immediateChar;
   final char deferredChar;
   final boolean noscript;

   private static int append(StringBuilder strb, CharSequence expr, int position, char c) {
      strb.append(c);
      if (c != '"' && c != '\'') {
         return position;
      }

      int end = expr.length();
      boolean escape = false;

      int index;
      for (index = position + 1; index < end; index++) {
         char ec = expr.charAt(index);
         strb.append(ec);
         if (ec == '\\') {
            escape = !escape;
         } else if (escape) {
            escape = false;
         } else if (ec == c) {
            break;
         }
      }

      return index;
   }

   static JxltEngine.Exception createException(JexlInfo info, String action, TemplateEngine.TemplateExpression expr, java.lang.Exception xany) {
      StringBuilder strb = new StringBuilder("failed to ");
      strb.append(action);
      if (expr != null) {
         strb.append(" '");
         strb.append(expr);
         strb.append("'");
      }

      Throwable cause = xany.getCause();
      if (cause != null) {
         String causeMsg = cause.getMessage();
         if (causeMsg != null) {
            strb.append(", ");
            strb.append(causeMsg);
         }
      }

      return new JxltEngine.Exception(info, strb.toString(), xany);
   }

   static Iterator<CharSequence> readLines(final Reader reader) {
      if (!reader.markSupported()) {
         throw new IllegalArgumentException("mark support in reader required");
      } else {
         return new Iterator<CharSequence>() {
            private CharSequence next = this.doNext();

            private CharSequence doNext() {
               StringBuilder strb = new StringBuilder(64);
               boolean eol = false;

               int c;
               try {
                  while ((c = reader.read()) >= 0) {
                     if (eol) {
                        reader.reset();
                        break;
                     }

                     if (c == 10) {
                        eol = true;
                     }

                     strb.append((char)c);
                     reader.mark(1);
                  }
               } catch (IOException xio) {
                  return null;
               }

               return strb.length() > 0 ? strb : null;
            }

            @Override
            public boolean hasNext() {
               return this.next != null;
            }

            public CharSequence next() {
               CharSequence current = this.next;
               if (current != null) {
                  this.next = this.doNext();
               }

               return current;
            }
         };
      }
   }

   public TemplateEngine(Engine jexl, boolean noScript, int cacheSize, char immediate, char deferred) {
      this.jexl = jexl;
      this.logger = jexl.logger;
      this.cache = jexl.createCache(cacheSize);
      this.immediateChar = immediate;
      this.deferredChar = deferred;
      this.noscript = noScript;
   }

   @Override
   public void clearCache() {
      synchronized (this.cache) {
         this.cache.clear();
      }
   }

   @Override
   public JxltEngine.Expression createExpression(JexlInfo jexlInfo, String expression) {
      return this.createExpression(jexlInfo, expression, null);
   }

   public JxltEngine.Expression createExpression(JexlInfo jexlInfo, String expression, Scope scope) {
      JexlInfo info = jexlInfo == null ? this.jexl.createInfo() : jexlInfo;
      JxltEngine.Exception xuel = null;
      TemplateEngine.TemplateExpression stmt = null;
      JexlFeatures features = this.noscript ? this.jexl.expressionFeatures : this.jexl.scriptFeatures;
      boolean cached = this.cache != null && expression.length() < this.jexl.cacheThreshold;

      try {
         if (!cached) {
            stmt = this.parseExpression(info, expression, scope);
         } else {
            Source source = new Source(features, Scope.getSymbolsMap(scope), expression);
            Object c = this.cache.get(source);
            stmt = c instanceof TemplateEngine.TemplateExpression ? (TemplateEngine.TemplateExpression)c : null;
            if (stmt != null) {
               return stmt;
            }

            stmt = this.parseExpression(info, expression, scope);
            this.cache.put(source, stmt);
         }
      } catch (JexlException xjexl) {
         xuel = new JxltEngine.Exception(xjexl.getInfo(), "failed to parse '" + expression + "'", xjexl);
      }

      if (xuel != null) {
         if (!this.jexl.isSilent()) {
            throw xuel;
         }

         if (this.logger.isWarnEnabled()) {
            this.logger.warn(xuel.getMessage(), xuel.getCause());
         }

         stmt = null;
      }

      return stmt;
   }

   public TemplateScript createTemplate(JexlInfo info, String prefix, Reader source, String... parms) {
      return new TemplateScript(this, info, prefix, source, parms);
   }

   char getDeferredChar() {
      return this.deferredChar;
   }

   public Engine getEngine() {
      return this.jexl;
   }

   char getImmediateChar() {
      return this.immediateChar;
   }

   TemplateEngine.TemplateExpression parseExpression(JexlInfo info, String expr, Scope scope) {
      int size = expr.length();
      TemplateEngine.ExpressionBuilder builder = new TemplateEngine.ExpressionBuilder(0);
      StringBuilder strb = new StringBuilder(size);
      TemplateEngine.ParseState state = TemplateEngine.ParseState.CONST;
      int immediate1 = 0;
      int deferred1 = 0;
      int inner1 = 0;
      boolean nested = false;
      int inested = -1;
      int lineno = info.getLine();

      for (int column = 0; column < size; column++) {
         char c;
         c = expr.charAt(column);
         label97:
         switch (state) {
            case CONST:
               if (c == this.immediateChar) {
                  state = TemplateEngine.ParseState.IMMEDIATE0;
               } else if (c == this.deferredChar) {
                  inested = column;
                  state = TemplateEngine.ParseState.DEFERRED0;
               } else if (c == '\\') {
                  state = TemplateEngine.ParseState.ESCAPE;
               } else {
                  strb.append(c);
               }
               break;
            case IMMEDIATE0:
               if (c != '{') {
                  strb.append(this.immediateChar);
                  state = TemplateEngine.ParseState.CONST;
                  column--;
                  continue;
               }

               state = TemplateEngine.ParseState.IMMEDIATE1;
               if (strb.length() > 0) {
                  TemplateEngine.TemplateExpression cexpr = new TemplateEngine.ConstantExpression(strb.toString(), null);
                  builder.add(cexpr);
                  strb.delete(0, Integer.MAX_VALUE);
               }
               break;
            case DEFERRED0:
               if (c != '{') {
                  strb.append(this.deferredChar);
                  state = TemplateEngine.ParseState.CONST;
                  column--;
                  continue;
               }

               state = TemplateEngine.ParseState.DEFERRED1;
               if (strb.length() > 0) {
                  TemplateEngine.TemplateExpression cexpr = new TemplateEngine.ConstantExpression(strb.toString(), null);
                  builder.add(cexpr);
                  strb.delete(0, Integer.MAX_VALUE);
               }
               break;
            case IMMEDIATE1:
               if (c == '}') {
                  if (immediate1 > 0) {
                     immediate1--;
                     strb.append(c);
                  } else {
                     String src = this.escapeString(strb);
                     JexlInfo srcInfo = info.at(lineno, column);
                     TemplateEngine.TemplateExpression iexpr = new TemplateEngine.ImmediateExpression(
                        src, this.jexl.jxltParse(srcInfo, this.noscript, src, scope), null
                     );
                     builder.add(iexpr);
                     strb.delete(0, Integer.MAX_VALUE);
                     state = TemplateEngine.ParseState.CONST;
                  }
               } else if (!isIgnorable(c)) {
                  if (c == '{') {
                     immediate1++;
                  }

                  column = append(strb, expr, column, c);
               }
               break;
            case DEFERRED1:
               switch (c) {
                  case '"':
                  case '\'':
                     strb.append(c);
                     column = StringParser.readString(strb, expr, column + 1, c);
                     continue;
                  case '{':
                     if (expr.charAt(column - 1) == this.immediateChar) {
                        inner1++;
                        strb.deleteCharAt(strb.length() - 1);
                        nested = true;
                     } else {
                        deferred1++;
                        strb.append(c);
                     }
                     continue;
                  case '}':
                     if (deferred1 > 0) {
                        deferred1--;
                        strb.append(c);
                     } else if (inner1 > 0) {
                        inner1--;
                     } else {
                        String src = this.escapeString(strb);
                        JexlInfo srcInfo = info.at(lineno, column);
                        TemplateEngine.TemplateExpression dexpr;
                        if (nested) {
                           dexpr = new TemplateEngine.NestedExpression(
                              this.escapeString(expr.substring(inested, column + 1)), this.jexl.jxltParse(srcInfo, this.noscript, src, scope), scope
                           );
                        } else {
                           dexpr = new TemplateEngine.DeferredExpression(src, this.jexl.jxltParse(srcInfo, this.noscript, src, scope));
                        }

                        builder.add(dexpr);
                        strb.delete(0, Integer.MAX_VALUE);
                        nested = false;
                        state = TemplateEngine.ParseState.CONST;
                     }
                     break label97;
                  default:
                     if (!isIgnorable(c)) {
                        column = append(strb, expr, column, c);
                     }
                     break label97;
               }
            case ESCAPE:
               if (c == this.deferredChar) {
                  strb.append(this.deferredChar);
               } else if (c == this.immediateChar) {
                  strb.append(this.immediateChar);
               } else {
                  strb.append('\\');
                  strb.append(c);
               }

               state = TemplateEngine.ParseState.CONST;
               break;
            default:
               throw new UnsupportedOperationException("unexpected unified expression type");
         }

         if (c == '\n') {
            lineno++;
         }
      }

      if (state != TemplateEngine.ParseState.CONST) {
         switch (state) {
            case IMMEDIATE0:
               strb.append(this.immediateChar);
               break;
            case DEFERRED0:
               strb.append(this.deferredChar);
               break;
            case IMMEDIATE1:
            case DEFERRED1:
            default:
               throw new JxltEngine.Exception(info.at(lineno, 0), "malformed expression: " + expr, null);
            case ESCAPE:
               strb.append('\\');
               strb.append('\\');
         }
      }

      if (strb.length() > 0) {
         TemplateEngine.TemplateExpression cexpr = new TemplateEngine.ConstantExpression(strb.toString(), null);
         builder.add(cexpr);
      }

      return builder.build(this, null);
   }

   private String escapeString(CharSequence str) {
      return StringParser.escapeString(str, '\u0000');
   }

   private static boolean isIgnorable(char c) {
      return c == '\n' || c == '\r' || c == '\t' || c == '\f';
   }

   List<TemplateEngine.Block> readTemplate(String prefix, Reader source) {
      ArrayList<TemplateEngine.Block> blocks = new ArrayList<>();
      BufferedReader reader;
      if (source instanceof BufferedReader) {
         reader = (BufferedReader)source;
      } else {
         reader = new BufferedReader(source);
      }

      StringBuilder strb = new StringBuilder();
      TemplateEngine.BlockType type = null;
      Iterator<CharSequence> lines = readLines(reader);
      int lineno = 1;
      int start = 0;

      while (lines.hasNext()) {
         CharSequence line = lines.next();
         if (line == null) {
            break;
         }

         if (type == null) {
            int prefixLen = this.startsWith(line, prefix);
            if (prefixLen >= 0) {
               type = TemplateEngine.BlockType.DIRECTIVE;
               strb.append(line.subSequence(prefixLen, line.length()));
            } else {
               type = TemplateEngine.BlockType.VERBATIM;
               strb.append(line.subSequence(0, line.length()));
            }

            start = lineno;
         } else if (type == TemplateEngine.BlockType.DIRECTIVE) {
            int prefixLen = this.startsWith(line, prefix);
            if (prefixLen < 0) {
               TemplateEngine.Block directive = new TemplateEngine.Block(TemplateEngine.BlockType.DIRECTIVE, start, strb.toString());
               strb.delete(0, Integer.MAX_VALUE);
               blocks.add(directive);
               type = TemplateEngine.BlockType.VERBATIM;
               strb.append(line.subSequence(0, line.length()));
               start = lineno;
            } else {
               strb.append(line.subSequence(prefixLen, line.length()));
            }
         } else {
            int prefixLen = this.startsWith(line, prefix);
            if (prefixLen >= 0) {
               TemplateEngine.Block verbatim = new TemplateEngine.Block(TemplateEngine.BlockType.VERBATIM, start, strb.toString());
               strb.delete(0, Integer.MAX_VALUE);
               blocks.add(verbatim);
               type = TemplateEngine.BlockType.DIRECTIVE;
               strb.append(line.subSequence(prefixLen, line.length()));
               start = lineno;
            } else {
               strb.append(line.subSequence(0, line.length()));
            }
         }

         lineno++;
      }

      if (type != null && strb.length() > 0) {
         TemplateEngine.Block block = new TemplateEngine.Block(type, start, strb.toString());
         blocks.add(block);
      }

      blocks.trimToSize();
      return blocks;
   }

   int startsWith(CharSequence sequence, CharSequence pattern) {
      int length = sequence.length();
      int s = 0;

      while (s < length && Character.isSpaceChar(sequence.charAt(s))) {
         s++;
      }

      if (s < length && pattern.length() <= length - s) {
         CharSequence subSequence = sequence.subSequence(s, length);
         if (subSequence.subSequence(0, pattern.length()).equals(pattern)) {
            return s + pattern.length();
         }
      }

      return -1;
   }

   static final class Block {
      private final TemplateEngine.BlockType type;
      private final int line;
      private final String body;

      Block(TemplateEngine.BlockType theType, int theLine, String theBlock) {
         this.type = theType;
         this.line = theLine;
         this.body = theBlock;
      }

      String getBody() {
         return this.body;
      }

      int getLine() {
         return this.line;
      }

      TemplateEngine.BlockType getType() {
         return this.type;
      }

      void toString(StringBuilder strb, String prefix) {
         if (TemplateEngine.BlockType.VERBATIM == this.type) {
            strb.append(this.body);
         } else {
            Iterator<CharSequence> lines = TemplateEngine.readLines(new StringReader(this.body));

            while (lines.hasNext()) {
               strb.append(prefix).append(lines.next());
            }
         }
      }
   }

   enum BlockType {
      VERBATIM,
      DIRECTIVE;
   }

   final class CompositeExpression extends TemplateEngine.TemplateExpression {
      private final int meta;
      final TemplateEngine.TemplateExpression[] exprs;

      CompositeExpression(final int[] counters, final List<TemplateEngine.TemplateExpression> list, final TemplateEngine.TemplateExpression src) {
         super(src);
         this.exprs = list.toArray(new TemplateEngine.TemplateExpression[0]);
         this.meta = (counters[TemplateEngine.ExpressionType.DEFERRED.getIndex()] > 0 ? 2 : 0)
            | (counters[TemplateEngine.ExpressionType.IMMEDIATE.getIndex()] > 0 ? 1 : 0);
      }

      @Override
      public StringBuilder asString(StringBuilder strb) {
         for (TemplateEngine.TemplateExpression e : this.exprs) {
            e.asString(strb);
         }

         return strb;
      }

      @Override
      protected Object evaluate(Interpreter interpreter) {
         StringBuilder strb = new StringBuilder();

         for (TemplateEngine.TemplateExpression expr : this.exprs) {
            Object value = expr.evaluate(interpreter);
            if (value != null) {
               strb.append(value);
            }
         }

         return strb.toString();
      }

      @Override
      TemplateEngine.ExpressionType getType() {
         return TemplateEngine.ExpressionType.COMPOSITE;
      }

      @Override
      public Set<List<String>> getVariables() {
         Engine.VarCollector collector = TemplateEngine.this.jexl.varCollector();

         for (TemplateEngine.TemplateExpression expr : this.exprs) {
            expr.getVariables(collector);
         }

         return collector.collected();
      }

      @Override
      protected void getVariables(Engine.VarCollector collector) {
         for (TemplateEngine.TemplateExpression expr : this.exprs) {
            expr.getVariables(collector);
         }
      }

      @Override
      public boolean isImmediate() {
         return (this.meta & 2) == 0;
      }

      @Override
      protected TemplateEngine.TemplateExpression prepare(Interpreter interpreter) {
         if (this.source != this) {
            return this;
         }

         int size = this.exprs.length;
         TemplateEngine.ExpressionBuilder builder = new TemplateEngine.ExpressionBuilder(size);
         boolean eq = true;

         for (TemplateEngine.TemplateExpression expr : this.exprs) {
            TemplateEngine.TemplateExpression prepared = expr.prepare(interpreter);
            if (prepared != null) {
               builder.add(prepared);
            }

            eq &= expr == prepared;
         }

         return eq ? this : builder.build(TemplateEngine.this, this);
      }
   }

   final class ConstantExpression extends TemplateEngine.TemplateExpression {
      private final Object value;

      ConstantExpression(final Object val, final TemplateEngine.TemplateExpression source) {
         super(source);
         Objects.requireNonNull(val, "val");
         this.value = val instanceof String ? StringParser.buildTemplate((String)val, false) : val;
      }

      @Override
      public StringBuilder asString(StringBuilder strb) {
         if (this.value != null) {
            strb.append(this.value);
         }

         return strb;
      }

      @Override
      protected Object evaluate(Interpreter interpreter) {
         return this.value;
      }

      @Override
      TemplateEngine.ExpressionType getType() {
         return TemplateEngine.ExpressionType.CONSTANT;
      }
   }

   final class DeferredExpression extends TemplateEngine.JexlBasedExpression {
      DeferredExpression(final CharSequence expr, final JexlNode node) {
         super(expr, node, null);
      }

      @Override
      TemplateEngine.ExpressionType getType() {
         return TemplateEngine.ExpressionType.DEFERRED;
      }

      @Override
      protected void getVariables(Engine.VarCollector collector) {
      }

      @Override
      public boolean isImmediate() {
         return false;
      }

      @Override
      protected TemplateEngine.TemplateExpression prepare(Interpreter interpreter) {
         return TemplateEngine.this.new ImmediateExpression(this.expr, this.node, this.source);
      }
   }

   static final class ExpressionBuilder {
      private final int[] counts = new int[]{0, 0, 0};
      private final List<TemplateEngine.TemplateExpression> expressions;

      ExpressionBuilder(int size) {
         this.expressions = new ArrayList<>(size <= 0 ? 3 : size);
      }

      void add(TemplateEngine.TemplateExpression expr) {
         this.counts[expr.getType().getIndex()]++;
         this.expressions.add(expr);
      }

      TemplateEngine.TemplateExpression build(TemplateEngine el, TemplateEngine.TemplateExpression source) {
         int sum = 0;

         for (int count : this.counts) {
            sum += count;
         }

         if (this.expressions.size() != sum) {
            StringBuilder error = new StringBuilder("parsing algorithm error: ");
            throw new IllegalStateException(this.toString(error).toString());
         } else {
            return this.expressions.size() == 1 ? this.expressions.get(0) : el.new CompositeExpression(this.counts, this.expressions, source);
         }
      }

      @Override
      public String toString() {
         return this.toString(new StringBuilder()).toString();
      }

      StringBuilder toString(StringBuilder error) {
         error.append("exprs{");
         error.append(this.expressions.size());
         error.append(", constant:");
         error.append(this.counts[TemplateEngine.ExpressionType.CONSTANT.getIndex()]);
         error.append(", immediate:");
         error.append(this.counts[TemplateEngine.ExpressionType.IMMEDIATE.getIndex()]);
         error.append(", deferred:");
         error.append(this.counts[TemplateEngine.ExpressionType.DEFERRED.getIndex()]);
         error.append("}");
         return error;
      }
   }

   enum ExpressionType {
      CONSTANT(0),
      IMMEDIATE(1),
      DEFERRED(2),
      NESTED(2),
      COMPOSITE(-1);

      private final int index;

      ExpressionType(final int idx) {
         this.index = idx;
      }

      int getIndex() {
         return this.index;
      }
   }

   final class ImmediateExpression extends TemplateEngine.JexlBasedExpression {
      ImmediateExpression(final CharSequence expr, final JexlNode node, final TemplateEngine.TemplateExpression source) {
         super(expr, node, source);
      }

      @Override
      TemplateEngine.ExpressionType getType() {
         return TemplateEngine.ExpressionType.IMMEDIATE;
      }

      @Override
      protected TemplateEngine.TemplateExpression prepare(Interpreter interpreter) {
         Object value = this.evaluate(interpreter);
         return value != null ? TemplateEngine.this.new ConstantExpression(value, this.source) : null;
      }
   }

   abstract class JexlBasedExpression extends TemplateEngine.TemplateExpression {
      protected final CharSequence expr;
      protected final JexlNode node;

      protected JexlBasedExpression(final CharSequence theExpr, final JexlNode theNode, final TemplateEngine.TemplateExpression theSource) {
         super(theSource);
         this.expr = theExpr;
         this.node = theNode;
      }

      @Override
      public StringBuilder asString(StringBuilder strb) {
         strb.append(this.isImmediate() ? TemplateEngine.this.immediateChar : TemplateEngine.this.deferredChar);
         strb.append("{");
         strb.append(this.expr);
         strb.append("}");
         return strb;
      }

      @Override
      protected Object evaluate(Interpreter interpreter) {
         return interpreter.interpret(this.node);
      }

      @Override
      JexlInfo getInfo() {
         return this.node.jexlInfo();
      }

      @Override
      public Set<List<String>> getVariables() {
         Engine.VarCollector collector = TemplateEngine.this.jexl.varCollector();
         this.getVariables(collector);
         return collector.collected();
      }

      @Override
      protected void getVariables(Engine.VarCollector collector) {
         TemplateEngine.this.jexl.getVariables(this.node instanceof ASTJexlScript ? (ASTJexlScript)this.node : null, this.node, collector);
      }

      @Override
      protected JexlOptions options(JexlContext context) {
         return TemplateEngine.this.jexl.evalOptions(this.node instanceof ASTJexlScript ? (ASTJexlScript)this.node : null, context);
      }
   }

   final class NestedExpression extends TemplateEngine.JexlBasedExpression {
      private final Scope scope;

      NestedExpression(final CharSequence expr, final JexlNode node, final Scope sc) {
         super(expr, node, null);
         this.scope = sc;
         if (this.source != this) {
            throw new IllegalArgumentException("Nested TemplateExpression cannot have a source");
         }
      }

      @Override
      public StringBuilder asString(StringBuilder strb) {
         strb.append(this.expr);
         return strb;
      }

      @Override
      protected Object evaluate(Interpreter interpreter) {
         return this.prepare(interpreter).evaluate(interpreter);
      }

      @Override
      TemplateEngine.ExpressionType getType() {
         return TemplateEngine.ExpressionType.NESTED;
      }

      @Override
      public boolean isImmediate() {
         return false;
      }

      @Override
      protected TemplateEngine.TemplateExpression prepare(Interpreter interpreter) {
         String value = interpreter.interpret(this.node).toString();
         JexlNode dnode = TemplateEngine.this.jexl.jxltParse(this.node.jexlInfo(), TemplateEngine.this.noscript, value, this.scope);
         return TemplateEngine.this.new ImmediateExpression(value, dnode, this);
      }
   }

   private enum ParseState {
      CONST,
      IMMEDIATE0,
      DEFERRED0,
      IMMEDIATE1,
      DEFERRED1,
      ESCAPE;
   }

   abstract class TemplateExpression implements JxltEngine.Expression {
      protected final TemplateEngine.TemplateExpression source;

      TemplateExpression(final TemplateEngine.TemplateExpression src) {
         this.source = src != null ? src : this;
      }

      @Override
      public String asString() {
         StringBuilder strb = new StringBuilder();
         this.asString(strb);
         return strb.toString();
      }

      protected abstract Object evaluate(Interpreter var1);

      @Override
      public final Object evaluate(JexlContext context) {
         return this.evaluate(context, null, null);
      }

      protected final Object evaluate(JexlContext context, Frame frame, JexlOptions options) {
         try {
            TemplateInterpreter.Arguments args = new TemplateInterpreter.Arguments(TemplateEngine.this.jexl)
               .context(context)
               .options(options != null ? options : this.options(context))
               .frame(frame);
            Interpreter interpreter = TemplateEngine.this.jexl.createTemplateInterpreter(args);
            return this.evaluate(interpreter);
         } catch (JexlException xjexl) {
            JexlException xuel = TemplateEngine.createException(xjexl.getInfo(), "evaluate", this, xjexl);
            if (TemplateEngine.this.jexl.isSilent()) {
               if (TemplateEngine.this.logger.isWarnEnabled()) {
                  TemplateEngine.this.logger.warn(xuel.getMessage(), xuel.getCause());
               }

               return null;
            } else {
               throw xuel;
            }
         }
      }

      JexlInfo getInfo() {
         return null;
      }

      public final TemplateEngine.TemplateExpression getSource() {
         return this.source;
      }

      abstract TemplateEngine.ExpressionType getType();

      @Override
      public Set<List<String>> getVariables() {
         return Collections.emptySet();
      }

      protected void getVariables(Engine.VarCollector collector) {
      }

      @Override
      public final boolean isDeferred() {
         return !this.isImmediate();
      }

      @Override
      public boolean isImmediate() {
         return true;
      }

      protected JexlOptions options(JexlContext context) {
         return TemplateEngine.this.jexl.evalOptions(null, context);
      }

      protected TemplateEngine.TemplateExpression prepare(Interpreter interpreter) {
         return this;
      }

      public final TemplateEngine.TemplateExpression prepare(JexlContext context) {
         return this.prepare(context, null, null);
      }

      protected final TemplateEngine.TemplateExpression prepare(JexlContext context, Frame frame, JexlOptions options) {
         try {
            TemplateInterpreter.Arguments args = new TemplateInterpreter.Arguments(TemplateEngine.this.jexl)
               .context(context)
               .options(options != null ? options : this.options(context))
               .frame(frame);
            Interpreter interpreter = TemplateEngine.this.jexl.createTemplateInterpreter(args);
            return this.prepare(interpreter);
         } catch (JexlException xjexl) {
            JexlException xuel = TemplateEngine.createException(xjexl.getInfo(), "prepare", this, xjexl);
            if (TemplateEngine.this.jexl.isSilent()) {
               if (TemplateEngine.this.logger.isWarnEnabled()) {
                  TemplateEngine.this.logger.warn(xuel.getMessage(), xuel.getCause());
               }

               return null;
            } else {
               throw xuel;
            }
         }
      }

      @Override
      public final String toString() {
         StringBuilder strb = new StringBuilder();
         this.asString(strb);
         if (this.source != this) {
            strb.append(" /*= ");
            strb.append(this.source);
            strb.append(" */");
         }

         return strb.toString();
      }
   }
}
