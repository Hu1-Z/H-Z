package com.fasterxml.jackson.axiom.databind;

import com.fasterxml.jackson.axiom.core.JsonFactory;
import com.fasterxml.jackson.axiom.core.JsonGenerator;
import com.fasterxml.jackson.axiom.core.JsonParser;
import com.fasterxml.jackson.axiom.core.ObjectCodec;
import com.fasterxml.jackson.axiom.core.Version;
import com.fasterxml.jackson.axiom.core.Versioned;
import com.fasterxml.jackson.axiom.databind.cfg.MutableConfigOverride;
import com.fasterxml.jackson.axiom.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.axiom.databind.deser.DeserializationProblemHandler;
import com.fasterxml.jackson.axiom.databind.deser.Deserializers;
import com.fasterxml.jackson.axiom.databind.deser.KeyDeserializers;
import com.fasterxml.jackson.axiom.databind.deser.ValueInstantiators;
import com.fasterxml.jackson.axiom.databind.introspect.ClassIntrospector;
import com.fasterxml.jackson.axiom.databind.jsontype.NamedType;
import com.fasterxml.jackson.axiom.databind.ser.BeanSerializerModifier;
import com.fasterxml.jackson.axiom.databind.ser.Serializers;
import com.fasterxml.jackson.axiom.databind.type.TypeFactory;
import com.fasterxml.jackson.axiom.databind.type.TypeModifier;
import java.util.Collection;
import java.util.Collections;

public abstract class Module implements Versioned {
   public abstract String getModuleName();

   @Override
   public abstract Version version();

   public Object getTypeId() {
      return this.getClass().getName();
   }

   public abstract void setupModule(Module.SetupContext var1);

   public Iterable<? extends Module> getDependencies() {
      return Collections.emptyList();
   }

   public interface SetupContext {
      Version getMapperVersion();

      <C extends ObjectCodec> C getOwner();

      TypeFactory getTypeFactory();

      boolean isEnabled(MapperFeature var1);

      boolean isEnabled(DeserializationFeature var1);

      boolean isEnabled(SerializationFeature var1);

      boolean isEnabled(JsonFactory.Feature var1);

      boolean isEnabled(JsonParser.Feature var1);

      boolean isEnabled(JsonGenerator.Feature var1);

      MutableConfigOverride configOverride(Class<?> var1);

      void addDeserializers(Deserializers var1);

      void addKeyDeserializers(KeyDeserializers var1);

      void addSerializers(Serializers var1);

      void addKeySerializers(Serializers var1);

      void addBeanDeserializerModifier(BeanDeserializerModifier var1);

      void addBeanSerializerModifier(BeanSerializerModifier var1);

      void addAbstractTypeResolver(AbstractTypeResolver var1);

      void addTypeModifier(TypeModifier var1);

      void addValueInstantiators(ValueInstantiators var1);

      void setClassIntrospector(ClassIntrospector var1);

      void insertAnnotationIntrospector(AnnotationIntrospector var1);

      void appendAnnotationIntrospector(AnnotationIntrospector var1);

      void registerSubtypes(Class<?>... var1);

      void registerSubtypes(NamedType... var1);

      void registerSubtypes(Collection<Class<?>> var1);

      void setMixInAnnotations(Class<?> var1, Class<?> var2);

      void addDeserializationProblemHandler(DeserializationProblemHandler var1);

      void setNamingStrategy(PropertyNamingStrategy var1);
   }
}
