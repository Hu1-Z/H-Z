package crash_assistant_relocated_libs.jexl3;

import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class JxltEngine {
   public abstract void clearCache();

   public abstract JxltEngine.Expression createExpression(JexlInfo var1, String var2);

   public JxltEngine.Expression createExpression(String expression) {
      return this.createExpression(null, expression);
   }

   public JxltEngine.Template createTemplate(JexlInfo info, String source) {
      return this.createTemplate(info, "$$", new StringReader(source), (String[])null);
   }

   public abstract JxltEngine.Template createTemplate(JexlInfo var1, String var2, Reader var3, String... var4);

   public JxltEngine.Template createTemplate(JexlInfo info, String source, String... parms) {
      return this.createTemplate(info, "$$", new StringReader(source), parms);
   }

   public JxltEngine.Template createTemplate(String source) {
      return this.createTemplate(null, source);
   }

   public JxltEngine.Template createTemplate(String prefix, Reader source, String... parms) {
      return this.createTemplate(null, prefix, source, parms);
   }

   public JxltEngine.Template createTemplate(String source, String... parms) {
      return this.createTemplate(null, source, parms);
   }

   public abstract JexlEngine getEngine();

   public static class Exception extends JexlException {
      private static final long serialVersionUID = 201112030113L;

      public Exception(JexlInfo info, String msg, Throwable cause) {
         super(info, msg, cause);
      }
   }

   public interface Expression {
      String asString();

      StringBuilder asString(StringBuilder var1);

      Object evaluate(JexlContext var1);

      JxltEngine.Expression getSource();

      Set<List<String>> getVariables();

      boolean isDeferred();

      boolean isImmediate();

      JxltEngine.Expression prepare(JexlContext var1);

      @Override
      String toString();
   }

   public interface Template {
      String asString();

      void evaluate(JexlContext var1, Writer var2);

      void evaluate(JexlContext var1, Writer var2, Object... var3);

      String[] getParameters();

      Map<String, Object> getPragmas();

      Set<List<String>> getVariables();

      JxltEngine.Template prepare(JexlContext var1);

      default JxltEngine.Template prepare(JexlContext context, Object... args) {
         throw new UnsupportedOperationException(
            "This template implementation does not support prepare with arguments. Override this method to provide support."
         );
      }
   }
}
