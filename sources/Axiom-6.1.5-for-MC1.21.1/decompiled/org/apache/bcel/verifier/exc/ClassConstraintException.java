package org.apache.bcel.verifier.exc;

public class ClassConstraintException extends VerificationException {
   private static final long serialVersionUID = -4745598983569128296L;

   public ClassConstraintException() {
   }

   public ClassConstraintException(String message) {
      super(message);
   }

   public ClassConstraintException(String message, Throwable initCause) {
      super(message, initCause);
   }
}
