package com.fasterxml.jackson.axiom.databind.ser.impl;

import com.fasterxml.jackson.axiom.annotation.JsonFormat;
import com.fasterxml.jackson.axiom.core.JsonGenerator;
import com.fasterxml.jackson.axiom.databind.AnnotationIntrospector;
import com.fasterxml.jackson.axiom.databind.BeanProperty;
import com.fasterxml.jackson.axiom.databind.JavaType;
import com.fasterxml.jackson.axiom.databind.JsonMappingException;
import com.fasterxml.jackson.axiom.databind.JsonNode;
import com.fasterxml.jackson.axiom.databind.JsonSerializer;
import com.fasterxml.jackson.axiom.databind.SerializationFeature;
import com.fasterxml.jackson.axiom.databind.SerializerProvider;
import com.fasterxml.jackson.axiom.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.axiom.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.axiom.databind.jsonFormatVisitors.JsonFormatTypes;
import com.fasterxml.jackson.axiom.databind.jsonFormatVisitors.JsonFormatVisitorWrapper;
import com.fasterxml.jackson.axiom.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.axiom.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.axiom.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.axiom.databind.ser.std.ArraySerializerBase;
import com.fasterxml.jackson.axiom.databind.type.TypeFactory;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Objects;

@JacksonStdImpl
public class StringArraySerializer extends ArraySerializerBase<String[]> implements ContextualSerializer {
   private static final JavaType VALUE_TYPE = TypeFactory.defaultInstance().uncheckedSimpleType(String.class);
   public static final StringArraySerializer instance = new StringArraySerializer();
   protected final JsonSerializer<Object> _elementSerializer;

   protected StringArraySerializer() {
      super(String[].class);
      this._elementSerializer = null;
   }

   public StringArraySerializer(StringArraySerializer src, BeanProperty prop, JsonSerializer<?> ser, Boolean unwrapSingle) {
      super(src, prop, unwrapSingle);
      this._elementSerializer = (JsonSerializer<Object>)ser;
   }

   @Override
   public JsonSerializer<?> _withResolved(BeanProperty prop, Boolean unwrapSingle) {
      return new StringArraySerializer(this, prop, this._elementSerializer, unwrapSingle);
   }

   @Override
   public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer vts) {
      return this;
   }

   @Override
   public JsonSerializer<?> createContextual(SerializerProvider provider, BeanProperty property) throws JsonMappingException {
      JsonSerializer<?> ser = null;
      if (property != null) {
         AnnotationIntrospector ai = provider.getAnnotationIntrospector();
         AnnotatedMember m = property.getMember();
         if (m != null) {
            Object serDef = ai.findContentSerializer(m);
            if (serDef != null) {
               ser = provider.serializerInstance(m, serDef);
            }
         }
      }

      Boolean unwrapSingle = this.findFormatFeature(provider, property, String[].class, JsonFormat.Feature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED);
      if (ser == null) {
         ser = this._elementSerializer;
      }

      ser = this.findContextualConvertingSerializer(provider, property, ser);
      if (ser == null) {
         ser = provider.findContentValueSerializer(String.class, property);
      }

      if (this.isDefaultSerializer(ser)) {
         ser = null;
      }

      return ser == this._elementSerializer && Objects.equals(unwrapSingle, this._unwrapSingle)
         ? this
         : new StringArraySerializer(this, property, ser, unwrapSingle);
   }

   @Override
   public JavaType getContentType() {
      return VALUE_TYPE;
   }

   @Override
   public JsonSerializer<?> getContentSerializer() {
      return this._elementSerializer;
   }

   public boolean isEmpty(SerializerProvider prov, String[] value) {
      return value.length == 0;
   }

   public boolean hasSingleElement(String[] value) {
      return value.length == 1;
   }

   public final void serialize(String[] value, JsonGenerator gen, SerializerProvider provider) throws IOException {
      int len = value.length;
      if (len != 1
         || (this._unwrapSingle != null || !provider.isEnabled(SerializationFeature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED)) && this._unwrapSingle != Boolean.TRUE) {
         gen.writeStartArray(value, len);
         this.serializeContents(value, gen, provider);
         gen.writeEndArray();
      } else {
         this.serializeContents(value, gen, provider);
      }
   }

   public void serializeContents(String[] value, JsonGenerator gen, SerializerProvider provider) throws IOException {
      int len = value.length;
      if (len != 0) {
         if (this._elementSerializer != null) {
            this.serializeContentsSlow(value, gen, provider, this._elementSerializer);
         } else {
            for (int i = 0; i < len; i++) {
               String str = value[i];
               if (str == null) {
                  gen.writeNull();
               } else {
                  gen.writeString(value[i]);
               }
            }
         }
      }
   }

   private void serializeContentsSlow(String[] value, JsonGenerator gen, SerializerProvider provider, JsonSerializer<Object> ser) throws IOException {
      int i = 0;

      for (int len = value.length; i < len; i++) {
         String str = value[i];
         if (str == null) {
            provider.defaultSerializeNull(gen);
         } else {
            ser.serialize(value[i], gen, provider);
         }
      }
   }

   @Override
   public JsonNode getSchema(SerializerProvider provider, Type typeHint) {
      return this.createSchemaNode("array", true).set("items", this.createSchemaNode("string"));
   }

   @Override
   public void acceptJsonFormatVisitor(JsonFormatVisitorWrapper visitor, JavaType typeHint) throws JsonMappingException {
      this.visitArrayFormat(visitor, typeHint, JsonFormatTypes.STRING);
   }
}
