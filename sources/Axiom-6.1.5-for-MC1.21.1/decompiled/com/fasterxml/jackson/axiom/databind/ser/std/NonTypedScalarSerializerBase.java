package com.fasterxml.jackson.axiom.databind.ser.std;

import com.fasterxml.jackson.axiom.core.JsonGenerator;
import com.fasterxml.jackson.axiom.databind.SerializerProvider;
import com.fasterxml.jackson.axiom.databind.jsontype.TypeSerializer;
import java.io.IOException;

@Deprecated
public abstract class NonTypedScalarSerializerBase<T> extends StdScalarSerializer<T> {
   protected NonTypedScalarSerializerBase(Class<T> t) {
      super(t);
   }

   protected NonTypedScalarSerializerBase(Class<?> t, boolean bogus) {
      super(t, bogus);
   }

   @Override
   public final void serializeWithType(T value, JsonGenerator gen, SerializerProvider provider, TypeSerializer typeSer) throws IOException {
      this.serialize(value, gen, provider);
   }
}
