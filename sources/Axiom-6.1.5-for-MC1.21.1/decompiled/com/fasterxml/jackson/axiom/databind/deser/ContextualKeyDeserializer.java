package com.fasterxml.jackson.axiom.databind.deser;

import com.fasterxml.jackson.axiom.databind.BeanProperty;
import com.fasterxml.jackson.axiom.databind.DeserializationContext;
import com.fasterxml.jackson.axiom.databind.JsonMappingException;
import com.fasterxml.jackson.axiom.databind.KeyDeserializer;

public interface ContextualKeyDeserializer {
   KeyDeserializer createContextual(DeserializationContext var1, BeanProperty var2) throws JsonMappingException;
}
