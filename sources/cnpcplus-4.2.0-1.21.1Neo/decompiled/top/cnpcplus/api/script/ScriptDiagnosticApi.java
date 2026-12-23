package top.cnpcplus.api.script;

import bin.cnpcplus.script.ScriptPageState;
import java.util.Objects;
import java.util.Optional;
import noppes.npcs.controllers.ScriptContainer;

public final class ScriptDiagnosticApi {
   private ScriptDiagnosticApi() {
   }

   public static boolean reportRuntimeError(ScriptContainer page, ScriptPageApi.ScriptSourceSnapshot source, ScriptDiagnosticApi.RuntimeDiagnostic diagnostic) {
      Objects.requireNonNull(source, "source");
      Objects.requireNonNull(diagnostic, "diagnostic");
      ScriptPageState state = ScriptPageState.of(page);
      state.refresh();
      if (source.belongsTo(page)
         && source.revision() == state.revision()
         && source.mainText().equals(page.script)
         && source.effectiveLanguage().equals(state.effectiveLanguage())) {
         if (!diagnostic.sourceId().equals("main")
            || diagnostic.offset() < 0
            || diagnostic.offset() <= page.script.length() && diagnostic.length() <= page.script.length() - diagnostic.offset()) {
            state.reportDiagnostic(diagnostic);
            return true;
         } else {
            throw new IllegalArgumentException("diagnostic outside main source");
         }
      } else {
         return false;
      }
   }

   public static Optional<ScriptDiagnosticApi.RuntimeDiagnostic> getRuntimeError(ScriptContainer page) {
      ScriptPageState state = ScriptPageState.of(page);
      state.refresh();
      return Optional.ofNullable(state.diagnostic());
   }

   public static void clearRuntimeError(ScriptContainer page) {
      ScriptPageState.of(page).diagnostic(null);
   }

   public record RuntimeDiagnostic(String sourceId, int offset, int length, ApiText message) {
      public RuntimeDiagnostic(String sourceId, int offset, int length, ApiText message) {
         if (sourceId != null && !sourceId.isBlank() && offset >= -1 && length >= 0 && (offset != -1 || length == 0)) {
            Objects.requireNonNull(message, "message");
            this.sourceId = sourceId;
            this.offset = offset;
            this.length = length;
            this.message = message;
         } else {
            throw new IllegalArgumentException("diagnostic source/range");
         }
      }
   }
}
