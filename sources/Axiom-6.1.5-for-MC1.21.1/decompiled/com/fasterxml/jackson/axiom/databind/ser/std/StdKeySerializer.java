package com.fasterxml.jackson.axiom.databind.ser.std;

import com.fasterxml.jackson.axiom.core.JsonGenerator;
import com.fasterxml.jackson.axiom.databind.SerializerProvider;
import java.io.IOException;

@Deprecated
public class StdKeySerializer extends StdSerializer<Object> {
   public StdKeySerializer() {
      super(Object.class);
   }

   @Override
   public void serialize(Object value, JsonGenerator g, SerializerProvider provider) throws IOException {
      g.writeFieldName(value.toString());
   }
}
