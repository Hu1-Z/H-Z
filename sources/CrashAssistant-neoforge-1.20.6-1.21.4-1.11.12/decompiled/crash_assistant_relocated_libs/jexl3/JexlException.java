package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.internal.Debugger;
import crash_assistant_relocated_libs.jexl3.parser.JavaccError;
import crash_assistant_relocated_libs.jexl3.parser.JexlNode;
import crash_assistant_relocated_libs.jexl3.parser.ParseException;
import crash_assistant_relocated_libs.jexl3.parser.TokenMgrException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class JexlException extends RuntimeException {
   private static final StackTraceElement[] EMPTY_STACK_TRACE_ELEMENT_ARRAY = new StackTraceElement[0];
   private static final long serialVersionUID = 20210606123900L;
   private static final int MAX_EXCHARLOC = 128;
   private static final String VARQUOTE = "variable '";
   private static final String[] CLEAN_SKIP = new String[]{
      "crash_assistant_relocated_libs.jexl3.internal", "crash_assistant_relocated_libs.jexl3.parser", "java.lang.reflect", "sun.reflect"
   };
   private static final String[] CLEAN_STOP = new String[]{"org.junit"};
   private final transient JexlNode mark;
   private final transient JexlInfo info;

   public static String annotationError(JexlNode node, String annotation) {
      StringBuilder msg = errorAt(node);
      msg.append("error processing annotation '");
      msg.append(annotation);
      msg.append('\'');
      return msg.toString();
   }

   static <X extends Throwable> X clean(X xthrow) {
      if (xthrow != null) {
         List<StackTraceElement> stackJexl = new ArrayList<>();

         for (StackTraceElement se : xthrow.getStackTrace()) {
            String className = se.getClassName();
            if (startsWithAny(CLEAN_STOP, className)) {
               break;
            }

            if (!startsWithAny(CLEAN_SKIP, className)) {
               stackJexl.add(se);
            }
         }

         xthrow.setStackTrace(stackJexl.toArray(EMPTY_STACK_TRACE_ELEMENT_ARRAY));
      }

      return xthrow;
   }

   private static boolean startsWithAny(String[] prefixes, String name) {
      for (String prefix : prefixes) {
         if (name.startsWith(prefix)) {
            return true;
         }
      }

      return false;
   }

   static JexlInfo detailedInfo(JexlNode node, JexlInfo info) {
      if (info != null && node != null) {
         final Debugger dbg = new Debugger();
         if (dbg.debug(node)) {
            return new JexlInfo(info) {
               @Override
               public JexlInfo.Detail getDetail() {
                  return dbg;
               }
            };
         }
      }

      return info;
   }

   static StringBuilder errorAt(JexlNode node) {
      JexlInfo info = node != null ? detailedInfo(node, node.jexlInfo()) : null;
      StringBuilder msg = new StringBuilder();
      if (info != null) {
         msg.append(info);
      } else {
         msg.append("?:");
      }

      msg.append(' ');
      return msg;
   }

   @Deprecated
   public static JexlInfo getInfo(JexlNode node, JexlInfo info) {
      return detailedInfo(node, info);
   }

   static JexlInfo merge(JexlInfo info, JavaccError cause) {
      if (cause == null || cause.getLine() < 0) {
         return info;
      } else {
         return info == null ? new JexlInfo("", cause.getLine(), cause.getColumn()) : new JexlInfo(info.getName(), cause.getLine(), cause.getColumn());
      }
   }

   @Deprecated
   public static String methodError(JexlNode node, String method) {
      return methodError(node, method, null);
   }

   public static String methodError(JexlNode node, String method, Object[] args) {
      StringBuilder msg = errorAt(node);
      msg.append("unsolvable function/method '");
      msg.append(methodSignature(method, args));
      msg.append('\'');
      return msg.toString();
   }

   static String methodSignature(String name, Object[] args) {
      if (args != null && args.length > 0) {
         StringBuilder strb = new StringBuilder(name);
         strb.append('(');

         for (int a = 0; a < args.length; a++) {
            if (a > 0) {
               strb.append(", ");
            }

            Class<?> clazz = args[a] == null ? Object.class : args[a].getClass();
            strb.append(clazz.getSimpleName());
         }

         strb.append(')');
         return strb.toString();
      } else {
         return name;
      }
   }

   public static String operatorError(JexlNode node, String symbol) {
      StringBuilder msg = errorAt(node);
      msg.append("error calling operator '");
      msg.append(symbol);
      msg.append('\'');
      return msg.toString();
   }

   @Deprecated
   public static String propertyError(JexlNode node, String var) {
      return propertyError(node, var, true);
   }

   public static String propertyError(JexlNode node, String pty, boolean undef) {
      StringBuilder msg = errorAt(node);
      if (undef) {
         msg.append("unsolvable");
      } else {
         msg.append("null value");
      }

      msg.append(" property '");
      msg.append(pty);
      msg.append('\'');
      return msg.toString();
   }

   public static String sliceSource(String src, int froml, int fromc, int tol, int toc) {
      BufferedReader reader = new BufferedReader(new StringReader(src));
      StringBuilder buffer = new StringBuilder();
      int cl = 1;

      String line;
      try {
         for (; (line = reader.readLine()) != null; cl++) {
            if (cl >= froml && cl <= tol) {
               if (cl == froml) {
                  buffer.append(line, 0, fromc - 1);
               }

               if (cl == tol) {
                  buffer.append(line.substring(toc + 1));
               }
            } else {
               buffer.append(line).append('\n');
            }
         }
      } catch (IOException var10) {
      }

      return buffer.toString();
   }

   public static JexlException tryFailed(InvocationTargetException xinvoke) {
      Throwable cause = xinvoke.getCause();
      return cause instanceof JexlException ? (JexlException)cause : new JexlException.TryFailed(xinvoke);
   }

   static Throwable unwrap(Throwable xthrow) {
      return !(xthrow instanceof JexlException.TryFailed)
            && !(xthrow instanceof InvocationTargetException)
            && !(xthrow instanceof UndeclaredThrowableException)
         ? xthrow
         : xthrow.getCause();
   }

   @Deprecated
   public static String variableError(JexlNode node, String variable, boolean undef) {
      return variableError(node, variable, undef ? JexlException.VariableIssue.UNDEFINED : JexlException.VariableIssue.NULLVALUE);
   }

   public static String variableError(JexlNode node, String variable, JexlException.VariableIssue issue) {
      StringBuilder msg = errorAt(node);
      msg.append(issue.message(variable));
      return msg.toString();
   }

   public JexlException(JexlInfo jinfo, String msg, Throwable cause) {
      super(msg != null ? msg : "", unwrap(cause));
      this.mark = null;
      this.info = jinfo;
   }

   public JexlException(JexlNode node, String msg) {
      this(node, msg, null);
   }

   public JexlException(JexlNode node, String msg, Throwable cause) {
      this(node, msg != null ? msg : "", unwrap(cause), true);
   }

   protected JexlException(JexlNode node, String msg, Throwable cause, boolean trace) {
      super(msg != null ? msg : "", unwrap(cause), !trace, trace);
      if (node != null) {
         this.mark = node;
         this.info = node.jexlInfo();
      } else {
         this.mark = null;
         this.info = null;
      }
   }

   public JexlException clean() {
      return clean(this);
   }

   protected String detailedMessage() {
      Class<? extends JexlException> clazz = (Class<? extends JexlException>)this.getClass();
      String name = clazz == JexlException.class ? "JEXL" : clazz.getSimpleName().toLowerCase();
      return name + " error : " + this.getDetail();
   }

   public final String getDetail() {
      return super.getMessage();
   }

   public JexlInfo getInfo() {
      return detailedInfo(this.mark, this.info);
   }

   @Override
   public String getMessage() {
      StringBuilder msg = new StringBuilder();
      if (this.info != null) {
         msg.append(this.info);
      } else {
         msg.append("?:");
      }

      msg.append(' ');
      msg.append(this.detailedMessage());
      Throwable cause = this.getCause();
      if (cause instanceof JexlArithmetic.NullOperand) {
         msg.append(" caused by null operand");
      }

      return msg.toString();
   }

   protected JexlInfo info() {
      return this.info;
   }

   protected String parserError(String prefix, String expr) {
      int length = expr.length();
      if (length < 128) {
         return prefix + " error in '" + expr + "'";
      }

      int me = 64;
      int begin = this.info.getColumn() - 64;
      if (begin < 0 || length < 64) {
         begin = 0;
      } else if (begin > length) {
         begin = 64;
      }

      int end = begin + 128;
      if (end > length) {
         end = length;
      }

      return prefix + " error near '... " + expr.substring(begin, end) + " ...'";
   }

   public static class Ambiguous extends JexlException.Parsing {
      private static final long serialVersionUID = 20210606123903L;
      private final transient JexlInfo recover;

      public Ambiguous(JexlInfo begin, JexlInfo end, String expr) {
         super(begin, expr);
         this.recover = end;
      }

      public Ambiguous(JexlInfo info, String expr) {
         this(info, null, expr);
      }

      @Override
      protected String detailedMessage() {
         return this.parserError("ambiguous statement", this.getDetail());
      }

      public String tryCleanSource(String src) {
         JexlInfo ji = this.info();
         return ji != null && this.recover != null ? sliceSource(src, ji.getLine(), ji.getColumn(), this.recover.getLine(), this.recover.getColumn()) : src;
      }
   }

   public static class Annotation extends JexlException {
      private static final long serialVersionUID = 20210606124101L;

      public Annotation(JexlNode node, String name, Throwable cause) {
         super(node, name, cause);
      }

      @Override
      protected String detailedMessage() {
         return "error processing annotation '" + this.getAnnotation() + "'";
      }

      public String getAnnotation() {
         return this.getDetail();
      }
   }

   public static class Assignment extends JexlException.Parsing {
      private static final long serialVersionUID = 20210606123905L;

      public Assignment(JexlInfo info, String expr) {
         super(info, expr);
      }

      @Override
      protected String detailedMessage() {
         return this.parserError("assignment", this.getDetail());
      }
   }

   public static class Break extends JexlException {
      private static final long serialVersionUID = 20210606124103L;

      public Break(JexlNode node) {
         super(node, "break loop", null, false);
      }
   }

   public static class Cancel extends JexlException {
      private static final long serialVersionUID = 7735706658499597964L;

      public Cancel(JexlNode node) {
         super(node, "execution cancelled", null);
      }
   }

   public static class Continue extends JexlException {
      private static final long serialVersionUID = 20210606124104L;

      public Continue(JexlNode node) {
         super(node, "continue loop", null, false);
      }
   }

   public static class Feature extends JexlException.Parsing {
      private static final long serialVersionUID = 20210606123906L;
      private final int code;

      public Feature(JexlInfo info, int feature, String expr) {
         super(info, expr);
         this.code = feature;
      }

      @Override
      protected String detailedMessage() {
         return this.parserError(JexlFeatures.stringify(this.code), this.getDetail());
      }
   }

   public static class Method extends JexlException {
      private static final long serialVersionUID = 20210606123909L;

      public Method(JexlInfo info, String name, Object[] args) {
         this(info, name, args, null);
      }

      public Method(JexlInfo info, String name, Object[] args, Throwable cause) {
         super(info, methodSignature(name, args), cause);
      }

      @Deprecated
      public Method(JexlInfo info, String name, Throwable cause) {
         this(info, name, null, cause);
      }

      @Deprecated
      public Method(JexlNode node, String name) {
         this(node, name, null);
      }

      public Method(JexlNode node, String name, Object[] args) {
         super(node, methodSignature(name, args));
      }

      @Override
      protected String detailedMessage() {
         return "unsolvable function/method '" + this.getMethodSignature() + "'";
      }

      public String getMethod() {
         String signature = this.getMethodSignature();
         int lparen = signature.indexOf(40);
         return lparen > 0 ? signature.substring(0, lparen) : signature;
      }

      public String getMethodSignature() {
         return this.getDetail();
      }
   }

   public static class Operator extends JexlException {
      private static final long serialVersionUID = 20210606124100L;

      public Operator(JexlNode node, String symbol, Throwable cause) {
         super(node, symbol, cause);
      }

      @Override
      protected String detailedMessage() {
         return "error calling operator '" + this.getSymbol() + "'";
      }

      public String getSymbol() {
         return this.getDetail();
      }
   }

   public static class Parsing extends JexlException {
      private static final long serialVersionUID = 20210606123902L;

      public Parsing(JexlInfo info, ParseException cause) {
         super(merge(info, cause), Objects.requireNonNull(cause).getAfter(), null);
      }

      public Parsing(JexlInfo info, String msg) {
         super(info, msg, null);
      }

      @Override
      protected String detailedMessage() {
         return this.parserError("parsing", this.getDetail());
      }
   }

   public static class Property extends JexlException {
      private static final long serialVersionUID = 20210606123908L;
      private final boolean undefined;

      @Deprecated
      public Property(JexlNode node, String pty) {
         this(node, pty, true, null);
      }

      public Property(JexlNode node, String pty, boolean undef, Throwable cause) {
         super(node, pty, cause);
         this.undefined = undef;
      }

      @Deprecated
      public Property(JexlNode node, String pty, Throwable cause) {
         this(node, pty, true, cause);
      }

      @Override
      protected String detailedMessage() {
         return (this.undefined ? "undefined" : "null value") + " property '" + this.getProperty() + "'";
      }

      public String getProperty() {
         return this.getDetail();
      }

      public boolean isUndefined() {
         return this.undefined;
      }
   }

   public static class Return extends JexlException {
      private static final long serialVersionUID = 20210606124102L;
      private final transient Object result;

      public Return(JexlNode node, String msg, Object value) {
         super(node, msg, null, false);
         this.result = value;
      }

      public Object getValue() {
         return this.result;
      }
   }

   public static class StackOverflow extends JexlException {
      private static final long serialVersionUID = 20210606123904L;

      public StackOverflow(JexlInfo info, String name, Throwable cause) {
         super(info, name, cause);
      }

      @Override
      protected String detailedMessage() {
         return "stack overflow " + this.getDetail();
      }
   }

   public static class Throw extends JexlException {
      private static final long serialVersionUID = 20210606124102L;
      private final transient Object result;

      public Throw(JexlNode node, Object value) {
         super(node, null, null, false);
         this.result = value;
      }

      public Object getValue() {
         return this.result;
      }
   }

   public static class Tokenization extends JexlException {
      private static final long serialVersionUID = 20210606123901L;

      public Tokenization(JexlInfo info, TokenMgrException cause) {
         super(merge(info, cause), Objects.requireNonNull(cause).getAfter(), null);
      }

      @Override
      protected String detailedMessage() {
         return this.parserError("tokenization", this.getDetail());
      }
   }

   public static class TryFailed extends JexlException {
      private static final long serialVersionUID = 20210606124105L;

      TryFailed(InvocationTargetException xany) {
         super((JexlInfo)null, "tryFailed", xany.getCause());
      }
   }

   public static class Variable extends JexlException {
      private static final long serialVersionUID = 20210606123907L;
      private final JexlException.VariableIssue issue;

      public Variable(JexlNode node, String var, boolean undef) {
         this(node, var, undef ? JexlException.VariableIssue.UNDEFINED : JexlException.VariableIssue.NULLVALUE);
      }

      public Variable(JexlNode node, String var, JexlException.VariableIssue vi) {
         super(node, var, null);
         this.issue = vi;
      }

      @Override
      protected String detailedMessage() {
         return this.issue.message(this.getVariable());
      }

      public String getVariable() {
         return this.getDetail();
      }

      public boolean isUndefined() {
         return this.issue == JexlException.VariableIssue.UNDEFINED;
      }
   }

   public enum VariableIssue {
      UNDEFINED,
      REDEFINED,
      NULLVALUE,
      CONST;

      public String message(String var) {
         switch (this) {
            case UNDEFINED:
            default:
               return "variable '" + var + "' is undefined";
            case REDEFINED:
               return "variable '" + var + "' is already defined";
            case NULLVALUE:
               return "variable '" + var + "' is null";
            case CONST:
               return "variable '" + var + "' is const";
         }
      }
   }
}
