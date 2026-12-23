package crash_assistant_relocated_libs.jexl3.scripting;

import crash_assistant_relocated_libs.jexl3.JexlBuilder;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import crash_assistant_relocated_libs.jexl3.parser.StringParser;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;

public class JexlScriptEngineFactory implements ScriptEngineFactory {
   private static final String JEXL_VERSION = "3.7";
   private static JexlPermissions defaultPermissions;
   private final JexlPermissions permissions;

   public JexlScriptEngineFactory() {
      this(null);
   }

   public JexlScriptEngineFactory(JexlPermissions jexlPermissions) {
      this.permissions = jexlPermissions != null ? jexlPermissions : defaultPermissions;
   }

   @Override
   public ScriptEngine getScriptEngine() {
      return new JexlScriptEngine(this);
   }

   protected JexlEngine getEngine() {
      return this.createJexlEngine();
   }

   protected JexlEngine createJexlEngine() {
      JexlBuilder builder = new JexlBuilder().strict(true).safe(false).logger(JexlScriptEngine.LOG).cache(512);
      JexlPermissions p = this.permissions;
      if (p == null) {
         p = defaultPermissions;
         if (p == null) {
            p = builder.permissions();
            if (p == null) {
               p = JexlPermissions.RESTRICTED;
            }
         }
      }

      JexlPermissions required = new JexlPermissions.ClassPermissions(p, JexlScriptEngine.JexlScriptObject.class);
      builder.permissions(required);
      return builder.create();
   }

   public static void setDefaultPermissions(JexlPermissions permissions) {
      defaultPermissions = permissions;
   }

   @Override
   public String getEngineName() {
      return "JEXL Engine";
   }

   @Override
   public String getEngineVersion() {
      return "3.7";
   }

   @Override
   public List<String> getExtensions() {
      return Collections.unmodifiableList(Arrays.asList("jexl", "jexl2", "jexl3"));
   }

   @Override
   public String getLanguageName() {
      return "JEXL";
   }

   @Override
   public String getLanguageVersion() {
      return "3.7";
   }

   @Override
   public String getMethodCallSyntax(String obj, String m, String... args) {
      StringBuilder sb = new StringBuilder();
      sb.append(obj);
      sb.append('.');
      sb.append(m);
      sb.append('(');
      boolean needComma = false;

      for (String arg : args) {
         if (needComma) {
            sb.append(',');
         }

         sb.append(arg);
         needComma = true;
      }

      sb.append(')');
      return sb.toString();
   }

   @Override
   public List<String> getMimeTypes() {
      return Collections.unmodifiableList(Arrays.asList("application/x-jexl", "application/x-jexl2", "application/x-jexl3"));
   }

   @Override
   public List<String> getNames() {
      return Collections.unmodifiableList(Arrays.asList("JEXL", "Jexl", "jexl", "JEXL2", "Jexl2", "jexl2", "JEXL3", "Jexl3", "jexl3"));
   }

   @Override
   public String getOutputStatement(String toDisplay) {
      return toDisplay == null ? "JEXL.out.print(null)" : "JEXL.out.print(" + StringParser.escapeString(toDisplay, '\'') + ")";
   }

   @Override
   public Object getParameter(String key) {
      switch (key) {
         case "javax.script.engine":
            return this.getEngineName();
         case "javax.script.engine_version":
            return this.getEngineVersion();
         case "javax.script.name":
            return this.getNames();
         case "javax.script.language":
            return this.getLanguageName();
         case "javax.script.language_version":
            return this.getLanguageVersion();
         case "THREADING":
         default:
            return null;
      }
   }

   @Override
   public String getProgram(String... statements) {
      StringBuilder sb = new StringBuilder();

      for (String statement : statements) {
         sb.append(statement.trim());
         if (!statement.endsWith(";")) {
            sb.append(';');
         }
      }

      return sb.toString();
   }
}
