package com.fasterxml.jackson.axiom.databind.deser.impl;

import com.fasterxml.jackson.axiom.databind.BeanProperty;
import com.fasterxml.jackson.axiom.databind.DeserializationContext;
import com.fasterxml.jackson.axiom.databind.JavaType;
import com.fasterxml.jackson.axiom.databind.JsonMappingException;
import com.fasterxml.jackson.axiom.databind.PropertyName;
import com.fasterxml.jackson.axiom.databind.deser.NullValueProvider;
import com.fasterxml.jackson.axiom.databind.exc.InvalidNullException;
import com.fasterxml.jackson.axiom.databind.util.AccessPattern;
import java.io.Serializable;

public class NullsFailProvider implements NullValueProvider, Serializable {
   private static final long serialVersionUID = 1L;
   protected final PropertyName _name;
   protected final JavaType _type;

   protected NullsFailProvider(PropertyName name, JavaType type) {
      this._name = name;
      this._type = type;
   }

   public static NullsFailProvider constructForProperty(BeanProperty prop) {
      return constructForProperty(prop, prop.getType());
   }

   public static NullsFailProvider constructForProperty(BeanProperty prop, JavaType type) {
      return new NullsFailProvider(prop.getFullName(), type);
   }

   public static NullsFailProvider constructForRootValue(JavaType t) {
      return new NullsFailProvider(null, t);
   }

   @Override
   public AccessPattern getNullAccessPattern() {
      return AccessPattern.DYNAMIC;
   }

   @Override
   public Object getNullValue(DeserializationContext ctxt) throws JsonMappingException {
      throw InvalidNullException.from(ctxt, this._name, this._type);
   }
}
