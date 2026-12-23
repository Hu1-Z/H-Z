package com.fasterxml.jackson.axiom.databind.jsontype.impl;

import com.fasterxml.jackson.axiom.annotation.JsonTypeInfo;
import com.fasterxml.jackson.axiom.databind.BeanProperty;
import com.fasterxml.jackson.axiom.databind.jsontype.TypeIdResolver;

public class AsPropertyTypeSerializer extends AsArrayTypeSerializer {
   protected final String _typePropertyName;

   public AsPropertyTypeSerializer(TypeIdResolver idRes, BeanProperty property, String propName) {
      super(idRes, property);
      this._typePropertyName = propName;
   }

   public AsPropertyTypeSerializer forProperty(BeanProperty prop) {
      return this._property == prop ? this : new AsPropertyTypeSerializer(this._idResolver, prop, this._typePropertyName);
   }

   @Override
   public String getPropertyName() {
      return this._typePropertyName;
   }

   @Override
   public JsonTypeInfo.As getTypeInclusion() {
      return JsonTypeInfo.As.PROPERTY;
   }
}
