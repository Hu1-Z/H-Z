package com.auth0.jwt.impl;

import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.Claim;
import com.fasterxml.jackson.axiom.core.JsonParser;
import com.fasterxml.jackson.axiom.core.JsonProcessingException;
import com.fasterxml.jackson.axiom.core.ObjectCodec;
import com.fasterxml.jackson.axiom.core.type.TypeReference;
import com.fasterxml.jackson.axiom.databind.JsonNode;
import java.io.IOException;
import java.lang.reflect.Array;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

class JsonNodeClaim implements Claim {
   private final ObjectCodec codec;
   private final JsonNode data;

   private JsonNodeClaim(JsonNode node, ObjectCodec codec) {
      this.data = node;
      this.codec = codec;
   }

   @Override
   public Boolean asBoolean() {
      return !this.isMissing() && !this.isNull() && this.data.isBoolean() ? this.data.asBoolean() : null;
   }

   @Override
   public Integer asInt() {
      return !this.isMissing() && !this.isNull() && this.data.isNumber() ? this.data.asInt() : null;
   }

   @Override
   public Long asLong() {
      return !this.isMissing() && !this.isNull() && this.data.isNumber() ? this.data.asLong() : null;
   }

   @Override
   public Double asDouble() {
      return !this.isMissing() && !this.isNull() && this.data.isNumber() ? this.data.asDouble() : null;
   }

   @Override
   public String asString() {
      return !this.isMissing() && !this.isNull() && this.data.isTextual() ? this.data.asText() : null;
   }

   @Override
   public Date asDate() {
      if (!this.isMissing() && !this.isNull() && this.data.canConvertToLong()) {
         long seconds = this.data.asLong();
         return new Date(seconds * 1000L);
      } else {
         return null;
      }
   }

   @Override
   public Instant asInstant() {
      if (!this.isMissing() && !this.isNull() && this.data.canConvertToLong()) {
         long seconds = this.data.asLong();
         return Instant.ofEpochSecond(seconds);
      } else {
         return null;
      }
   }

   @Override
   public <T> T[] asArray(Class<T> clazz) throws JWTDecodeException {
      if (!this.isMissing() && !this.isNull() && this.data.isArray()) {
         T[] arr = (T[])Array.newInstance(clazz, this.data.size());

         for (int i = 0; i < this.data.size(); i++) {
            try {
               arr[i] = this.codec.treeToValue(this.data.get(i), clazz);
            } catch (JsonProcessingException e) {
               throw new JWTDecodeException("Couldn't map the Claim's array contents to " + clazz.getSimpleName(), e);
            }
         }

         return arr;
      } else {
         return null;
      }
   }

   @Override
   public <T> List<T> asList(Class<T> clazz) throws JWTDecodeException {
      if (!this.isMissing() && !this.isNull() && this.data.isArray()) {
         List<T> list = new ArrayList<>();

         for (int i = 0; i < this.data.size(); i++) {
            try {
               list.add(this.codec.treeToValue(this.data.get(i), clazz));
            } catch (JsonProcessingException e) {
               throw new JWTDecodeException("Couldn't map the Claim's array contents to " + clazz.getSimpleName(), e);
            }
         }

         return list;
      } else {
         return null;
      }
   }

   @Override
   public Map<String, Object> asMap() throws JWTDecodeException {
      if (!this.isMissing() && !this.isNull() && this.data.isObject()) {
         TypeReference<Map<String, Object>> mapType = new TypeReference<Map<String, Object>>() {};

         try {
            JsonParser parser = this.codec.treeAsTokens(this.data);

            Map var3;
            try {
               var3 = parser.readValueAs(mapType);
            } catch (Throwable var6) {
               if (parser != null) {
                  try {
                     parser.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (parser != null) {
               parser.close();
            }

            return var3;
         } catch (IOException e) {
            throw new JWTDecodeException("Couldn't map the Claim value to Map", e);
         }
      } else {
         return null;
      }
   }

   @Override
   public <T> T as(Class<T> clazz) throws JWTDecodeException {
      try {
         return !this.isMissing() && !this.isNull() ? this.codec.treeToValue(this.data, clazz) : null;
      } catch (JsonProcessingException e) {
         throw new JWTDecodeException("Couldn't map the Claim value to " + clazz.getSimpleName(), e);
      }
   }

   @Override
   public boolean isNull() {
      return !this.isMissing() && this.data.isNull();
   }

   @Override
   public boolean isMissing() {
      return this.data == null || this.data.isMissingNode();
   }

   @Override
   public String toString() {
      if (this.isMissing()) {
         return "Missing claim";
      } else {
         return this.isNull() ? "Null claim" : this.data.toString();
      }
   }

   static Claim extractClaim(String claimName, Map<String, JsonNode> tree, ObjectCodec objectCodec) {
      JsonNode node = tree.get(claimName);
      return claimFromNode(node, objectCodec);
   }

   static Claim claimFromNode(JsonNode node, ObjectCodec objectCodec) {
      return new JsonNodeClaim(node, objectCodec);
   }
}
