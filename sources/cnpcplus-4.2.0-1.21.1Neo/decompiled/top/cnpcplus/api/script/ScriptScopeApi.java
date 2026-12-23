package top.cnpcplus.api.script;

import java.util.Optional;
import noppes.npcs.controllers.IScriptHandler;
import noppes.npcs.controllers.ScriptContainer;
import top.cnpcplus.script.tools.ScriptScope;

public final class ScriptScopeApi {
   private ScriptScopeApi() {
   }

   public static Optional<ScriptScopeApi.ScriptExecutionContext> currentContext() {
      return ScriptScope.context();
   }

   public static Optional<ScriptScopeApi.ScriptLifetime> captureLifetime() {
      return ScriptScope.capture();
   }

   public record ScriptExecutionContext(ScriptContainer page, IScriptHandler handler, String hookName, String effectiveLanguage, String contextId) {
   }

   @FunctionalInterface
   public interface ScriptLifetime {
      boolean isValid();
   }
}
