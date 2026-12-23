package com.fasterxml.jackson.axiom.databind.jsonFormatVisitors;

import com.fasterxml.jackson.axiom.core.JsonParser;

public interface JsonIntegerFormatVisitor extends JsonValueFormatVisitor {
   void numberType(JsonParser.NumberType var1);

   class Base extends JsonValueFormatVisitor.Base implements JsonIntegerFormatVisitor {
      @Override
      public void numberType(JsonParser.NumberType type) {
      }
   }
}
