package com.auth0.jwt.impl;

import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.Header;
import com.fasterxml.jackson.axiom.core.JsonParser;
import com.fasterxml.jackson.axiom.core.type.TypeReference;
import com.fasterxml.jackson.axiom.databind.DeserializationContext;
import com.fasterxml.jackson.axiom.databind.JsonNode;
import com.fasterxml.jackson.axiom.databind.deser.std.StdDeserializer;
import java.io.IOException;
import java.util.Map;

class HeaderDeserializer extends StdDeserializer<Header> {
   HeaderDeserializer() {
      super(Header.class);
   }

   public Header deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      Map<String, JsonNode> tree = p.getCodec().readValue(p, new TypeReference<Map<String, JsonNode>>() {});
      if (tree == null) {
         throw new JWTDecodeException("Parsing the Header's JSON resulted on a Null map");
      }

      String algorithm = this.getString(tree, "alg");
      String type = this.getString(tree, "typ");
      String contentType = this.getString(tree, "cty");
      String keyId = this.getString(tree, "kid");
      return new BasicHeader(algorithm, type, contentType, keyId, tree, p.getCodec());
   }

   String getString(Map<String, JsonNode> tree, String claimName) {
      JsonNode node = tree.get(claimName);
      return node != null && !node.isNull() ? node.asText(null) : null;
   }
}
