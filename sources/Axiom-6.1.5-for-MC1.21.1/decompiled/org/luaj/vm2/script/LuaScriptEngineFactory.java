package org.luaj.vm2.script;

import java.util.Arrays;
import java.util.List;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;

public class LuaScriptEngineFactory implements ScriptEngineFactory {
   private static final String[] EXTENSIONS = new String[]{"lua", ".lua"};
   private static final String[] MIMETYPES = new String[]{"text/lua", "application/lua"};
   private static final String[] NAMES = new String[]{"lua", "luaj"};
   private final List<String> extensions = Arrays.asList(EXTENSIONS);
   private final List<String> mimeTypes = Arrays.asList(MIMETYPES);
   private final List<String> names = Arrays.asList(NAMES);

   @Override
   public String getEngineName() {
      return this.getScriptEngine().get("javax.script.engine").toString();
   }

   @Override
   public String getEngineVersion() {
      return this.getScriptEngine().get("javax.script.engine_version").toString();
   }

   @Override
   public List<String> getExtensions() {
      return this.extensions;
   }

   @Override
   public List<String> getMimeTypes() {
      return this.mimeTypes;
   }

   @Override
   public List<String> getNames() {
      return this.names;
   }

   @Override
   public String getLanguageName() {
      return this.getScriptEngine().get("javax.script.language").toString();
   }

   @Override
   public String getLanguageVersion() {
      return this.getScriptEngine().get("javax.script.language_version").toString();
   }

   @Override
   public Object getParameter(String key) {
      return this.getScriptEngine().get(key).toString();
   }

   @Override
   public String getMethodCallSyntax(String obj, String m, String... args) {
      StringBuffer sb = new StringBuffer();
      sb.append(obj + ":" + m + "(");
      int len = args.length;

      for (int i = 0; i < len; i++) {
         if (i > 0) {
            sb.append(',');
         }

         sb.append(args[i]);
      }

      sb.append(")");
      return sb.toString();
   }

   @Override
   public String getOutputStatement(String toDisplay) {
      return "print(" + toDisplay + ")";
   }

   @Override
   public String getProgram(String... statements) {
      StringBuffer sb = new StringBuffer();
      int len = statements.length;

      for (int i = 0; i < len; i++) {
         if (i > 0) {
            sb.append('\n');
         }

         sb.append(statements[i]);
      }

      return sb.toString();
   }

   @Override
   public ScriptEngine getScriptEngine() {
      return new LuaScriptEngine();
   }
}
