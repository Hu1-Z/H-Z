package com.auth0.jwt.exceptions;

import com.auth0.jwt.interfaces.Claim;

public class IncorrectClaimException extends InvalidClaimException {
   private final String claimName;
   private final Claim claimValue;

   public IncorrectClaimException(String message, String claimName, Claim claim) {
      super(message);
      this.claimName = claimName;
      this.claimValue = claim;
   }

   public String getClaimName() {
      return this.claimName;
   }

   public Claim getClaimValue() {
      return this.claimValue;
   }
}
