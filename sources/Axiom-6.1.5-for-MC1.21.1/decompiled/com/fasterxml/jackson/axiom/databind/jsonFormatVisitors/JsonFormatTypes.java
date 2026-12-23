package com.fasterxml.jackson.axiom.databind.jsonFormatVisitors;

import com.fasterxml.jackson.axiom.annotation.JsonCreator;
import com.fasterxml.jackson.axiom.annotation.JsonValue;
import java.util.HashMap;
import java.util.Map;

public enum JsonFormatTypes {
   STRING,
   NUMBER,
   INTEGER,
   BOOLEAN,
   OBJECT,
   ARRAY,
   NULL,
   ANY;

   private static final Map<String, JsonFormatTypes> _byLCName = new HashMap<>();

   @JsonValue
   public String value() {
      return this.name().toLowerCase();
   }

   @JsonCreator
   public static JsonFormatTypes forValue(String s) {
      return _byLCName.get(s);
   }

   static {
      for (JsonFormatTypes t : values()) {
         _byLCName.put(t.name().toLowerCase(), t);
      }
   }
}
