package com.fasterxml.jackson.axiom.databind.ser.impl;

import com.fasterxml.jackson.axiom.core.JsonGenerator;
import com.fasterxml.jackson.axiom.core.JsonToken;
import com.fasterxml.jackson.axiom.core.type.WritableTypeId;
import com.fasterxml.jackson.axiom.databind.BeanProperty;
import com.fasterxml.jackson.axiom.databind.JsonMappingException;
import com.fasterxml.jackson.axiom.databind.JsonNode;
import com.fasterxml.jackson.axiom.databind.JsonSerializer;
import com.fasterxml.jackson.axiom.databind.SerializationFeature;
import com.fasterxml.jackson.axiom.databind.SerializerProvider;
import com.fasterxml.jackson.axiom.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.axiom.databind.jsonFormatVisitors.JsonArrayFormatVisitor;
import com.fasterxml.jackson.axiom.databind.jsonFormatVisitors.JsonFormatTypes;
import com.fasterxml.jackson.axiom.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.axiom.databind.ser.std.StaticListSerializerBase;
import java.io.IOException;
import java.util.Collection;

@JacksonStdImpl
public class StringCollectionSerializer extends StaticListSerializerBase<Collection<String>> {
   public static final StringCollectionSerializer instance = new StringCollectionSerializer();

   protected StringCollectionSerializer() {
      super(Collection.class);
   }

   protected StringCollectionSerializer(StringCollectionSerializer src, Boolean unwrapSingle) {
      super(src, unwrapSingle);
   }

   @Override
   public JsonSerializer<?> _withResolved(BeanProperty prop, Boolean unwrapSingle) {
      return new StringCollectionSerializer(this, unwrapSingle);
   }

   @Override
   protected JsonNode contentSchema() {
      return this.createSchemaNode("string", true);
   }

   @Override
   protected void acceptContentVisitor(JsonArrayFormatVisitor visitor) throws JsonMappingException {
      visitor.itemsFormat(JsonFormatTypes.STRING);
   }

   public void serialize(Collection<String> value, JsonGenerator g, SerializerProvider provider) throws IOException {
      int len = value.size();
      if (len != 1
         || (this._unwrapSingle != null || !provider.isEnabled(SerializationFeature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED)) && this._unwrapSingle != Boolean.TRUE) {
         g.writeStartArray(value, len);
         this.serializeContents(value, g, provider);
         g.writeEndArray();
      } else {
         this.serializeContents(value, g, provider);
      }
   }

   @Override
   public void serializeWithType(Collection<String> value, JsonGenerator g, SerializerProvider provider, TypeSerializer typeSer) throws IOException {
      WritableTypeId typeIdDef = typeSer.writeTypePrefix(g, typeSer.typeId(value, JsonToken.START_ARRAY));
      g.setCurrentValue(value);
      this.serializeContents(value, g, provider);
      typeSer.writeTypeSuffix(g, typeIdDef);
   }

   private final void serializeContents(Collection<String> value, JsonGenerator g, SerializerProvider provider) throws IOException {
      int i = 0;

      try {
         for (String str : value) {
            if (str == null) {
               provider.defaultSerializeNull(g);
            } else {
               g.writeString(str);
            }

            i++;
         }
      } catch (Exception e) {
         this.wrapAndThrow(provider, e, value, i);
      }
   }
}
