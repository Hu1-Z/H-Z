package org.apache.bcel.verifier.exc;

public abstract class VerificationException extends VerifierConstraintViolatedException {
   private static final long serialVersionUID = 8012776320318623652L;

   VerificationException() {
   }

   VerificationException(String message) {
      super(message);
   }

   VerificationException(String message, Throwable initCause) {
      super(message, initCause);
   }
}
