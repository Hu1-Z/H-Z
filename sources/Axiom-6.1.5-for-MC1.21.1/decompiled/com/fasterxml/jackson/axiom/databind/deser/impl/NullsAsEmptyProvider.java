package com.fasterxml.jackson.axiom.databind.deser.impl;

import com.fasterxml.jackson.axiom.databind.DeserializationContext;
import com.fasterxml.jackson.axiom.databind.JsonDeserializer;
import com.fasterxml.jackson.axiom.databind.JsonMappingException;
import com.fasterxml.jackson.axiom.databind.deser.NullValueProvider;
import com.fasterxml.jackson.axiom.databind.util.AccessPattern;
import java.io.Serializable;

public class NullsAsEmptyProvider implements NullValueProvider, Serializable {
   private static final long serialVersionUID = 1L;
   protected final JsonDeserializer<?> _deserializer;

   public NullsAsEmptyProvider(JsonDeserializer<?> deser) {
      this._deserializer = deser;
   }

   @Override
   public AccessPattern getNullAccessPattern() {
      return AccessPattern.DYNAMIC;
   }

   @Override
   public Object getNullValue(DeserializationContext ctxt) throws JsonMappingException {
      return this._deserializer.getEmptyValue(ctxt);
   }
}
