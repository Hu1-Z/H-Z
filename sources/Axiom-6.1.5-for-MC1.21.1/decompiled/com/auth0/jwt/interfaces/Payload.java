package com.auth0.jwt.interfaces;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface Payload {
   String getIssuer();

   String getSubject();

   List<String> getAudience();

   Date getExpiresAt();

   default Instant getExpiresAtAsInstant() {
      return this.getExpiresAt() != null ? this.getExpiresAt().toInstant() : null;
   }

   Date getNotBefore();

   default Instant getNotBeforeAsInstant() {
      return this.getNotBefore() != null ? this.getNotBefore().toInstant() : null;
   }

   Date getIssuedAt();

   default Instant getIssuedAtAsInstant() {
      return this.getIssuedAt() != null ? this.getIssuedAt().toInstant() : null;
   }

   String getId();

   Claim getClaim(String var1);

   Map<String, Claim> getClaims();
}
