package com.fasterxml.jackson.axiom.databind.cfg;

import com.fasterxml.jackson.axiom.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.axiom.annotation.ObjectIdResolver;
import com.fasterxml.jackson.axiom.databind.DeserializationConfig;
import com.fasterxml.jackson.axiom.databind.JsonDeserializer;
import com.fasterxml.jackson.axiom.databind.JsonSerializer;
import com.fasterxml.jackson.axiom.databind.KeyDeserializer;
import com.fasterxml.jackson.axiom.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.axiom.databind.SerializationConfig;
import com.fasterxml.jackson.axiom.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.axiom.databind.introspect.Annotated;
import com.fasterxml.jackson.axiom.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.axiom.databind.jsontype.TypeIdResolver;
import com.fasterxml.jackson.axiom.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.axiom.databind.ser.VirtualBeanPropertyWriter;
import com.fasterxml.jackson.axiom.databind.util.Converter;

public abstract class HandlerInstantiator {
   public abstract JsonDeserializer<?> deserializerInstance(DeserializationConfig var1, Annotated var2, Class<?> var3);

   public abstract KeyDeserializer keyDeserializerInstance(DeserializationConfig var1, Annotated var2, Class<?> var3);

   public abstract JsonSerializer<?> serializerInstance(SerializationConfig var1, Annotated var2, Class<?> var3);

   public abstract TypeResolverBuilder<?> typeResolverBuilderInstance(MapperConfig<?> var1, Annotated var2, Class<?> var3);

   public abstract TypeIdResolver typeIdResolverInstance(MapperConfig<?> var1, Annotated var2, Class<?> var3);

   public ValueInstantiator valueInstantiatorInstance(MapperConfig<?> config, Annotated annotated, Class<?> resolverClass) {
      return null;
   }

   public ObjectIdGenerator<?> objectIdGeneratorInstance(MapperConfig<?> config, Annotated annotated, Class<?> implClass) {
      return null;
   }

   public ObjectIdResolver resolverIdGeneratorInstance(MapperConfig<?> config, Annotated annotated, Class<?> implClass) {
      return null;
   }

   public PropertyNamingStrategy namingStrategyInstance(MapperConfig<?> config, Annotated annotated, Class<?> implClass) {
      return null;
   }

   public Converter<?, ?> converterInstance(MapperConfig<?> config, Annotated annotated, Class<?> implClass) {
      return null;
   }

   public VirtualBeanPropertyWriter virtualPropertyWriterInstance(MapperConfig<?> config, Class<?> implClass) {
      return null;
   }

   public Object includeFilterInstance(SerializationConfig config, BeanPropertyDefinition forProperty, Class<?> filterClass) {
      return null;
   }
}
