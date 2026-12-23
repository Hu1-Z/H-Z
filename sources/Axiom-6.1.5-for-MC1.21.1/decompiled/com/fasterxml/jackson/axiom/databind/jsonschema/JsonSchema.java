package com.fasterxml.jackson.axiom.databind.jsonschema;

import com.fasterxml.jackson.axiom.annotation.JsonCreator;
import com.fasterxml.jackson.axiom.annotation.JsonValue;
import com.fasterxml.jackson.axiom.databind.JsonNode;
import com.fasterxml.jackson.axiom.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.axiom.databind.node.ObjectNode;

@Deprecated
public class JsonSchema {
   private final ObjectNode schema;

   @JsonCreator
   public JsonSchema(ObjectNode schema) {
      this.schema = schema;
   }

   @JsonValue
   public ObjectNode getSchemaNode() {
      return this.schema;
   }

   @Override
   public String toString() {
      return this.schema.toString();
   }

   @Override
   public int hashCode() {
      return this.schema.hashCode();
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (o == null) {
         return false;
      }

      if (!(o instanceof JsonSchema)) {
         return false;
      }

      JsonSchema other = (JsonSchema)o;
      return this.schema == null ? other.schema == null : this.schema.equals(other.schema);
   }

   public static JsonNode getDefaultSchemaNode() {
      ObjectNode objectNode = JsonNodeFactory.instance.objectNode();
      objectNode.put("type", "any");
      return objectNode;
   }
}
