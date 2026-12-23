package com.fasterxml.jackson.axiom.databind.jsontype.impl;

import com.fasterxml.jackson.axiom.annotation.JsonTypeInfo;
import com.fasterxml.jackson.axiom.core.JsonGenerator;
import com.fasterxml.jackson.axiom.core.type.WritableTypeId;
import com.fasterxml.jackson.axiom.databind.BeanProperty;
import java.io.IOException;

public class AsDeductionTypeSerializer extends TypeSerializerBase {
   private static final AsDeductionTypeSerializer INSTANCE = new AsDeductionTypeSerializer();

   protected AsDeductionTypeSerializer() {
      super(null, null);
   }

   public static AsDeductionTypeSerializer instance() {
      return INSTANCE;
   }

   public AsDeductionTypeSerializer forProperty(BeanProperty prop) {
      return this;
   }

   @Override
   public JsonTypeInfo.As getTypeInclusion() {
      return JsonTypeInfo.As.EXISTING_PROPERTY;
   }

   @Override
   public WritableTypeId writeTypePrefix(JsonGenerator g, WritableTypeId idMetadata) throws IOException {
      return idMetadata.valueShape.isStructStart() && !g.canWriteTypeId() ? g.writeTypePrefix(idMetadata) : null;
   }

   @Override
   public WritableTypeId writeTypeSuffix(JsonGenerator g, WritableTypeId idMetadata) throws IOException {
      return idMetadata == null ? null : g.writeTypeSuffix(idMetadata);
   }
}
