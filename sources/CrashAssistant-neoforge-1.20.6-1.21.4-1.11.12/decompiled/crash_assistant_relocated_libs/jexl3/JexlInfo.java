package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.internal.Script;

public class JexlInfo {
   private final int line;
   private final int column;
   private final String name;

   public static JexlInfo from(JexlScript script) {
      return script instanceof Script ? ((Script)script).getInfo() : null;
   }

   public JexlInfo() {
      StackTraceElement[] stack = new Throwable().getStackTrace();
      String cname = this.getClass().getName();
      String pkgname = this.getClass().getPackage().getName();
      StackTraceElement se = null;

      for (int s = 1; s < stack.length; s++) {
         se = stack[s];
         String className = se.getClassName();
         if (!className.equals(cname)) {
            if (!className.startsWith(pkgname + ".internal.")
               && !className.startsWith(pkgname + ".Jexl")
               && !className.startsWith(pkgname + ".Jxlt")
               && !className.startsWith(pkgname + ".parser")) {
               break;
            }

            cname = className;
         }
      }

      this.name = se != null ? se.getClassName() + "." + se.getMethodName() + ":" + se.getLineNumber() : "?";
      this.line = 1;
      this.column = 1;
   }

   protected JexlInfo(JexlInfo copy) {
      this(copy.getName(), copy.getLine(), copy.getColumn());
   }

   public JexlInfo(String source, int l, int c) {
      this.name = source;
      this.line = l <= 0 ? 1 : l;
      this.column = c <= 0 ? 1 : c;
   }

   public JexlInfo at(int l, int c) {
      return new JexlInfo(this.name, l, c);
   }

   public JexlInfo detach() {
      return this;
   }

   public final int getColumn() {
      return this.column;
   }

   public JexlInfo.Detail getDetail() {
      return null;
   }

   public final int getLine() {
      return this.line;
   }

   public final String getName() {
      return this.name;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(this.name != null ? this.name : "");
      sb.append("@");
      sb.append(this.line);
      sb.append(":");
      sb.append(this.column);
      JexlInfo.Detail dbg = this.getDetail();
      if (dbg != null) {
         sb.append("![");
         sb.append(dbg.start());
         sb.append(",");
         sb.append(dbg.end());
         sb.append("]: '");
         sb.append(dbg.toString());
         sb.append("'");
      }

      return sb.toString();
   }

   public interface Detail {
      int end();

      int start();

      @Override
      String toString();
   }
}
