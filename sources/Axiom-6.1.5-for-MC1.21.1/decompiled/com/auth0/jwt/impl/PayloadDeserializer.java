package com.auth0.jwt.impl;

import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.Payload;
import com.fasterxml.jackson.axiom.core.JsonParser;
import com.fasterxml.jackson.axiom.core.JsonProcessingException;
import com.fasterxml.jackson.axiom.core.ObjectCodec;
import com.fasterxml.jackson.axiom.core.type.TypeReference;
import com.fasterxml.jackson.axiom.databind.DeserializationContext;
import com.fasterxml.jackson.axiom.databind.JsonNode;
import com.fasterxml.jackson.axiom.databind.deser.std.StdDeserializer;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

class PayloadDeserializer extends StdDeserializer<Payload> {
   PayloadDeserializer() {
      super(Payload.class);
   }

   public Payload deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      Map<String, JsonNode> tree = p.getCodec().readValue(p, new TypeReference<Map<String, JsonNode>>() {});
      if (tree == null) {
         throw new JWTDecodeException("Parsing the Payload's JSON resulted on a Null map");
      }

      String issuer = this.getString(tree, "iss");
      String subject = this.getString(tree, "sub");
      List<String> audience = this.getStringOrArray(p.getCodec(), tree, "aud");
      Instant expiresAt = this.getInstantFromSeconds(tree, "exp");
      Instant notBefore = this.getInstantFromSeconds(tree, "nbf");
      Instant issuedAt = this.getInstantFromSeconds(tree, "iat");
      String jwtId = this.getString(tree, "jti");
      return new PayloadImpl(issuer, subject, audience, expiresAt, notBefore, issuedAt, jwtId, tree, p.getCodec());
   }

   List<String> getStringOrArray(ObjectCodec codec, Map<String, JsonNode> tree, String claimName) throws JWTDecodeException {
      JsonNode node = tree.get(claimName);
      if (node != null && !node.isNull() && (node.isArray() || node.isTextual())) {
         if (node.isTextual() && !node.asText().isEmpty()) {
            return Collections.singletonList(node.asText());
         }

         List<String> list = new ArrayList<>(node.size());

         for (int i = 0; i < node.size(); i++) {
            try {
               list.add(codec.treeToValue(node.get(i), String.class));
            } catch (JsonProcessingException e) {
               throw new JWTDecodeException("Couldn't map the Claim's array contents to String", e);
            }
         }

         return list;
      } else {
         return null;
      }
   }

   Instant getInstantFromSeconds(Map<String, JsonNode> tree, String claimName) {
      JsonNode node = tree.get(claimName);
      if (node == null || node.isNull()) {
         return null;
      } else if (!node.canConvertToLong()) {
         throw new JWTDecodeException(String.format("The claim '%s' contained a non-numeric date value.", claimName));
      } else {
         return Instant.ofEpochSecond(node.asLong());
      }
   }

   String getString(Map<String, JsonNode> tree, String claimName) {
      JsonNode node = tree.get(claimName);
      return node != null && !node.isNull() ? node.asText(null) : null;
   }
}
