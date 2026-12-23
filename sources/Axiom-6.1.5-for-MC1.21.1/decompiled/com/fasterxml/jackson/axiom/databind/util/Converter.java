package com.fasterxml.jackson.axiom.databind.util;

import com.fasterxml.jackson.axiom.databind.JavaType;
import com.fasterxml.jackson.axiom.databind.type.TypeFactory;

public interface Converter<IN, OUT> {
   OUT convert(IN var1);

   JavaType getInputType(TypeFactory var1);

   JavaType getOutputType(TypeFactory var1);

   abstract class None implements Converter<Object, Object> {
   }
}
