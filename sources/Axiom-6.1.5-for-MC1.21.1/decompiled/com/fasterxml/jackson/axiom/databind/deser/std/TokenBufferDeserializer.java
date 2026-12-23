package com.fasterxml.jackson.axiom.databind.deser.std;

import com.fasterxml.jackson.axiom.core.JsonParser;
import com.fasterxml.jackson.axiom.databind.DeserializationContext;
import com.fasterxml.jackson.axiom.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.axiom.databind.type.LogicalType;
import com.fasterxml.jackson.axiom.databind.util.TokenBuffer;
import java.io.IOException;

@JacksonStdImpl
public class TokenBufferDeserializer extends StdScalarDeserializer<TokenBuffer> {
   private static final long serialVersionUID = 1L;

   public TokenBufferDeserializer() {
      super(TokenBuffer.class);
   }

   @Override
   public LogicalType logicalType() {
      return LogicalType.Untyped;
   }

   public TokenBuffer deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      return ctxt.bufferForInputBuffering(p).deserialize(p, ctxt);
   }
}
