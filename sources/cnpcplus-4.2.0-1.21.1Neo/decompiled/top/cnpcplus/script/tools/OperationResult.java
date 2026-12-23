package top.cnpcplus.script.tools;

import java.time.Instant;
import java.util.Map;

public final class OperationResult<T> {
   private final T value;
   private final String status;
   private final OperationResult.Diagnostic diagnostic;

   private OperationResult(T value, String status, OperationResult.Diagnostic diagnostic) {
      this.value = value;
      this.status = status;
      this.diagnostic = diagnostic;
   }

   public static <T> OperationResult<T> success(T value) {
      return new OperationResult<>(value, "SUCCESS", null);
   }

   public static <T> OperationResult<T> failure(String module, String reason) {
      return new OperationResult<>(
         null,
         reason,
         new OperationResult.Diagnostic(
            "CNPCPLUS." + module + "." + reason,
            "WARNING",
            reason.replace('_', ' '),
            module,
            Instant.now().toString(),
            Map.of(),
            "Check inputs and loaded world state"
         )
      );
   }

   public boolean isSuccess() {
      return this.diagnostic == null;
   }

   public String getStatus() {
      return this.status;
   }

   public T getValue() {
      return this.value;
   }

   public String getReason() {
      return this.isSuccess() ? null : this.status;
   }

   public OperationResult.Diagnostic getDiagnostic() {
      return this.diagnostic;
   }

   public record Diagnostic(String code, String severity, String message, String source, String timestamp, Map<String, String> context, String suggestion) {
   }
}
