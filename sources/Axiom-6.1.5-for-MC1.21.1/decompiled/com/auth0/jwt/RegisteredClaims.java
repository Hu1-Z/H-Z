package com.auth0.jwt;

public final class RegisteredClaims {
   public static final String ISSUER = "iss";
   public static final String SUBJECT = "sub";
   public static final String AUDIENCE = "aud";
   public static final String EXPIRES_AT = "exp";
   public static final String NOT_BEFORE = "nbf";
   public static final String ISSUED_AT = "iat";
   public static final String JWT_ID = "jti";

   private RegisteredClaims() {
   }
}
