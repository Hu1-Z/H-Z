package com.fasterxml.jackson.axiom.databind.module;

import com.fasterxml.jackson.axiom.databind.BeanDescription;
import com.fasterxml.jackson.axiom.databind.DeserializationConfig;
import com.fasterxml.jackson.axiom.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.axiom.databind.deser.ValueInstantiators;
import com.fasterxml.jackson.axiom.databind.type.ClassKey;
import java.io.Serializable;
import java.util.HashMap;

public class SimpleValueInstantiators extends ValueInstantiators.Base implements Serializable {
   private static final long serialVersionUID = -8929386427526115130L;
   protected HashMap<ClassKey, ValueInstantiator> _classMappings = new HashMap<>();

   public SimpleValueInstantiators addValueInstantiator(Class<?> forType, ValueInstantiator inst) {
      this._classMappings.put(new ClassKey(forType), inst);
      return this;
   }

   @Override
   public ValueInstantiator findValueInstantiator(DeserializationConfig config, BeanDescription beanDesc, ValueInstantiator defaultInstantiator) {
      ValueInstantiator inst = this._classMappings.get(new ClassKey(beanDesc.getBeanClass()));
      return inst == null ? defaultInstantiator : inst;
   }
}
