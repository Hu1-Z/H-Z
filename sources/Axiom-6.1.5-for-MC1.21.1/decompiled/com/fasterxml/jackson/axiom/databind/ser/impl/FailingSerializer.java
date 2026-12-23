package com.fasterxml.jackson.axiom.databind.ser.impl;

import com.fasterxml.jackson.axiom.core.JsonGenerator;
import com.fasterxml.jackson.axiom.databind.SerializerProvider;
import com.fasterxml.jackson.axiom.databind.ser.std.StdSerializer;
import java.io.IOException;

public class FailingSerializer extends StdSerializer<Object> {
   protected final String _msg;

   public FailingSerializer(String msg) {
      super(Object.class);
      this._msg = msg;
   }

   @Override
   public void serialize(Object value, JsonGenerator g, SerializerProvider ctxt) throws IOException {
      ctxt.reportMappingProblem(this._msg);
   }
}
