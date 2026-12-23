package com.sk89q.worldedit.scripting;

import com.sk89q.worldedit.WorldEditException;
import java.util.Map;
import java.util.Map.Entry;
import javax.script.ScriptException;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ImporterTopLevel;
import org.mozilla.javascript.JavaScriptException;
import org.mozilla.javascript.RhinoException;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;
import org.mozilla.javascript.WrappedException;

public class RhinoCraftScriptEngine implements CraftScriptEngine {
   private int timeLimit;

   @Override
   public void setTimeLimit(int milliseconds) {
      this.timeLimit = milliseconds;
   }

   @Override
   public int getTimeLimit() {
      return this.timeLimit;
   }

   @Override
   public Object evaluate(String script, String filename, Map<String, Object> args) throws Throwable {
      RhinoContextFactory factory = new RhinoContextFactory(this.timeLimit);
      Context cx = factory.enterContext();
      cx.setClassShutter(new MinecraftHidingClassShutter());
      ScriptableObject scriptable = new ImporterTopLevel(cx);
      Scriptable scope = cx.initStandardObjects(scriptable);

      for (Entry<String, Object> entry : args.entrySet()) {
         ScriptableObject.putProperty(scope, entry.getKey(), Context.javaToJS(entry.getValue(), scope));
      }

      try {
         return cx.evaluateString(scope, script, filename, 1, null);
      } catch (Error e) {
         throw new ScriptException(e.getMessage());
      } catch (RhinoException e) {
         if (e instanceof WrappedException) {
            Throwable cause = e.getCause();
            if (cause instanceof WorldEditException) {
               throw cause;
            }
         }

         int line;
         line = (line = e.lineNumber()) == 0 ? -1 : line;
         String msg;
         if (e instanceof JavaScriptException) {
            msg = String.valueOf(((JavaScriptException)e).getValue());
         } else {
            msg = e.getMessage();
         }

         ScriptException scriptException = new ScriptException(msg, e.sourceName(), line);
         scriptException.initCause(e);
         throw scriptException;
      } finally {
         Context.exit();
      }
   }
}
