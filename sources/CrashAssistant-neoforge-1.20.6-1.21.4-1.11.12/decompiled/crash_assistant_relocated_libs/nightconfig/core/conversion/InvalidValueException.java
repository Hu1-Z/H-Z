package crash_assistant_relocated_libs.nightconfig.core.conversion;

public final class InvalidValueException extends RuntimeException {
   public InvalidValueException(String message) {
      super(message);
   }

   public InvalidValueException(String message, Throwable cause) {
      super(message, cause);
   }

   public InvalidValueException(String messageFormat, Object... args) {
      super(String.format(messageFormat, args));
   }
}
