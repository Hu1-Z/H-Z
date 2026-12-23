package com.auth0.jwt.interfaces;

import java.time.Instant;
import java.util.Date;
import java.util.function.BiPredicate;

public interface Verification {
   default Verification withIssuer(String issuer) {
      return this.withIssuer(new String[]{issuer});
   }

   Verification withIssuer(String... var1);

   Verification withSubject(String var1);

   Verification withAudience(String... var1);

   Verification withAnyOfAudience(String... var1);

   Verification acceptLeeway(long var1) throws IllegalArgumentException;

   Verification acceptExpiresAt(long var1) throws IllegalArgumentException;

   Verification acceptNotBefore(long var1) throws IllegalArgumentException;

   Verification acceptIssuedAt(long var1) throws IllegalArgumentException;

   Verification withJWTId(String var1);

   Verification withClaimPresence(String var1) throws IllegalArgumentException;

   Verification withNullClaim(String var1) throws IllegalArgumentException;

   Verification withClaim(String var1, Boolean var2) throws IllegalArgumentException;

   Verification withClaim(String var1, Integer var2) throws IllegalArgumentException;

   Verification withClaim(String var1, Long var2) throws IllegalArgumentException;

   Verification withClaim(String var1, Double var2) throws IllegalArgumentException;

   Verification withClaim(String var1, String var2) throws IllegalArgumentException;

   Verification withClaim(String var1, Date var2) throws IllegalArgumentException;

   default Verification withClaim(String name, Instant value) throws IllegalArgumentException {
      return this.withClaim(name, value != null ? Date.from(value) : null);
   }

   Verification withClaim(String var1, BiPredicate<Claim, DecodedJWT> var2) throws IllegalArgumentException;

   Verification withArrayClaim(String var1, String... var2) throws IllegalArgumentException;

   Verification withArrayClaim(String var1, Integer... var2) throws IllegalArgumentException;

   Verification withArrayClaim(String var1, Long... var2) throws IllegalArgumentException;

   Verification ignoreIssuedAt();

   com.auth0.jwt.JWTVerifier build();
}
