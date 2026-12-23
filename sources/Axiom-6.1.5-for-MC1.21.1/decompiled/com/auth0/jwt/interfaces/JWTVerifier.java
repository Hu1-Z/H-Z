package com.auth0.jwt.interfaces;

import com.auth0.jwt.exceptions.JWTVerificationException;

public interface JWTVerifier {
   DecodedJWT verify(String var1) throws JWTVerificationException;

   DecodedJWT verify(DecodedJWT var1) throws JWTVerificationException;
}
