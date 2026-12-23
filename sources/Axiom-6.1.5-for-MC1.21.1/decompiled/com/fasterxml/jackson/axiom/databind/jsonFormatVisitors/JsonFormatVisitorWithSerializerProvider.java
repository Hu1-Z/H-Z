package com.fasterxml.jackson.axiom.databind.jsonFormatVisitors;

import com.fasterxml.jackson.axiom.databind.SerializerProvider;

public interface JsonFormatVisitorWithSerializerProvider {
   SerializerProvider getProvider();

   void setProvider(SerializerProvider var1);
}
