package com.auth0.jwt;

import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.SignatureGenerationException;
import com.auth0.jwt.impl.HeaderClaimsHolder;
import com.auth0.jwt.impl.HeaderSerializer;
import com.auth0.jwt.impl.PayloadClaimsHolder;
import com.auth0.jwt.impl.PayloadSerializer;
import com.fasterxml.jackson.axiom.core.JsonProcessingException;
import com.fasterxml.jackson.axiom.databind.MapperFeature;
import com.fasterxml.jackson.axiom.databind.ObjectMapper;
import com.fasterxml.jackson.axiom.databind.json.JsonMapper;
import com.fasterxml.jackson.axiom.databind.module.SimpleModule;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class JWTCreator {
   private final Algorithm algorithm;
   private final String headerJson;
   private final String payloadJson;
   private static final ObjectMapper mapper = JsonMapper.builder()
      .configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true)
      .build()
      .registerModule(JWTCreator.module);
   private static final SimpleModule module = new SimpleModule();

   private JWTCreator(Algorithm algorithm, Map<String, Object> headerClaims, Map<String, Object> payloadClaims) throws JWTCreationException {
      this.algorithm = algorithm;

      try {
         this.headerJson = mapper.writeValueAsString(new HeaderClaimsHolder(headerClaims));
         this.payloadJson = mapper.writeValueAsString(new PayloadClaimsHolder(payloadClaims));
      } catch (JsonProcessingException e) {
         throw new JWTCreationException("Some of the Claims couldn't be converted to a valid JSON format.", e);
      }
   }

   static JWTCreator.Builder init() {
      return new JWTCreator.Builder();
   }

   private String sign() throws SignatureGenerationException {
      String header = Base64.getUrlEncoder().withoutPadding().encodeToString(this.headerJson.getBytes(StandardCharsets.UTF_8));
      String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(this.payloadJson.getBytes(StandardCharsets.UTF_8));
      byte[] signatureBytes = this.algorithm.sign(header.getBytes(StandardCharsets.UTF_8), payload.getBytes(StandardCharsets.UTF_8));
      String signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);
      return String.format("%s.%s.%s", header, payload, signature);
   }

   static {
      module.addSerializer(PayloadClaimsHolder.class, new PayloadSerializer());
      module.addSerializer(HeaderClaimsHolder.class, new HeaderSerializer());
   }

   public static class Builder {
      private final Map<String, Object> payloadClaims = new LinkedHashMap<>();
      private final Map<String, Object> headerClaims = new LinkedHashMap<>();

      Builder() {
      }

      public JWTCreator.Builder withHeader(Map<String, Object> headerClaims) {
         if (headerClaims == null) {
            return this;
         }

         for (Entry<String, Object> entry : headerClaims.entrySet()) {
            if (entry.getValue() == null) {
               this.headerClaims.remove(entry.getKey());
            } else {
               this.headerClaims.put(entry.getKey(), entry.getValue());
            }
         }

         return this;
      }

      public JWTCreator.Builder withHeader(String headerClaimsJson) throws IllegalArgumentException {
         if (headerClaimsJson == null) {
            return this;
         }

         try {
            Map<String, Object> headerClaims = JWTCreator.mapper.readValue(headerClaimsJson, LinkedHashMap.class);
            return this.withHeader(headerClaims);
         } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid header JSON", e);
         }
      }

      public JWTCreator.Builder withKeyId(String keyId) {
         this.headerClaims.put("kid", keyId);
         return this;
      }

      public JWTCreator.Builder withIssuer(String issuer) {
         this.addClaim("iss", issuer);
         return this;
      }

      public JWTCreator.Builder withSubject(String subject) {
         this.addClaim("sub", subject);
         return this;
      }

      public JWTCreator.Builder withAudience(String... audience) {
         this.addClaim("aud", audience);
         return this;
      }

      public JWTCreator.Builder withExpiresAt(Date expiresAt) {
         this.addClaim("exp", expiresAt);
         return this;
      }

      public JWTCreator.Builder withExpiresAt(Instant expiresAt) {
         this.addClaim("exp", expiresAt);
         return this;
      }

      public JWTCreator.Builder withNotBefore(Date notBefore) {
         this.addClaim("nbf", notBefore);
         return this;
      }

      public JWTCreator.Builder withNotBefore(Instant notBefore) {
         this.addClaim("nbf", notBefore);
         return this;
      }

      public JWTCreator.Builder withIssuedAt(Date issuedAt) {
         this.addClaim("iat", issuedAt);
         return this;
      }

      public JWTCreator.Builder withIssuedAt(Instant issuedAt) {
         this.addClaim("iat", issuedAt);
         return this;
      }

      public JWTCreator.Builder withJWTId(String jwtId) {
         this.addClaim("jti", jwtId);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, Boolean value) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, value);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, Integer value) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, value);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, Long value) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, value);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, Double value) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, value);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, String value) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, value);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, Date value) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, value);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, Instant value) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, value);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, Map<String, ?> map) throws IllegalArgumentException {
         this.assertNonNull(name);
         if (map != null && !validateClaim(map)) {
            throw new IllegalArgumentException("Expected map containing Map, List, Boolean, Integer, Long, Double, String and Date");
         }

         this.addClaim(name, map);
         return this;
      }

      public JWTCreator.Builder withClaim(String name, List<?> list) throws IllegalArgumentException {
         this.assertNonNull(name);
         if (list != null && !validateClaim(list)) {
            throw new IllegalArgumentException("Expected list containing Map, List, Boolean, Integer, Long, Double, String and Date");
         }

         this.addClaim(name, list);
         return this;
      }

      public JWTCreator.Builder withNullClaim(String name) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, null);
         return this;
      }

      public JWTCreator.Builder withArrayClaim(String name, String[] items) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, items);
         return this;
      }

      public JWTCreator.Builder withArrayClaim(String name, Integer[] items) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, items);
         return this;
      }

      public JWTCreator.Builder withArrayClaim(String name, Long[] items) throws IllegalArgumentException {
         this.assertNonNull(name);
         this.addClaim(name, items);
         return this;
      }

      public JWTCreator.Builder withPayload(Map<String, ?> payloadClaims) throws IllegalArgumentException {
         if (payloadClaims == null) {
            return this;
         }

         if (!this.validatePayload(payloadClaims)) {
            throw new IllegalArgumentException("Claim values must only be of types Map, List, Boolean, Integer, Long, Double, String, Date, Instant, and Null");
         }

         for (Entry<String, ?> entry : payloadClaims.entrySet()) {
            this.addClaim(entry.getKey(), entry.getValue());
         }

         return this;
      }

      public JWTCreator.Builder withPayload(String payloadClaimsJson) throws IllegalArgumentException {
         if (payloadClaimsJson == null) {
            return this;
         }

         try {
            Map<String, Object> payloadClaims = JWTCreator.mapper.readValue(payloadClaimsJson, LinkedHashMap.class);
            return this.withPayload(payloadClaims);
         } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid payload JSON", e);
         }
      }

      private boolean validatePayload(Map<String, ?> payload) {
         for (Entry<String, ?> entry : payload.entrySet()) {
            String key = entry.getKey();
            this.assertNonNull(key);
            Object value = entry.getValue();
            if (value instanceof List && !validateClaim((List<?>)value)) {
               return false;
            }

            if (value instanceof Map && !validateClaim((Map<?, ?>)value)) {
               return false;
            }

            if (!isSupportedType(value)) {
               return false;
            }
         }

         return true;
      }

      private static boolean validateClaim(Map<?, ?> map) {
         for (Entry<?, ?> entry : map.entrySet()) {
            Object value = entry.getValue();
            if (!isSupportedType(value)) {
               return false;
            }

            if (!(entry.getKey() instanceof String)) {
               return false;
            }
         }

         return true;
      }

      private static boolean validateClaim(List<?> list) {
         for (Object object : list) {
            if (!isSupportedType(object)) {
               return false;
            }
         }

         return true;
      }

      private static boolean isSupportedType(Object value) {
         if (value instanceof List) {
            return validateClaim((List<?>)value);
         } else {
            return value instanceof Map ? validateClaim((Map<?, ?>)value) : isBasicType(value);
         }
      }

      private static boolean isBasicType(Object value) {
         if (value == null) {
            return true;
         }

         Class<?> c = value.getClass();
         return c.isArray()
            ? c == Integer[].class || c == Long[].class || c == String[].class
            : c == String.class || c == Integer.class || c == Long.class || c == Double.class || c == Date.class || c == Instant.class || c == Boolean.class;
      }

      public String sign(Algorithm algorithm) throws IllegalArgumentException, JWTCreationException {
         if (algorithm == null) {
            throw new IllegalArgumentException("The Algorithm cannot be null.");
         }

         this.headerClaims.put("alg", algorithm.getName());
         if (!this.headerClaims.containsKey("typ")) {
            this.headerClaims.put("typ", "JWT");
         }

         String signingKeyId = algorithm.getSigningKeyId();
         if (signingKeyId != null) {
            this.withKeyId(signingKeyId);
         }

         return new JWTCreator(algorithm, this.headerClaims, this.payloadClaims).sign();
      }

      private void assertNonNull(String name) {
         if (name == null) {
            throw new IllegalArgumentException("The Custom Claim's name can't be null.");
         }
      }

      private void addClaim(String name, Object value) {
         this.payloadClaims.put(name, value);
      }
   }
}
