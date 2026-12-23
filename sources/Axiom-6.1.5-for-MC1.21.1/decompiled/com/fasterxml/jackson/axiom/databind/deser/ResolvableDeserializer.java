package com.fasterxml.jackson.axiom.databind.deser;

import com.fasterxml.jackson.axiom.databind.DeserializationContext;
import com.fasterxml.jackson.axiom.databind.JsonMappingException;

public interface ResolvableDeserializer {
   void resolve(DeserializationContext var1) throws JsonMappingException;
}
