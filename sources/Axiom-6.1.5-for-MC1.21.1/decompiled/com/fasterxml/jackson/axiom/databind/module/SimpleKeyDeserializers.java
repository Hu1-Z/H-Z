package com.fasterxml.jackson.axiom.databind.module;

import com.fasterxml.jackson.axiom.databind.BeanDescription;
import com.fasterxml.jackson.axiom.databind.DeserializationConfig;
import com.fasterxml.jackson.axiom.databind.JavaType;
import com.fasterxml.jackson.axiom.databind.KeyDeserializer;
import com.fasterxml.jackson.axiom.databind.deser.KeyDeserializers;
import com.fasterxml.jackson.axiom.databind.type.ClassKey;
import java.io.Serializable;
import java.util.HashMap;

public class SimpleKeyDeserializers implements KeyDeserializers, Serializable {
   private static final long serialVersionUID = 1L;
   protected HashMap<ClassKey, KeyDeserializer> _classMappings = null;

   public SimpleKeyDeserializers addDeserializer(Class<?> forClass, KeyDeserializer deser) {
      if (this._classMappings == null) {
         this._classMappings = new HashMap<>();
      }

      this._classMappings.put(new ClassKey(forClass), deser);
      return this;
   }

   @Override
   public KeyDeserializer findKeyDeserializer(JavaType type, DeserializationConfig config, BeanDescription beanDesc) {
      return this._classMappings == null ? null : this._classMappings.get(new ClassKey(type.getRawClass()));
   }
}
