package com.auth0.jwt;

import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.impl.JWTParser;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.Verification;

public class JWT {
   private final JWTParser parser = new JWTParser();

   public DecodedJWT decodeJwt(String token) throws JWTDecodeException {
      return new JWTDecoder(this.parser, token);
   }

   public static DecodedJWT decode(String token) throws JWTDecodeException {
      return new JWTDecoder(token);
   }

   public static Verification require(Algorithm algorithm) {
      return JWTVerifier.init(algorithm);
   }

   public static JWTCreator.Builder create() {
      return JWTCreator.init();
   }
}
